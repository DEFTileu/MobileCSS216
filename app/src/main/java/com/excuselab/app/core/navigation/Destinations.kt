package com.excuselab.app.core.navigation

import com.excuselab.app.domain.model.Tone

object Destinations {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val CAMERA = "camera"

    const val ARG_CATEGORY_ID = "categoryId"
    const val ARG_TONE = "tone"
    const val ARG_ABSURDITY = "absurdity"
    const val ARG_EXCUSE_ID = "excuseId"

    const val CATEGORY = "category/{$ARG_CATEGORY_ID}"
    const val GENERATOR = "generator/{$ARG_CATEGORY_ID}/{$ARG_TONE}/{$ARG_ABSURDITY}"
    const val EXCUSE_DETAIL = "excuse/{$ARG_EXCUSE_ID}"

    fun category(categoryId: String) = "category/$categoryId"
    fun generator(categoryId: String, tone: Tone, absurdity: Int) = "generator/$categoryId/${tone.name}/$absurdity"
    fun excuseDetail(excuseId: Long) = "excuse/$excuseId"
}
