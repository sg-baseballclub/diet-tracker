package com.example.diettracker.data

/** よく食べる食品のカロリープリセット(目安) */
data class FoodPreset(val name: String, val kcal: Int)

/** 主な運動の MET 値プリセット(厳密な運動強度ガイドに基づく目安) */
data class ExercisePreset(val name: String, val met: Float)

object Presets {

    /** 初回起動時に食事プリセットへ投入するデフォルト値 */
    val foods: List<FoodPresetEntity> = listOf(
        FoodPreset("白ごはん 150g", 252),
        FoodPreset("おにぎり 1個", 180),
        FoodPreset("食パン 1枚", 168),
        FoodPreset("うどん 1杯", 330),
        FoodPreset("そば 1杯", 360),
        FoodPreset("ラーメン 1杯", 480),
        FoodPreset("牛丼(並)", 630),
        FoodPreset("カレーライス", 640),
        FoodPreset("寿司 8貫", 400),
        FoodPreset("ハンバーガー", 480),
        FoodPreset("ピザ 1切れ", 250),
        FoodPreset("サラダ", 80),
        FoodPreset("鶏むね肉 100g", 190),
        FoodPreset("味噌汁 1杯", 60),
        FoodPreset("バナナ 1本", 86),
        FoodPreset("リンゴ 1個", 120),
        FoodPreset("ヨーグルト", 60),
        FoodPreset("アイスクリーム", 200),
        FoodPreset("ビール 350ml", 140),
        FoodPreset("日本酒 1合", 185)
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
