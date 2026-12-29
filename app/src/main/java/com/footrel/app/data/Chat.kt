package com.footrel.app.data

import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

/** Backend: add the author's picture URL once accounts have profile photos. */
data class ChatMessage(val id: String, val author: ChatAuthor, val text: String, val sentAt: LocalTime)

const val ChatMessageLimit = 280

enum class ReportReason { Spam, Abuse, Other }

/**
 * Match chat shared by all registered users. Implementations throw [java.io.IOException]
 * when a message cannot be sent.
 *
 * Backend: stream messages over a real-time channel (for example WebSocket) per match. The server
 * must take the author from the session, never from the client, and apply moderation and rate limits.
 */
interface ChatRepository {
    /** Messages of a match, oldest first. */
    fun messages(matchId: String): Flow<List<ChatMessage>>

    suspend fun send(matchId: String, author: ChatAuthor, text: String)

    /** Sends a message to moderation and hides it from whoever reported it. */
    suspend fun report(matchId: String, messageId: String, reason: ReportReason)
}

/** In-memory stand-in with invented users; nothing leaves the device. */
class SampleChatRepository : ChatRepository {
    private val sent = MutableStateFlow(emptyMap<String, List<ChatMessage>>())

    private val reported = MutableStateFlow(emptySet<String>())

    override fun messages(matchId: String): Flow<List<ChatMessage>> = combine(sent, reported) { all, hidden ->
        (seed + all[matchId].orEmpty()).filterNot { "$matchId/${it.id}" in hidden }
    }

    // Nothing is sent: the sample only hides the message on this device.
    override suspend fun report(matchId: String, messageId: String, reason: ReportReason) =
        reported.update { it + "$matchId/$messageId" }

    override suspend fun send(matchId: String, author: ChatAuthor, text: String) = sent.update { all ->
        val current = all[matchId].orEmpty()
        val message = ChatMessage("$matchId-${current.size}", author, text, LocalTime.now())
        all + (matchId to current + message)
    }

    private val seed: List<ChatMessage> = listOf(
        Triple("golazo_10", Team("Barcelona", "BAR"), "¡Qué partidazo nos espera!"),
        Triple("la_pulga", Team("Argentina", "ARG"), "Yo veo un 2-1, apunten"),
        Triple("muro_azul", Team("Chelsea", "CHE"), "La clave va a estar en el mediocampo"),
        Triple("hincha504", Team("Real Madrid", "RMA"), "Ojo con las bajas, pueden pesar"),
        Triple("tiki_taka", null, "Saludos a todos 👋"),
    ).mapIndexed { i, (name, team, text) ->
        ChatMessage("seed-$i", ChatAuthor(sampleUserId(name), name, team), text, LocalTime.of(18, 40 + i * 3))
    }
}
