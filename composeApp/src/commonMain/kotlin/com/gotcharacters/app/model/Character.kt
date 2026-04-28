package com.gotcharacters.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Character(
    val url: String = "",
    val name: String = "",
    val gender: String = "",
    val culture: String = "",
    val born: String = "",
    val died: String = "",
    val titles: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    val father: String = "",
    val mother: String = "",
    val spouse: String = "",
    val allegiances: List<String> = emptyList(),
    val books: List<String> = emptyList(),
    @SerialName("povBooks")
    val povBooks: List<String> = emptyList(),
    @SerialName("tvSeries")
    val tvSeries: List<String> = emptyList(),
    @SerialName("playedBy")
    val playedBy: List<String> = emptyList()
) {
    val id: Int get() = url.split("/").lastOrNull()?.toIntOrNull() ?: 0
    val displayName: String get() = name.ifEmpty { aliases.firstOrNull() ?: "Unknown" }
    val displayCulture: String get() = culture.ifEmpty { "Unknown culture" }
    val displayBorn: String get() = born.ifEmpty { "Birth unknown" }
    val displayDied: String get() = died.ifEmpty { "Alive / unknown" }
}