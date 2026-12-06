package com.example.analytics

import android.os.SystemClock
import com.example.data.local.LearningActivitySessionEntity
import java.util.UUID

/**
 * Tracks active child learning time using a monotonic clock (`elapsedRealtimeMs`)
 * so clock tampering, sleep/background, idle gaps, Parents Corner screens, and
 * profile switches never inflate or leak learning duration.
 */
class LearningActivityTracker(
    private val monotonicMillisProvider: () -> Long = { SystemClock.elapsedRealtime() },
    private val wallMillisProvider: () -> Long = { System.currentTimeMillis() },
    private val onFlushSession: (LearningActivitySessionEntity) -> Unit
) {
    private data class ActiveSessionBuffer(
        val sessionId: String,
        val profileId: String,
        val activityCategory: String,
        val routeKey: String,
        val targetId: String,
        val startedAtEpochMs: Long,
        var lastTickElapsedMs: Long,
        var lastInteractionElapsedMs: Long,
        var accumulatedSeconds: Long,
        var challengesCompleted: Int,
        var completed: Boolean
    )

    private var currentSession: ActiveSessionBuffer? = null
    private var isForegrounded: Boolean = true
    private var isPausedForBreakOrGate: Boolean = false
    private var inChildLearningScreen: Boolean = false

    @Synchronized
    fun onForegroundChanged(foreground: Boolean) {
        val nowElapsed = monotonicMillisProvider()
        val nowWall = wallMillisProvider()
        if (!foreground) {
            accumulateUpTo(nowElapsed)
            flushInternal(nowWall, markCompleted = false)
            isForegrounded = false
        } else {
            isForegrounded = true
            currentSession?.let { buf ->
                buf.lastTickElapsedMs = nowElapsed
                buf.lastInteractionElapsedMs = nowElapsed
            }
        }
    }

    @Synchronized
    fun setPausedForBreakOrGate(paused: Boolean) {
        val nowElapsed = monotonicMillisProvider()
        val nowWall = wallMillisProvider()
        if (paused) {
            accumulateUpTo(nowElapsed)
            flushInternal(nowWall, markCompleted = false)
            isPausedForBreakOrGate = true
        } else {
            isPausedForBreakOrGate = false
            currentSession?.let { buf ->
                buf.lastTickElapsedMs = nowElapsed
                buf.lastInteractionElapsedMs = nowElapsed
            }
        }
    }

    /**
     * Switches tracked destination cleanly. Any non-child destination (ParentsCorner,
     * ProfilePicker, ManageProfiles, Splash, Onboarding, LanguagePicker) flushes
     * the previous child session and does NOT accrue time.
     */
    @Synchronized
    fun onDestinationChanged(
        profileId: String,
        activityCategory: String?,
        routeKey: String,
        targetId: String = ""
    ) {
        val nowElapsed = monotonicMillisProvider()
        val nowWall = wallMillisProvider()

        accumulateUpTo(nowElapsed)

        val buf = currentSession
        val sameContext = buf != null &&
            activityCategory != null &&
            buf.profileId == profileId &&
            buf.activityCategory == activityCategory &&
            buf.routeKey == routeKey &&
            buf.targetId == targetId

        if (sameContext) {
            buf?.lastInteractionElapsedMs = nowElapsed
            inChildLearningScreen = true
            return
        }

        // Different activity, profile, or leaving child learning area -> flush existing buffer first
        flushInternal(nowWall, markCompleted = false)
        currentSession = null

        if (activityCategory != null && profileId.isNotBlank()) {
            inChildLearningScreen = true
            currentSession = ActiveSessionBuffer(
                sessionId = "sess_${UUID.randomUUID()}",
                profileId = profileId,
                activityCategory = activityCategory,
                routeKey = routeKey,
                targetId = targetId,
                startedAtEpochMs = nowWall,
                lastTickElapsedMs = nowElapsed,
                lastInteractionElapsedMs = nowElapsed,
                accumulatedSeconds = 0L,
                challengesCompleted = 0,
                completed = false
            )
        } else {
            inChildLearningScreen = false
        }
    }

    @Synchronized
    fun onProfileSwitching(previousProfileId: String) {
        val nowElapsed = monotonicMillisProvider()
        val nowWall = wallMillisProvider()
        accumulateUpTo(nowElapsed)
        if (currentSession?.profileId == previousProfileId) {
            flushInternal(nowWall, markCompleted = false)
        }
        currentSession = null
        inChildLearningScreen = false
    }

    @Synchronized
    fun recordInteraction(challengeCompleted: Boolean = false) {
        val nowElapsed = monotonicMillisProvider()
        val nowWall = wallMillisProvider()
        val buf = currentSession ?: return
        accumulateUpTo(nowElapsed)
        buf.lastInteractionElapsedMs = nowElapsed
        if (challengeCompleted) {
            buf.challengesCompleted += 1
            buf.completed = true
            // Persist checkpoint safely after meaningful progress
            persistSnapshot(buf, nowWall)
        }
    }

    /**
     * Advances active time safely using bounded monotonic delta and caps idle windows
     * so backgrounded or abandoned screens never produce unrealistic durations.
     */
    @Synchronized
    fun tickAndGetUnsavedActiveSeconds(activeProfileId: String): Long {
        val nowElapsed = monotonicMillisProvider()
        accumulateUpTo(nowElapsed)
        val buf = currentSession ?: return 0L
        return if (buf.profileId == activeProfileId) buf.accumulatedSeconds else 0L
    }

    @Synchronized
    fun flushCurrentSession(markCompleted: Boolean = false) {
        val nowElapsed = monotonicMillisProvider()
        val nowWall = wallMillisProvider()
        accumulateUpTo(nowElapsed)
        flushInternal(nowWall, markCompleted = markCompleted)
    }

    private fun accumulateUpTo(nowElapsedMs: Long) {
        val buf = currentSession ?: return
        if (!isForegrounded || isPausedForBreakOrGate || !inChildLearningScreen) {
            buf.lastTickElapsedMs = nowElapsedMs
            return
        }
        val rawDelta = (nowElapsedMs - buf.lastTickElapsedMs).coerceAtLeast(0L)
        if (rawDelta == 0L) return

        // Cap accrual at lastInteraction + IDLE_TIMEOUT_MS and never exceed MAX_CONTINUOUS_TICK_MS
        val idleDeadline = buf.lastInteractionElapsedMs + IDLE_TIMEOUT_MS
        val effectiveEnd = minOf(nowElapsedMs, idleDeadline)
        val effectiveDeltaMs = (effectiveEnd - buf.lastTickElapsedMs)
            .coerceIn(0L, MAX_CONTINUOUS_TICK_MS)

        buf.accumulatedSeconds += effectiveDeltaMs / 1000L
        // Keep sub-second remainder aligned cleanly unless idle deadline passed
        val remainderMs = if (effectiveEnd < nowElapsedMs) 0L else (effectiveDeltaMs % 1000L)
        buf.lastTickElapsedMs = nowElapsedMs - remainderMs
    }

    private fun flushInternal(nowWallMs: Long, markCompleted: Boolean) {
        val buf = currentSession ?: return
        if (markCompleted) {
            buf.completed = true
        }
        if (buf.accumulatedSeconds >= MIN_PERSISTABLE_SECONDS || buf.challengesCompleted > 0) {
            persistSnapshot(buf, nowWallMs)
        }
    }

    private fun persistSnapshot(buf: ActiveSessionBuffer, nowWallMs: Long) {
        val duration = buf.accumulatedSeconds.coerceAtLeast(
            if (buf.challengesCompleted > 0) 1L else 0L
        )
        if (duration <= 0L) return
        val entity = LearningActivitySessionEntity(
            sessionId = buf.sessionId,
            profileId = buf.profileId,
            activityCategory = buf.activityCategory,
            routeKey = buf.routeKey,
            targetId = buf.targetId,
            startedAtEpochMs = buf.startedAtEpochMs,
            endedAtEpochMs = maxOf(buf.startedAtEpochMs, nowWallMs),
            durationSeconds = duration,
            completed = buf.completed,
            challengesCompleted = buf.challengesCompleted
        )
        onFlushSession(entity)
    }

    companion object {
        const val IDLE_TIMEOUT_MS = 90_000L
        const val MAX_CONTINUOUS_TICK_MS = 120_000L
        const val MIN_PERSISTABLE_SECONDS = 3L
    }
}
