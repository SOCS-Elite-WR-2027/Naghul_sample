package com.switchcontrol.app.utils

import android.content.Context
import com.switchcontrol.app.calls.ContactsRepository
import com.switchcontrol.app.data.SettingsRepositoryImpl
import com.switchcontrol.app.domain.repository.SettingsRepository
import com.switchcontrol.app.media.MediaController
import com.switchcontrol.app.messages.MessagesRepository
import com.switchcontrol.app.smarthome.SmartHomeRepository

/**
 * Minimal, lifecycle-safe service locator for the few process-wide singletons.
 * Initialised once from [com.switchcontrol.app.SwitchControlApplication].
 */
object ServiceLocator {

    private lateinit var appContext: Context

    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl(appContext) }
    val contactsRepository: ContactsRepository by lazy { ContactsRepository(appContext) }
    val messagesRepository: MessagesRepository by lazy { MessagesRepository(appContext) }
    val mediaController: MediaController by lazy { MediaController(appContext) }
    val smartHomeRepository: SmartHomeRepository by lazy { SmartHomeRepository() }

    fun init(context: Context) {
        appContext = context.applicationContext
    }
}
