package com.gotcharacters.app.network

import com.gotcharacters.app.model.Character
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class CharacterService {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun fetchCharacters(page: Int = 1, pageSize: Int = 25): List<Character> {
        return client.get("https://anapioficeandfire.com/api/characters") {
            parameter("page", page)
            parameter("pageSize", pageSize)
        }.body()
    }

    suspend fun searchCharacters(name: String): List<Character> {
        return client.get("https://anapioficeandfire.com/api/characters") {
            parameter("name", name)
        }.body()
    }
}