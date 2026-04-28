package com.gotcharacters.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gotcharacters.app.model.Character
import com.gotcharacters.app.network.CharacterService
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// State — what the UI renders
data class CharacterListState(
    val characters: List<Character> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchText: String = ""
)

// Events — one-shot actions the UI reacts to
sealed class CharacterListEvent {
    data class ShowError(val message: String) : CharacterListEvent()
    data class NavigateToDetail(val character: Character) : CharacterListEvent()
}

class CharacterListViewModel : ViewModel() {

    private val service = CharacterService()

    private val _state = MutableStateFlow(CharacterListState())
    val state: StateFlow<CharacterListState> = _state

    // Channel for one-shot events — same as SharedFlow but guarantees delivery
    private val _events = Channel<CharacterListEvent>()
    val events = _events.receiveAsFlow()

    private var allCharacters: List<Character> = emptyList()

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val characters = service.fetchCharacters()
                allCharacters = characters
                _state.update { it.copy(isLoading = false, characters = characters) }
            } catch (e: Exception) {
                val message = e.message ?: "Unknown error"
                _state.update { it.copy(isLoading = false, error = message) }
                _events.send(CharacterListEvent.ShowError(message))
            }
        }
    }

    fun onSearchTextChanged(text: String) {
        _state.update { it.copy(searchText = text) }
        val filtered = if (text.isEmpty()) allCharacters
        else allCharacters.filter { it.displayName.contains(text, ignoreCase = true) }
        _state.update { it.copy(characters = filtered) }
    }

    fun onCharacterClicked(character: Character) {
        viewModelScope.launch {
            _events.send(CharacterListEvent.NavigateToDetail(character))
        }
    }

    fun retry() = loadCharacters()
}