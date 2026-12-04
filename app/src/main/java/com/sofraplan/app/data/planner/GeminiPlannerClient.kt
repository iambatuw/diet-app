package com.sofraplan.app.data.planner

import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.data.model.UserPreferences
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

object GeminiPlannerClient {

    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class GeminiRequest(val contents: List<GeminiContent>)

    @Serializable
    private data class GeminiContent(val parts: List<GeminiPart>)

    @Serializable
    private data class GeminiPart(val text: String)

    /**
     * Kullanıcı ayarlarda isteğe bağlı Gemini API anahtarı girdiyse,
     * yerel katalogdaki uygun tarif ID'lerinden 7 günlük haftalık dağılım önerisi ister.
     * Ağ veya anahtar hatasında null dönerek yerel akıllı motora kesintisiz devreder.
     */
    suspend fun suggestWeeklyRecipeIds(prefs: UserPreferences): Map<Int, Map<MealSlot, String>>? {
        val apiKey = prefs.geminiApiKey.trim()
        if (apiKey.isBlank()) return null

        return withContext(Dispatchers.IO) {
            runCatching {
                val enabledSlots = prefs.mealSlots.filter { it.enabled }.map { it.slot }
                val shuffleRng = Random(prefs.plannerSeed xor prefs.weekCounter.toLong())
                val allowedBySlot = enabledSlots.associateWith { slot ->
                    RecipeCatalog.allRecipes
                        .filter { MealPlannerEngine.passesHardConstraints(it, slot, prefs) }
                        .shuffled(shuffleRng)
                        .joinToString(", ") { "${it.id}(${it.calories}kcal,${it.proteinGrams}gP,${it.cuisineVibes.joinToString("/") { v -> v.name }})" }
                }
                val lovedCuisines = prefs.cuisineDecisions
                    .filterValues { it == SwipeDecision.LOVE }
                    .keys
                    .joinToString(", ") { it.name }

                val prompt = buildString {
                    appendLine("Sen bir Türk mutfak ve beslenme planlayıcısısın.")
                    appendLine("Market: ${prefs.market.displayName}, Kişi: ${prefs.personCount}, Haftalık Bütçe: ${prefs.weeklyBudgetTl} TL.")
                    appendLine("Günlük Hedef: ${prefs.dailyCalorieTarget} kcal, En az ${prefs.dailyProteinMinGrams} g protein.")
                    if (lovedCuisines.isNotBlank()) {
                        appendLine("Sevilen yöre/mutfakların tüm yemeklerini tekrar etmeden haftaya yay: $lovedCuisines.")
                    }
                    appendLine("Önceki haftalarda çıkanlardan farklı seç: ${prefs.recentRecipeHistory.distinct().takeLast(35).joinToString(", ")}.")
                    appendLine("Uygun tarif ID listesi:")
                    allowedBySlot.forEach { (slot, list) -> appendLine("- ${slot.name}: $list") }
                    appendLine("Sadece saf JSON döndür: {\"days\":[{\"day\":0,\"meals\":{\"KAHVALTI\":\"id\",...}}, ... 0..6]}")
                }

                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 12000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("x-goog-api-key", apiKey)
                }

                val body = json.encodeToString(
                    GeminiRequest(listOf(GeminiContent(listOf(GeminiPart(prompt)))))
                )
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

                if (conn.responseCode !in 200..299) {
                    conn.disconnect()
                    return@runCatching null
                }

                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val root = json.parseToJsonElement(responseText).jsonObject
                val text = root["candidates"]?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("content")?.jsonObject?.get("parts")?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("text")?.jsonPrimitive?.content ?: return@runCatching null

                val cleanJson = text
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val parsed = json.parseToJsonElement(cleanJson).jsonObject
                val daysArray = parsed["days"]?.jsonArray ?: return@runCatching null

                val result = mutableMapOf<Int, Map<MealSlot, String>>()
                for (element in daysArray) {
                    val obj = element.jsonObject
                    val dayIdx = obj["day"]?.jsonPrimitive?.content?.toIntOrNull() ?: continue
                    val mealsObj = obj["meals"]?.jsonObject ?: continue
                    val slotMap = mutableMapOf<MealSlot, String>()
                    for ((slotKey, idEl) in mealsObj) {
                        val slot = runCatching { MealSlot.valueOf(slotKey) }.getOrNull() ?: continue
                        val recipeId = idEl.jsonPrimitive.content
                        if (RecipeCatalog.byId(recipeId) != null) {
                            slotMap[slot] = recipeId
                        }
                    }
                    result[dayIdx] = slotMap
                }
                result.takeIf { it.size == 7 }
            }.getOrNull()
        }
    }
}
