package com.roko.chat.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import com.roko.chat.database.dao.ChatDao
import com.roko.chat.database.dao.ChatMessageDao
import com.roko.chat.database.dao.ChatParticipantDao
import com.roko.chat.database.dao.ChatParticipantsCrossRefDao
import com.roko.chat.database.entities.ChatEntity
import com.roko.chat.database.entities.ChatMessageEntity
import com.roko.chat.database.entities.ChatParticipantCrossRef
import com.roko.chat.database.entities.ChatParticipantEntity
import com.roko.chat.database.view.LastMessageView

@Database(
    entities = [
        ChatEntity::class,
        ChatParticipantEntity::class,
        ChatMessageEntity::class,
        ChatParticipantCrossRef::class,
    ],
    views = [
        LastMessageView::class
    ],
    version = 1
)
@ConstructedBy(CiaoChatDatabaseConstructor::class)
abstract class CiaoChatDatabase: RoomDatabase() {
    abstract val chatDao: ChatDao
    abstract val chatParticipantDao: ChatParticipantDao
    abstract val chatMessageDao: ChatMessageDao
    abstract val chatParticipantsCrossRefDao: ChatParticipantsCrossRefDao

    companion object {
        const val DB_NAME = "ciao.db"
    }

}