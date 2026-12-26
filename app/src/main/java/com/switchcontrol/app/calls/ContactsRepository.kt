package com.switchcontrol.app.calls

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads the device's contacts through the standard Contacts provider. Nothing
 * is copied into the app's own database; the provider stays the source of
 * truth and the user can revoke access at any time.
 */
class ContactsRepository(private val context: Context) {

    fun canReadContacts(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun loadContacts(): List<Contact> = withContext(Dispatchers.IO) {
        if (!canReadContacts()) return@withContext emptyList()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        )
        val seenNumbers = HashSet<String>()
        val result = ArrayList<Contact>()
        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE LOCALIZED ASC"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(projection[0])
                val nameColumn = cursor.getColumnIndexOrThrow(projection[1])
                val numberColumn = cursor.getColumnIndexOrThrow(projection[2])
                val photoColumn = cursor.getColumnIndexOrThrow(projection[3])
                while (cursor.moveToNext()) {
                    val number = cursor.getString(numberColumn)?.trim().orEmpty()
                    if (number.isEmpty() || !seenNumbers.add(normalizeNumber(number))) continue
                    result += Contact(
                        id = cursor.getLong(idColumn),
                        name = cursor.getString(nameColumn)?.trim().orEmpty().ifEmpty { number },
                        number = number,
                        photoUri = cursor.getString(photoColumn)
                    )
                }
            }
        }
        result
    }

    /** Finds a contact name for a phone number (used by the message list). */
    suspend fun nameForNumber(number: String, contacts: List<Contact>): String? {
        val normalized = normalizeNumber(number)
        return contacts.firstOrNull { normalizeNumber(it.number) == normalized }?.name
    }

    companion object {
        fun normalizeNumber(number: String): String = number.filter { it.isDigit() }.takeLast(10)
    }
}
