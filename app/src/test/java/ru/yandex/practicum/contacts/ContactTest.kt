package ru.yandex.practicum.contacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.yandex.practicum.contacts.data.models.Contact
import ru.yandex.practicum.contacts.data.models.MessagingApp
import ru.yandex.practicum.contacts.data.repository.messengerForMime

class ContactTest {
    @Test fun missingNameFallsBackToNumber() {
        assertEquals("+123", Contact(1, "", " ", "+123").displayName)
    }

    @Test fun lastNameAloneHasNoLeadingSpace() {
        assertEquals("Орлова", Contact(2, "", "Орлова", "+123").displayName)
    }

    @Test fun knownMessengerIsRecognized() {
        assertEquals(MessagingApp.WHATS_APP, messengerForMime("vnd.android.cursor.item/vnd.com.whatsapp.profile"))
    }

    @Test fun unknownMimeDoesNotInventMessenger() {
        assertNull(messengerForMime("vnd.android.cursor.item/vnd.example"))
    }
}
