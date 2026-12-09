package com.whatsappdotestemunho

enum class MessageSender {
    CHARACTER,
    PLAYER
}

data class ChatMessage(
    val text: String,
    val sender: MessageSender,
    val time: String
)
