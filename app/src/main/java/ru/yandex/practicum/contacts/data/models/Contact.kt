package ru.yandex.practicum.contacts.data.models

data class Contact(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val messagingApps: List<MessagingApp> = emptyList(),
    val email: String? = null
) {
    val displayName: String
        get() = "$firstName $lastName".trim().ifBlank { phoneNumber }
}

enum class MessagingApp {
    TELEGRAM,
    WHATS_APP,
    VIBER,
    SIGNAL,
    THREEMA,
    PHONE,
    EMAIL
}
