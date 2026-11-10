package com.excuselab.app.domain.model

/** A generated excuse as stored in history and, optionally, favorites. */
data class ExcuseRecord(
    val id: Long,
    val text: String,
    val categoryId: String,
    val tone: Tone,
    val absurdity: Int,
    val createdAt: Long,
    val isFavorite: Boolean,
    val inHistory: Boolean,
)

/** Output of the generator before it has been persisted. */
data class GeneratedExcuse(
    val text: String,
    val categoryId: String,
    val tone: Tone,
    val absurdity: Int,
)

/** Parameters used to ask the generator for an excuse. */
data class ExcuseRequest(
    val categoryId: String,
    val tone: Tone,
    val absurdity: Int,
)
