package com.example.diettracker.data

/** よく食べる食品のカロリープリセット(目安) */
data class FoodPreset(val name: String, val kcal: Int)

/** 主な運動の MET 値プリセット(厳密な運動強度ガイドに基づく目安) */
data class ExercisePreset(val name: String, val met: Float)

object Presets {

    /** 初回起動時に食事プリセットへ投入するデフォルト値 */
    val foods: List<FoodPresetEntity> = listOf(
        FoodPresetEntity(name = "白ごはん 150g", kcal = 252),
        FoodPresetEntity(name = "おにぎり 1個", kcal = 180),
        FoodPresetEntity(name = "食パン 1枚", kcal = 168),
        FoodPresetEntity(name = "うどん 1杯", kcal = 330),
        FoodPresetEntity(name = "そば 1杯", kcal = 360),
        FoodPresetEntity(name = "ラーメン 1杯", kcal = 480),
        FoodPresetEntity(name = "牛丼(並)", kcal = 630),
        FoodPresetEntity(name = "カレーライス", kcal = 640),
        FoodPresetEntity(name = "寿司 8貫", kcal = 400),
        FoodPresetEntity(name = "ハンバーガー", kcal = 480),
        FoodPresetEntity(name = "ピザ 1切れ", kcal = 250),
        FoodPresetEntity(name = "サラダ", kcal = 80),
        FoodPresetEntity(name = "鶏むね肉 100g", kcal = 190),
        FoodPresetEntity(name = "味噌汁 1杯", kcal = 60),
        FoodPresetEntity(name = "バナナ 1本", kcal = 86),
        FoodPresetEntity(name = "リンゴ 1個", kcal = 120),
        FoodPresetEntity(name = "ヨーグルト", kcal = 60),
        FoodPresetEntity(name = "アイスクリーム", kcal = 200),
        FoodPresetEntity(name = "ビール 350ml", kcal = 140),
        FoodPresetEntity(name = "日本酒 1合", kcal = 185)
    )

    val exercises: List<ExercisePreset> = listOf(
        ExercisePreset("ウォーキング", 3.5f),
        ExercisePreset("ジョギング", 7.0f),
        ExercisePreset("ランニング", 8.0f),
        ExercisePreset("自転車", 6.8f),
        ExercisePreset("水泳", 6.0f),
        ExercisePreset("ヨガ", 2.5f),
        ExercisePreset("筋力トレーニング", 3.5f),
        ExercisePreset("ストレッチ", 2.3f),
        ExercisePreset("階段上り", 8.8f),
        ExercisePreset("ダンス", 5.0f),
        ExercisePreset("テニス", 7.3f),
        ExercisePreset("サッカー", 7.0f),
        ExercisePreset("掃除", 3.0f),
        ExercisePreset("ガーデニング", 3.8f)
    )

    /** 初回起動時にタイマープリセットへ投入するデフォルト値 */
    val timerDefaults: List<TimerPresetEntity> = listOf(
        TimerPresetEntity(label = "Tabata 10/20 ×8", prepareSec = 10, trainSec = 20, restSec = 10, rounds = 8),
        TimerPresetEntity(label = "HIIT 15/45 ×6", prepareSec = 15, trainSec = 45, restSec = 15, rounds = 6),
        TimerPresetEntity(label = "筋トレ 20/40/60 ×5", prepareSec = 20, trainSec = 40, restSec = 60, rounds = 5),
        TimerPresetEntity(label = "自重 30/30 ×10", prepareSec = 5, trainSec = 30, restSec = 30, rounds = 10)
    )
}
