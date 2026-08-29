package com.antiphone.app.data.local

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OverrideEventRepository @Inject constructor(
    private val dao: OverrideEventDao,
) {
    suspend fun recordEmergency(durationMs: Long) {
        dao.insert(
            OverrideEventEntity(
                atEpochMs = System.currentTimeMillis(),
                durationMs = durationMs,
                reason = "emergency",
            ),
        )
    }
}
