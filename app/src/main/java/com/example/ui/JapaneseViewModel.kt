package com.example.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.api.GeminiService
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface QuizState {
    data object Idle : QuizState
    data class Active(
        val question: QuizQuestion,
        val selectedOption: String? = null,
        val isCorrect: Boolean? = null,
        val showExplanation: Boolean = false
    ) : QuizState
    data object Completed : QuizState
}

class JapaneseViewModel(
    private val repository: JapaneseRepository,
    private val geminiService: GeminiService
) : ViewModel() {

    // Seeding Status
    private val _isSeeded = MutableStateFlow(false)
    val isSeeded: StateFlow<Boolean> = _isSeeded.asStateFlow()

    // Database Streams
    val allQuestions: StateFlow<List<QuizQuestion>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allKanji: StateFlow<List<KanjiItem>> = repository.allKanji
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Category Filter
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Filtered Questions list
    val filteredQuestions: StateFlow<List<QuizQuestion>> = combine(allQuestions, _selectedCategory) { list, cat ->
        if (cat == "All") {
            list
        } else if (cat == "My Questions") {
            list.filter { it.isCustom }
        } else {
            list.filter { it.category == cat }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Core Quiz State Management
    private val _quizState = MutableStateFlow<QuizState>(QuizState.Idle)
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    private val _quizIndex = MutableStateFlow(0)
    val quizIndex: StateFlow<Int> = _quizIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _totalQuestionsInQuiz = MutableStateFlow(0)
    val totalQuestionsInQuiz: StateFlow<Int> = _totalQuestionsInQuiz.asStateFlow()

    // Gemini states
    private val _aiExplanation = MutableStateFlow<String?>(null)
    val aiExplanation: StateFlow<String?> = _aiExplanation.asStateFlow()

    private val _isExplainingLoading = MutableStateFlow(false)
    val isExplainingLoading: StateFlow<Boolean> = _isExplainingLoading.asStateFlow()

    private val _isGeneratingQuestion = MutableStateFlow(false)
    val isGeneratingQuestion: StateFlow<Boolean> = _isGeneratingQuestion.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    init {
        seedDatabase()
    }

    private fun seedDatabase() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
            _isSeeded.value = true
            // Initialize first quiz question if available
            startQuiz()
        }
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        startQuiz()
    }

    fun startQuiz() {
        viewModelScope.launch {
            val questionsList = filteredQuestions.first()
            if (questionsList.isNotEmpty()) {
                _quizIndex.value = 0
                _score.value = 0
                _totalQuestionsInQuiz.value = questionsList.size
                _aiExplanation.value = null
                _quizState.value = QuizState.Active(question = questionsList[0])
            } else {
                _quizState.value = QuizState.Idle
            }
        }
    }

    fun submitAnswer(option: String) {
        val state = _quizState.value
        if (state is QuizState.Active && state.selectedOption == null) {
            val isCorrect = option == state.question.correctOption
            if (isCorrect) {
                _score.value += 1
            }
            _quizState.value = state.copy(
                selectedOption = option,
                isCorrect = isCorrect,
                showExplanation = true
            )
        }
    }

    fun nextQuestion() {
        viewModelScope.launch {
            _aiExplanation.value = null
            val questionsList = filteredQuestions.first()
            val nextIdx = _quizIndex.value + 1
            if (nextIdx < questionsList.size) {
                _quizIndex.value = nextIdx
                _quizState.value = QuizState.Active(question = questionsList[nextIdx])
            } else {
                _quizState.value = QuizState.Completed
            }
        }
    }

    fun resetQuiz() {
        startQuiz()
    }

    fun askGeminiForExplanation() {
        val state = _quizState.value
        if (state is QuizState.Active) {
            viewModelScope.launch {
                _isExplainingLoading.value = true
                _aiExplanation.value = null
                val explanationResult = geminiService.explainQuestion(
                    questionText = state.question.questionText,
                    optionA = state.question.optionA,
                    optionB = state.question.optionB,
                    optionC = state.question.optionC,
                    optionD = state.question.optionD,
                    correctOption = state.question.correctOption
                )
                _aiExplanation.value = explanationResult
                _isExplainingLoading.value = false
            }
        }
    }

    fun generateAiQuestion(topic: String) {
        if (topic.trim().isEmpty()) {
            _uiMessage.value = "කරුණාකර මාතෘකාවක් ඇතුලත් කරන්න. (Please enter a topic.)"
            return
        }

        viewModelScope.launch {
            _isGeneratingQuestion.value = true
            _uiMessage.value = "කෘතිම බුද්ධිය ප්‍රශ්නය සකසමින් පවතී... (AI is generating the question...)"
            val newQuestion = geminiService.generateCustomQuestion(topic)
            if (newQuestion != null) {
                repository.insertQuestion(newQuestion)
                _uiMessage.value = "ප්‍රශ්නය සාර්ථකව නිපදවා ඇතුලත් කරන ලදී! (Question generated and saved!)"
                // Refresh list
                startQuiz()
            } else {
                _uiMessage.value = "ප්‍රශ්නය නිපදවීමට නොහැකි විය. කරුණාකර GEMINI_API_KEY සැකසුම පරීක්ෂා කරන්න. (AI Generation failed. Check API Key configuration.)"
            }
            _isGeneratingQuestion.value = false
        }
    }

    fun addUserQuestion(
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: String,
        explanation: String,
        category: String
    ) {
        viewModelScope.launch {
            val customQuestion = QuizQuestion(
                questionText = questionText,
                optionA = optionA,
                optionB = optionB,
                optionC = optionC,
                optionD = optionD,
                correctOption = correctOption,
                explanation = explanation,
                category = if (category.trim().isEmpty()) "My Questions" else category,
                isCustom = true
            )
            repository.insertQuestion(customQuestion)
            _uiMessage.value = "ප්‍රශ්නය සාර්ථකව එකතු කරන ලදී! (Question added successfully!)"
            startQuiz()
        }
    }

    fun addUserKanji(
        kanji: String,
        meaning: String,
        sinhalaMeaning: String,
        onyomi: String,
        kunyomi: String,
        examples: String
    ) {
        viewModelScope.launch {
            val customKanji = KanjiItem(
                kanji = kanji,
                meaning = meaning,
                sinhalaMeaning = sinhalaMeaning,
                onyomi = onyomi,
                kunyomi = kunyomi,
                examples = examples,
                grade = "Custom"
            )
            repository.insertKanji(customKanji)
            _uiMessage.value = "කන්ජි පදය සාර්ථකව එකතු කරන ලදී! (Kanji added successfully!)"
        }
    }

    fun toggleKanjiMastered(kanjiItem: KanjiItem) {
        viewModelScope.launch {
            repository.updateKanji(kanjiItem.copy(isMastered = !kanjiItem.isMastered))
        }
    }

    fun deleteQuestion(question: QuizQuestion) {
        viewModelScope.launch {
            repository.deleteQuestion(question)
            _uiMessage.value = "ප්‍රශ්නය ඉවත් කරන ලදී. (Question deleted.)"
            startQuiz()
        }
    }

    fun deleteKanji(kanjiItem: KanjiItem) {
        viewModelScope.launch {
            repository.deleteKanji(kanjiItem)
            _uiMessage.value = "කන්ජි පදය ඉවත් කරන ලදී. (Kanji card deleted.)"
        }
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }
}

class JapaneseViewModelFactory(
    private val repository: JapaneseRepository,
    private val geminiService: GeminiService
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JapaneseViewModel::class.java)) {
            return JapaneseViewModel(repository, geminiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
