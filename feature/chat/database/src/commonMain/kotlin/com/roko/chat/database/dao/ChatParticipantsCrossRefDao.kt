package com.roko.chat.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.roko.chat.database.entities.ChatParticipantCrossRef
import com.roko.chat.database.entities.ChatParticipantEntity

@Dao
interface ChatParticipantsCrossRefDao {

    @Upsert
    suspend fun upsertCrossRefs(crossRef: List<ChatParticipantCrossRef>)

    @Query("""
        SELECT userId 
        FROM chatparticipantcrossref 
        WHERE chatId = :chatId AND isActive = 1
        """)
    suspend fun getActiveParticipantIdsByChatId(chatId: String): List<String>

    @Query("""
        SELECT userId 
        FROM chatparticipantcrossref 
        WHERE chatId = :chatId
        """)
    suspend fun getAllParticipantIdsByChatId(chatId: String): List<String>


    @Query("""
        UPDATE chatparticipantcrossref
        SET isActive = 0
        WHERE chatId = :chatId AND userId IN (:userIds)
    """)
    suspend fun markParticipantsAsInactive(chatId: String, userIds: List<String>)

    @Query("""
        UPDATE chatparticipantcrossref
        SET isActive = 1
        WHERE chatId = :chatId AND userId IN (:userIds)
    """)
    suspend fun reactivateParticipantsInChat(chatId: String, userIds: List<String>)


    @Transaction
    suspend fun syncChatParticipants(
        chatId: String,
        participants: List<ChatParticipantEntity>
    ) {
        if (participants.isEmpty()) return

        val serverParticipantIds = participants.map { it.userId }.toSet()
        val allLocalParticipantIds = getAllParticipantIdsByChatId(chatId).toSet()
        val activeLocalParticipantIds = getActiveParticipantIdsByChatId(chatId).toSet()
        val inactiveLocalParticipantIds = allLocalParticipantIds - activeLocalParticipantIds

        val participantsToReactivate = serverParticipantIds.intersect(inactiveLocalParticipantIds)
        val participantsToDeactivate = activeLocalParticipantIds - serverParticipantIds

        reactivateParticipantsInChat(chatId, participantsToReactivate.toList())
        markParticipantsAsInactive(chatId, participantsToDeactivate.toList())

        val completelyNewParticipantIds = serverParticipantIds - allLocalParticipantIds
        val newCrossRefs = completelyNewParticipantIds.map { userId ->
            ChatParticipantCrossRef(
                chatId = chatId,
                userId = userId,
                isActive = true
            )
        }
        upsertCrossRefs(newCrossRefs)

    }
}