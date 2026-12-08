package com.example.speakmicclean.cleaning

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.speakmicclean.R

enum class CleaningMode(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @DrawableRes val iconRes: Int,
) {
    WATER_EJECT(R.string.mode_water_eject, R.string.mode_water_eject_description, R.drawable.ic_water_drop),
    DUST_CLEAN(R.string.mode_dust_clean, R.string.mode_dust_clean_description, R.drawable.ic_air),
    DEEP_CLEAN(R.string.mode_deep_clean, R.string.mode_deep_clean_description, R.drawable.ic_cleaning_services),
    CUSTOM(R.string.mode_custom, R.string.mode_custom_description, R.drawable.ic_tune),
}
