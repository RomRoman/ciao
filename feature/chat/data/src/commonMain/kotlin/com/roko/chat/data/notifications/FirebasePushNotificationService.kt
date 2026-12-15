package com.roko.chat.data.notifications

import com.roko.chat.domain.notifications.PushNotificationService
import kotlinx.coroutines.flow.Flow

expect class FirebasePushNotificationService: PushNotificationService {

    override fun observeDeviceToken(): Flow<String?>
}