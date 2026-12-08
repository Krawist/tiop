package com.tiop.core.ai

import com.tiop.core.data.recognize.DishPicker
import com.tiop.core.engine.recognize.GuessConfidence
import com.tiop.core.engine.recognize.PhotoGuess
import javax.inject.Inject
import javax.inject.Singleton

internal const val PICK_INSTRUCTIONS =
    "You recognise the dish on the plate of a photo, for a meal log in Cameroon. Choose it among the numbered " +
        "dishes, never another one. Green sauces such as ndolé, eru, okok and spinach look alike: say medium when " +
        "you hesitate, and give the second dish it may be. Answer 0 and none when the plate is none of them."

/** Default implementation for [DishPicker], through [ClaudeClient]. */
@Singleton
internal class ClaudeDishPicker @Inject constructor(
    private val keys: AiKeyRepository,
    private val claude: ClaudeClient,
) : DishPicker {
    override suspend fun canPick(): Boolean = keys.claudeKey() != null

    override suspend fun pick(photo: ByteArray, candidates: Map<String, String>, recent: List<String>): PhotoGuess? {
        val ids = candidates.keys.toList()
        val prompt = buildString {
            appendLine("Dishes:")
            ids.forEachIndexed { index, id -> appendLine("${index + 1}. ${candidates.getValue(id)}") }
            appendLine("Eaten lately: ${recent.joinToString().ifEmpty { "nothing logged" }}")
        }
        return claude.askAboutImage(
            instructions = PICK_INSTRUCTIONS,
            prompt = prompt,
            image = ClaudeImage(bytes = photo, mediaType = "image/jpeg"),
            answerType = DishPickAnswer::class.java,
        )?.let { answer ->
            // A number outside the list is read as « none »: the schema cannot restrict it to the candidates.
            val dish = ids.getOrNull(answer.choice - 1)
            PhotoGuess(
                dishId = dish,
                confidence = when {
                    dish == null -> GuessConfidence.None
                    answer.confidence == "high" -> GuessConfidence.High
                    else -> GuessConfidence.Medium
                },
                alternativeId = ids.getOrNull(answer.alternative - 1)?.takeIf { it != dish },
            )
        }
    }
}
