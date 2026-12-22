package com.footrel.app.data

/** Public ID shown in the profile and chat. Backend: replace with the ID assigned to the account. */
fun sampleUserId(username: String): String = "FR-%06d".format(username.lowercase().hashCode().mod(1_000_000))

/** Who signs a chat message. [favoriteTeam] is null until the user picks one. */
data class ChatAuthor(val id: String, val username: String, val favoriteTeam: Team?)
