package com.excuselab.app.domain.model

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

data class GeneratedExcuse(
    val text: String,
    val categoryId: String,
    val tone: Tone,
    val absurdity: Int,
)

data class ExcuseRequest(
    val categoryId: String,
    val tone: Tone,
    val absurdity: Int,
)
