package com.antiphone.app.data.apps

import com.antiphone.app.data.local.BlockedAppDao
import com.antiphone.app.data.local.toEntity
import com.antiphone.app.domain.model.BlockedApp
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class BlockedAppRepository @Inject constructor(
    private val dao: BlockedAppDao,
) {
    fun observeAll(): Flow<List<BlockedApp>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    fun observeEnabledCount(): Flow<Int> = dao.observeEnabledCount()

    suspend fun enabledPackages(): Set<String> = dao.enabledPackages().toSet()

    suspend fun enabled(): List<BlockedApp> = dao.enabled().map { it.toDomain() }

    suspend fun setBlocked(app: BlockedApp, blocked: Boolean) {
        if (blocked) dao.upsert(app.copy(enabled = true).toEntity())
        else dao.delete(app.packageName)
    }
}
