package `in`.innovateria.wa_statussaver.Models

import androidx.annotation.DrawableRes

data class SettingsModel(
    val id: Int,
    val title: String,
    val desc: String,
    @param:DrawableRes val iconRes: Int
)
