package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.api.GeminiTranslationService
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class LiveTranslationViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        TranslationDatabase::class.java,
        "live_translation_database"
    ).fallbackToDestructiveMigration().build()

    private val repository = TranslationRepository(db.translationDao())
    private val geminiService = GeminiTranslationService()

    // UI Configuration
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    private val _isDualSplitPerspective = MutableStateFlow(true)
    val isDualSplitPerspective: StateFlow<Boolean> = _isDualSplitPerspective.asStateFlow()

    private val _langA = MutableStateFlow(LanguageSupport.getLanguageByCode("en"))
    val langA: StateFlow<AppLanguage> = _langA.asStateFlow()

    private val _langB = MutableStateFlow(LanguageSupport.getLanguageByCode("es"))
    val langB: StateFlow<AppLanguage> = _langB.asStateFlow()

    // Session states
    private val _currentSession = MutableStateFlow<SavedSession?>(null)
    val currentSession: StateFlow<SavedSession?> = _currentSession.asStateFlow()

    val subtitles: StateFlow<List<SubtitleItem>> = _currentSession
        .flatMapLatest { session ->
            if (session != null) {
                repository.getSubtitles(session.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversationHistory: StateFlow<List<SavedSession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Transcription audio state
    private val _isListeningA = MutableStateFlow(false)
    val isListeningA: StateFlow<Boolean> = _isListeningA.asStateFlow()

    private val _isListeningB = MutableStateFlow(false)
    val isListeningB: StateFlow<Boolean> = _isListeningB.asStateFlow()

    private val _transcriptionError = MutableStateFlow<String?>(null)
    val transcriptionError: StateFlow<String?> = _transcriptionError.asStateFlow()

    // Simulation Dialogue flow
    private val _selectedScenario = MutableStateFlow(SimulationScenarios.scenarios[0])
    val selectedScenario: StateFlow<DialogueScenario> = _selectedScenario.asStateFlow()

    private val _simulationStepIndex = MutableStateFlow(0)
    val simulationStepIndex: StateFlow<Int> = _simulationStepIndex.asStateFlow()

    // Selected context
    private val _selectedContext = MutableStateFlow("Travel & Dining")
    val selectedContext: StateFlow<String> = _selectedContext.asStateFlow()

    // Speech recognizer helper
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeSpeechSpeaker: String? = null // "A" or "B"

    init {
        // Automatically preheat / start a default translation session on startup
        startNewConversationSession()
    }

    fun toggleOfflineMode() {
        _isOfflineMode.value = !_isOfflineMode.value
    }

    fun togglePerspectiveLayout() {
        _isDualSplitPerspective.value = !_isDualSplitPerspective.value
    }

    fun setLanguages(langA: AppLanguage, langB: AppLanguage) {
        _langA.value = langA
        _langB.value = langB
        startNewConversationSession()
    }

    fun selectScenario(scenario: DialogueScenario) {
        _selectedScenario.value = scenario
        _simulationStepIndex.value = 0
        setLanguages(
            LanguageSupport.getLanguageByCode(scenario.langA),
            LanguageSupport.getLanguageByCode(scenario.langB)
        )
    }

    fun setContext(contextMode: String) {
        _selectedContext.value = contextMode
    }

    fun startNewConversationSession() {
        viewModelScope.launch {
            val title = "Chat with ${_langB.value.flag} (${_langB.value.name})"
            val sessionId = repository.createSession(
                title = title,
                langA = _langA.value.code,
                langB = _langB.value.code
            )
            _currentSession.value = SavedSession(
                id = sessionId,
                title = title,
                langA = _langA.value.code,
                langB = _langB.value.code
            )
            _simulationStepIndex.value = 0
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_currentSession.value?.id == sessionId) {
                _currentSession.value = null
            }
        }
    }

    fun selectPreviousSession(session: SavedSession) {
        _currentSession.value = session
        _langA.value = LanguageSupport.getLanguageByCode(session.langA)
        _langB.value = LanguageSupport.getLanguageByCode(session.langB)
        _simulationStepIndex.value = 0
    }

    // Direct translation pipeline (typed, simulated, or transcribed)
    fun processSpeechInput(sender: String, originalText: String) {
        if (originalText.isBlank()) return
        val session = _currentSession.value ?: return

        val sourceLang = if (sender == "A") _langA.value.code else _langB.value.code
        val targetLang = if (sender == "A") _langB.value.code else _langA.value.code

        viewModelScope.launch {
            val translatedText = if (_isOfflineMode.value) {
                // Offline fallback logic using local phrase translation rules
                LanguageSupport.translateOffline(originalText, sourceLang, targetLang)
            } else {
                // Online high fidelity translation using Gemini API
                val result = geminiService.translateText(
                    text = originalText,
                    sourceLanguage = LanguageSupport.getLanguageByCode(sourceLang).name,
                    targetLanguage = LanguageSupport.getLanguageByCode(targetLang).name,
                    contextMode = _selectedContext.value
                )
                if (result.contains("API KEY INCOMPLETE") || result.contains("Error:")) {
                    // Failover gracefully to local offline pack if Gemini lacks key/internet
                    val backup = LanguageSupport.translateOffline(originalText, sourceLang, targetLang)
                    if (result.contains("API KEY INCOMPLETE")) {
                        "$backup (Please config GEMINI_API_KEY in Secrets)"
                    } else {
                        "$backup (Offline Backup)"
                    }
                } else {
                    result
                }
            }

            // Save caption item to persistent local room database
            repository.addSubtitle(
                SubtitleItem(
                    sessionId = session.id,
                    sender = sender,
                    originalText = originalText,
                    translatedText = translatedText,
                    originalLang = sourceLang,
                    targetLang = targetLang
                )
            )
        }
    }

    // Simulates a conversation turn back and forth
    fun triggerSimulatedConversationTurn() {
        val scenario = _selectedScenario.value
        val steps = scenario.dialogueSteps
        val index = _simulationStepIndex.value

        if (index < steps.size) {
            val step = steps[index]
            processSpeechInput(step.speaker, step.text)
            _simulationStepIndex.value = index + 1
        } else {
            // Restart loop if completed
            _simulationStepIndex.value = 0
            startNewConversationSession()
        }
    }

    // NATIVE SPEECH RECOGNIZER API (Fully functional when deployed on real physical phone)
    fun startListeningNative(context: Context, speaker: String) {
        stopListeningNative()
        _transcriptionError.value = null
        activeSpeechSpeaker = speaker

        if (speaker == "A") {
            _isListeningA.value = true
        } else {
            _isListeningB.value = true
        }

        try {
            val languageCode = if (speaker == "A") _langA.value.voiceCode else _langB.value.voiceCode
            
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _isListeningA.value = false
                        _isListeningB.value = false
                    }

                    override fun onError(error: Int) {
                        val message = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                            SpeechRecognizer.ERROR_CLIENT -> "Client connection error"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                            SpeechRecognizer.ERROR_NETWORK -> "Network error"
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                            SpeechRecognizer.ERROR_NO_MATCH -> "No transcription match found"
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech server is busy"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                            else -> "Transcription Error ($error)"
                        }
                        _transcriptionError.value = message
                        _isListeningA.value = false
                        _isListeningB.value = false
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()
                        if (!text.isNullOrEmpty()) {
                            processSpeechInput(speaker, text)
                        } else {
                            _transcriptionError.value = "No voice matches"
                        }
                        _isListeningA.value = false
                        _isListeningB.value = false
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }

            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _transcriptionError.value = "Unsupported on this device. Use text or simulate instead."
            _isListeningA.value = false
            _isListeningB.value = false
        }
    }

    fun stopListeningNative() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.e("TranslationViewModel", "Error finishing recognizer", e)
        }
        speechRecognizer = null
        _isListeningA.value = false
        _isListeningB.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopListeningNative()
        db.close()
    }
}
