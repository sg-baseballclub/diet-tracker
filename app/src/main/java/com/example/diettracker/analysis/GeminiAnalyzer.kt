package com.example.diettracker.analysis

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Gemini API で週間アドバイスを生成するクライアント。
 * レスポンスは「・」で始まる箇条書き(3〜5行)を想定し、失敗時は
 * 呼び出し側が WeeklyAnalyzer のルールベース分析にフォールバックします。
 */
object GeminiAnalyzer {

    /** 2026年12月時点の安定版(無料枠あり)。設定画面で変更可能。 */
    const val DEFAULT_MODEL = "gemini-helium"

    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent"

    /** 週間分析結果をプロンプトに変換(単体テスト対象) */
    fun buildPrompt(a: WeeklyAnalysis): String {
        val sb = StringBuilder()
        sb.appendLine("あなたはダイエットとトレーニングのコーチです。次の1週間の記録を読み取り、次週への具体的なアドバイスを日本語で3〜5個考えてください。")
        sb.appendLine("出力は各行「・」で始まる箇条書きのみ。前置き・見出し・挨拶は書かないでください。数字は根拠として与えた記録の値を引用してください。")
        sb.appendLine()
        sb.appendLine("【1週間の記録】")
        sb.appendLine("- 体重変化: ${a.weightChangeKg?.let { String.format(Locale.US, "%+.1f", it) + "kg" } ?: "判定不能(記録不足)"}")
        sb.appendLine("- 現在体重: ${a.currentWeightKg?.let { String.format(Locale.US, "%.1f", it) + "kg" } ?: "未記録"}")
        sb.appendLine("- 目標体重: ${a.goalKg?.let { String.format(Locale.US, "%.1f", it) + "kg" } ?: "未設定"}")
        sb.appendLine("- 1日平均の摂取カロリー: ${a.avgIntakeKcal}kcal")
        sb.appendLine("- 1日平均の消費カロリー: ${a.avgBurnedKcal}kcal")
        sb.appendLine("- 1日平均のカロリー収支: ${a.avgBalanceKcal}kcal")
        sb.appendLine("- 運動を記録した日数: ${a.exerciseDays}日/週")
        sb.appendLine("- 何かを記録した日数: ${a.recordedDays}日/週")
        sb.appendLine("- 連続記録日数: ${a.streakDays}日")
        return sb.toString()
    }

    /** Gemini API を呼び、テキスト応答を返す共通部品。失敗は Result.failure。 */
    private suspend fun postGenerate(apiKey: String, model: String, prompt: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = URL(ENDPOINT.format(model)).openConnection() as HttpURLConnection
                try {
                    conn.requestMethod = "POST"
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.setRequestProperty("x-goog-api-key", apiKey)
                    conn.connectTimeout = 15_000
                    conn.readTimeout = 30_000
                    conn.doOutput = true

                    val body = JSONObject().put(
                        "contents",
                        JSONArray().put(
                            JSONObject().put(
                                "parts",
                                JSONArray().put(JSONObject().put("text", prompt))
                            )
                        )
                    )
                    conn.outputStream.use { it.write(body.toString().toByteArray()) }

                    val code = conn.responseCode
                    val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.use { it.readText() } ?: ""
                    if (code !in 200..299) {
                        throw IOException("Gemini API error (HTTP $code): ${text.take(200)}")
                    }

                    val parts = JSONObject(text)
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                    buildString {
                        for (i in 0 until parts.length()) {
                            append(parts.getJSONObject(i).optString("text"))
                        }
                    }.trim().ifEmpty { throw IOException("Gemini API が空の応答を返しました") }
                } finally {
                    conn.disconnect()
                }
            }
        }

    /** 週間アドバイスを生成(「・」箇条書き想定)。失敗時は呼び出し側がフォールバック。 */
    suspend fun generateAdvice(
        apiKey: String,
        model: String,
        analysis: WeeklyAnalysis
    ): Result<String> = postGenerate(apiKey, model, buildPrompt(analysis))

    /** 食事カロリー推定のプロンプト(単体テスト対象) */
    fun estimatePrompt(mealName: String): String =
        "「${mealName}」を1食として食べた場合のカロリーを、最も一般的な量で見積もり、" +
            "kcalの整数だけを出力してください。数字以外(単位・説明・句読点)は一切書かないでください。"

    /** 応答テキストから最初の整数を読み取る(単体テスト対象) */
    fun parseEstimatedKcal(text: String): Int? =
        Regex("\\d+").find(text)?.value?.toIntOrNull()

    /** 食事名からカロリーを推定(kcal)。失敗時は Result.failure。 */
    suspend fun estimateKcal(apiKey: String, model: String, mealName: String): Result<Int> =
        postGenerate(apiKey, model, estimatePrompt(mealName)).mapCatching { text ->
            parseEstimatedKcal(text) ?: throw IOException("カロリーを推定できませんでした: ${text.take(100)}")
        }
}
