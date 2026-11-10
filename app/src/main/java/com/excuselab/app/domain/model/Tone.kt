package com.excuselab.app.domain.model

/** Voice in which an excuse is delivered. */
enum class Tone(val label: String, val blurb: String) {
    PROFESSIONAL("Professional", "Corporate-grade regret"),
    CASUAL("Casual", "Like texting a friend"),
    DRAMATIC("Dramatic", "Every word is a plot twist"),
    RIDICULOUS("Completely ridiculous", "Logic has left the chat");

    companion object {
        fun fromName(name: String?): Tone = entries.firstOrNull { it.name == name } ?: CASUAL
    }
}
