package ru.yandex.practicum.contacts.data.models

import androidx.annotation.StringRes
import ru.yandex.practicum.contacts.R

data class CountryCode(
    val code: String,
    @StringRes val country: Int
) {
    companion object {
        val COMMON_CODES = listOf(
            CountryCode("+1", R.string.country_1),
            CountryCode("+44", R.string.country_44),
            CountryCode("+49", R.string.country_49),
            CountryCode("+33", R.string.country_33),
            CountryCode("+7", R.string.country_7),
            CountryCode("+86", R.string.country_86),
            CountryCode("+81", R.string.country_81),
            CountryCode("+91", R.string.country_91),
            CountryCode("+61", R.string.country_61),
            CountryCode("+55", R.string.country_55)
        )
    }
}
