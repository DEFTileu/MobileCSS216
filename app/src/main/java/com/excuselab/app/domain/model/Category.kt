package com.excuselab.app.domain.model

/** A situation that needs an excuse. Visual styling is resolved by the UI layer from [accentIndex]. */
data class Category(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val accentIndex: Int,
)

/** Extensible registry of situations. Add an entry here and templates for it to support a new situation. */
object Categories {
    const val GENERAL = "emergency"

    val all: List<Category> = listOf(
        Category("late_class", "Late for class", "The lecture started without you. Time to explain why the universe conspired against your alarm clock.", "🎒", 0),
        Category("homework", "Missing homework", "The assignment exists somewhere. Just not where your teacher can see it.", "📚", 1),
        Category("late_work", "Late for work", "Your commute became an adventure and your manager wants a report.", "💼", 2),
        Category("birthday", "Forgot a birthday", "A very important day slipped past you. Damage control, party edition.", "🎂", 3),
        Category("meeting", "Missed a meeting", "Everyone waited on the call. You were somewhere else entirely.", "📅", 4),
        Category("message", "Didn't reply", "That message has been read for three days. Say something believable-ish.", "💬", 5),
        Category("task", "Task not done", "The deadline came and went. Explain the gap between plan and reality.", "✅", 0),
        Category(GENERAL, "Emergency excuse", "No details, maximum drama. For situations that fit nowhere else.", "🚨", 1),
    )

    fun byId(id: String?): Category = all.firstOrNull { it.id == id } ?: all.last()
}
