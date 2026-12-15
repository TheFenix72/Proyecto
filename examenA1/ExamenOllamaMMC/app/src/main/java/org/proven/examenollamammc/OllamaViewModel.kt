package org.proven.examenollamammc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val pregunta: String = "",
    val resposta: String = "",
    val carregant: Boolean = false,
    val error: String? = null
)

class OllamaViewModel(
    private val client: OllamaClient = OllamaClient()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun actualitzaPregunta(novaPregunta: String) {
        _uiState.update { it.copy(pregunta = novaPregunta, error = null) }
    }

    fun preguntar() {
        val textPregunta = _uiState.value.pregunta.trim()
        if (textPregunta.isEmpty()) {
            _uiState.update { it.copy(error = "Escriu una pregunta abans d'enviar.") }
            return
        }

        _uiState.update {
            it.copy(
                carregant = true,
                error = null,
                resposta = ""
            )
        }

        viewModelScope.launch {
            try {
                val respostaText = client.generarResposta(textPregunta)
                _uiState.update {
                    it.copy(
                        resposta = respostaText,
                        carregant = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        carregant = false,
                        error = e.message ?: "Error de connexió amb Ollama"
                    )
                }
            }
        }
    }
}