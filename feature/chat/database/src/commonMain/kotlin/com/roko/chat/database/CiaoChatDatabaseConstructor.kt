package com.roko.chat.database

import androidx.room.RoomDatabaseConstructor

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object CiaoChatDatabaseConstructor: RoomDatabaseConstructor<CiaoChatDatabase> {
    override fun initialize(): CiaoChatDatabase

}