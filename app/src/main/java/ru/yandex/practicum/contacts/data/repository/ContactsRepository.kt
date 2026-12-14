package ru.yandex.practicum.contacts.data.repository

import android.content.Context
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.Data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import ru.yandex.practicum.contacts.data.models.Contact
import ru.yandex.practicum.contacts.data.models.MessagingApp
import ru.yandex.practicum.contacts.domain.repository.ContactsRepository

class ContactsRepositoryImpl(private val context: Context) : ContactsRepository {
    override fun getContacts(): Flow<List<Contact>> = flow {
        val emails = mutableMapOf<Long, String>()
        val messengers = mutableMapOf<Long, MutableSet<MessagingApp>>()
        context.contentResolver.query(
            Data.CONTENT_URI,
            arrayOf(Data.CONTACT_ID, Data.MIMETYPE, Email.ADDRESS),
            "${Data.MIMETYPE} = ? OR ${Data.MIMETYPE} LIKE ?",
            arrayOf(Email.CONTENT_ITEM_TYPE, "vnd.android.cursor.item/vnd.%"),
            "${Data.IS_SUPER_PRIMARY} DESC, ${Data.IS_PRIMARY} DESC"
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val mime = cursor.getString(1)
                if (mime == Email.CONTENT_ITEM_TYPE) {
                    val address = cursor.getString(2)?.trim().orEmpty()
                    if (address.isNotEmpty()) emails.putIfAbsent(id, address)
                } else {
                    val app = messengerForMime(mime) ?: continue
                    messengers.getOrPut(id) { mutableSetOf() }.add(app)
                }
            }
        }

        val contacts = mutableListOf<Contact>()
        
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val fullName = cursor.getString(nameIndex).orEmpty().trim()
                val phoneNumber = cursor.getString(numberIndex)?.takeIf { it.isNotBlank() } ?: continue
                
                val nameParts = fullName.split(" ", limit = 2)
                val firstName = nameParts.firstOrNull() ?: ""
                val lastName = nameParts.getOrNull(1) ?: ""
                
                val email = emails[id]
                val messagingApps = buildList {
                    addAll(messengers[id].orEmpty())
                    add(MessagingApp.PHONE)
                    if (email != null) add(MessagingApp.EMAIL)
                }
                
                contacts.add(
                    Contact(
                        id = id,
                        firstName = firstName,
                        lastName = lastName,
                        phoneNumber = phoneNumber,
                        messagingApps = messagingApps,
                        email = email
                    )
                )
            }
        }
        
        emit(contacts)
    }.flowOn(Dispatchers.IO)
}

// Only apps that publish contact data can be identified here.
internal fun messengerForMime(mime: String): MessagingApp? = when {
    "telegram" in mime -> MessagingApp.TELEGRAM
    "whatsapp" in mime -> MessagingApp.WHATS_APP
    "viber" in mime -> MessagingApp.VIBER
    "thoughtcrime.securesms" in mime || "org.signal" in mime -> MessagingApp.SIGNAL
    "threema" in mime -> MessagingApp.THREEMA
    else -> null
}
