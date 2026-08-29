package com.antiphone.app.data.reminder

import com.antiphone.app.data.local.EntryReminderDao
import com.antiphone.app.data.local.toEntity
import com.antiphone.app.domain.model.EntryReminder
import com.antiphone.app.domain.model.VisitPrep
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class EntryReminderRepository @Inject constructor(
    private val dao: EntryReminderDao,
) {
    fun observeAll(): Flow<List<EntryReminder>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun save(reminder: EntryReminder) {
        val withOrder =
            if (reminder.id == 0L && reminder.sortOrder == 0) {
                reminder.copy(sortOrder = dao.maxSortOrder() + 1)
            } else {
                reminder
            }
        dao.upsert(withOrder.toEntity())
    }

    suspend fun setDone(id: Long, done: Boolean) {
        dao.setDone(id, done)
    }

    suspend fun delete(id: Long) {
        dao.delete(id)
    }

    /**
     * Call when the trigger device appears (you walked in).
     * Recurring items uncheck; returns what should be shown on the arrival screen.
     */
    suspend fun prepareForVisit(): List<EntryReminder> {
        dao.resetRecurring()
        val items = dao.getAll().map { it.toDomain() }
        return VisitPrep.pending(items)
    }
}
