package com.antiphone.app.domain.model

data class EntryReminder(
    val id: Long = 0,
    val title: String,
    val note: String = "",
    val enabled: Boolean = true,
    val everyVisit: Boolean = true,
    val done: Boolean = false,
    val sortOrder: Int = 0,
)

object VisitPrep {
    /** Recurring items start unchecked each time you walk in. One-shot items stay done. */
    fun resetForVisit(items: List<EntryReminder>): List<EntryReminder> =
        items.map { item ->
            if (item.enabled && item.everyVisit) item.copy(done = false) else item
        }

    fun pending(items: List<EntryReminder>): List<EntryReminder> =
        items.filter { it.enabled && !it.done }
}
