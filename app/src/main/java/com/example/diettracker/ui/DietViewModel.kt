package com.example.diettracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.diettracker.analysis.GeminiAnalyzer
import com.example.diettracker.analysis.WeeklyAnalyzer
import com.example.diettracker.data.ExerciseRecord
import com.example.diettracker.data.FoodPresetEntity
import com.example.diettracker.data.MealRecord
import com.example.diettracker.data.TimerPresetEntity
import com.example.diettracker.data.UserProfile
import com.example.diettracker.data.WeightRecord
import com.example.diettracker.di.ServiceLocator
import com.example.diettracker.util.ApiKeyStore
import com.example.diettracker.util.CalorieCalculator
import com.example.diettracker.util.dbString
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** 週間AI分析カードの表示状態 */
data class AiAdviceState(
    val loading: Boolean = false,
    val usedGemini: Boolean = false,
    val text: String? = null,
    val error: String? = null
)

/** Gemini による食事カロリー推定の表示状態 */
data class EstimateState(
    val loading: Boolean = false,
    val kcal: Int? = null,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DietViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ServiceLocator.repository(app)
    private val todayDb: String = LocalDate.now().dbString()
    private val weekFromDb: String = LocalDate.now().minusDays(6).dbString()

    // ---- 全体重(グラフ・進捗用) ----
    val weights: StateFlow<List<WeightRecord>> = repo.weights()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- プロフィール ----
    val profile: StateFlow<UserProfile?> = repo.profile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ---- 選択中の日付(食事・運動タブで使用) ----
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val meals: StateFlow<List<MealRecord>> =
        _selectedDate.flatMapLatest { repo.mealsOn(it.dbString()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val exercises: StateFlow<List<ExerciseRecord>> =
        _selectedDate.flatMapLatest { repo.exercisesOn(it.dbString()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- 本日の記録(ホーム用) ----
    val todayMeals: StateFlow<List<MealRecord>> = repo.mealsOn(todayDb)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayExercises: StateFlow<List<ExerciseRecord>> = repo.exercisesOn(todayDb)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- 今週の記録(AI分析用) ----
    val weekMeals: StateFlow<List<MealRecord>> = repo.mealsBetween(weekFromDb, todayDb)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val weekExercises: StateFlow<List<ExerciseRecord>> = repo.exercisesBetween(weekFromDb, todayDb)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- AI設定のバージョン(キー保存後に再分析を促す) ----
    private val _settingsVersion = MutableStateFlow(0)
    val settingsVersion: StateFlow<Int> = _settingsVersion.asStateFlow()

    private val _aiAdvice = MutableStateFlow(AiAdviceState())
    val aiAdvice: StateFlow<AiAdviceState> = _aiAdvice.asStateFlow()

    // ---- 食事・タイマーのカスタムプリセット ----
    val foodPresets: StateFlow<List<FoodPresetEntity>> = repo.foodPresets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val timerPresets: StateFlow<List<TimerPresetEntity>> = repo.timerPresets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addFoodPreset(name: String, kcal: Int) = viewModelScope.launch {
        repo.addFoodPreset(name, kcal)
    }

    fun deleteFoodPreset(id: Long) = viewModelScope.launch { repo.deleteFoodPreset(id) }

    fun addTimerPreset(label: String, prepareSec: Int, trainSec: Int, restSec: Int, rounds: Int) =
        viewModelScope.launch {
            repo.addTimerPreset(label, prepareSec, trainSec, restSec, rounds)
        }

    fun deleteTimerPreset(id: Long) = viewModelScope.launch { repo.deleteTimerPreset(id) }

    // ---- Gemini による食事カロリー推定 ----
    private val _estimate = MutableStateFlow(EstimateState())
    val estimate: StateFlow<EstimateState> = _estimate.asStateFlow()

    fun resetEstimate() {
        _estimate.value = EstimateState()
    }

    fun estimateKcal(mealName: String) = viewModelScope.launch {
        val key = ApiKeyStore.apiKey(getApplication())
        if (key.isEmpty()) {
            _estimate.value = EstimateState(error = "右上の設定でGemini APIキーを保存すると使えます")
            return@launch
        }
        _estimate.value = EstimateState(loading = true)
        val result = GeminiAnalyzer.estimateKcal(key, ApiKeyStore.model(getApplication()), mealName)
        _estimate.value = result.fold(
            onSuccess = { EstimateState(kcal = it) },
            onFailure = { EstimateState(error = it.message ?: "推定に失敗しました") }
        )
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    // ---- 書き込み操作 ----
    fun saveProfile(name: String, heightCm: Float, goalWeightKg: Float, apiKey: String, model: String) =
        viewModelScope.launch {
            val current = profile.value ?: UserProfile()
            repo.saveProfile(current.copy(name = name, heightCm = heightCm, goalWeightKg = goalWeightKg))
            ApiKeyStore.set(getApplication(), apiKey, model)
            _settingsVersion.value += 1
        }

    fun addWeight(weightKg: Float, memo: String = "") = viewModelScope.launch {
        repo.addWeight(todayDb, weightKg, memo)
    }

    fun deleteWeight(id: Long) = viewModelScope.launch { repo.deleteWeight(id) }

    fun addMeal(name: String, kcal: Int) = viewModelScope.launch {
        repo.addMeal(_selectedDate.value.dbString(), name, kcal)
    }

    fun deleteMeal(id: Long) = viewModelScope.launch { repo.deleteMeal(id) }

    fun addExercise(name: String, met: Float, minutes: Int) = viewModelScope.launch {
        val bodyWeight = weights.value.lastOrNull()?.weightKg ?: 60f
        repo.addExercise(_selectedDate.value.dbString(), name, met, minutes, bodyWeight)
    }

    fun deleteExercise(id: Long) = viewModelScope.launch { repo.deleteExercise(id) }

    /**
     * 週間AI分析を依頼する。
     * APIキー未設定ならルールベース分析、設定済みなら Gemini API を呼び、
     * 失敗した場合はルールベース分析にフォールバックしてエラーを添える。
     */
    fun requestAiAdvice() = viewModelScope.launch {
        val analysis = WeeklyAnalyzer.analyze(
            weights = weights.value,
            weekMeals = weekMeals.value,
            weekExercises = weekExercises.value,
            goalKg = profile.value?.goalWeightKg?.takeIf { it > 0f },
            weekFromDb = weekFromDb
        )
        val fallback = analysis.advices.joinToString("\n") { "・$it" }
        val key = ApiKeyStore.apiKey(getApplication())
        if (key.isEmpty()) {
            _aiAdvice.value = AiAdviceState(usedGemini = false, text = fallback)
            return@launch
        }

        _aiAdvice.value = AiAdviceState(loading = true)
        val result = GeminiAnalyzer.generateAdvice(
            apiKey = key,
            model = ApiKeyStore.model(getApplication()),
            analysis = analysis
        )
        _aiAdvice.value = result.fold(
            onSuccess = { AiAdviceState(usedGemini = true, text = it) },
            onFailure = { AiAdviceState(usedGemini = false, text = fallback, error = it.message) }
        )
    }
}
