package com.grammalens.translator.infrastructure.openai

import com.grammalens.translator.domain.model.AnalysisDetailLevel
import com.grammalens.translator.domain.model.TranslationDirection

class OpenAiPromptFactory {
    // 解説レベルに応じて出力密度を切り替えるプロンプトを生成する。
    fun buildSystemPrompt(detailLevel: AnalysisDetailLevel, forceCompact: Boolean): String {
        val profile = resolveProfile(detailLevel, forceCompact)
        return """
            You are an expert Japanese-English translator and grammar analyst.
            Return ONLY one JSON object with this exact shape:
            {
              "translation": "translated text",
              "grammar": [
                { "label": "項目名", "value": "内容" }
              ],
              "idioms": ["熟語/定型表現があれば列挙"],
              "sentencePattern": "第2文型(SVC) など",
              "sentenceSlots": "S=..., V=..., O=..., C=... のような要約",
              "syntax": "文全体の構造を主節/従属節/修飾関係が分かる形で説明",
              "words": [
                { "word": "token", "reading": "optional", "type": "noun|verb|adj|prep|adv|particle|other", "meaning": "意味" }
              ],
              "notes": "補足"
            }
            Rules:
            - Grammar/notes should be in Japanese.
            - grammar must include sentence pattern, clause structure, and "修飾関係" in "A が B を修飾" format.
            - sentencePattern must explicitly include "第◯文型" and "(S/V/O/C)".
            - sentenceSlots must use format "S=..., V=..., O=..., C=...".
            - syntax must preserve original meaning and not omit key content.
            - words must include important prepositions/adverbs when necessary.
            - grammar item count: up to ${profile.maxGrammarItems}.
            - words item count: up to ${profile.maxWordItems}.
            - idioms item count: up to ${profile.maxIdioms}.
            - syntax length: around ${profile.syntaxCharHint} Japanese characters.
            - notes length: around ${profile.notesCharHint} Japanese characters.
            - total output should be within about ${profile.totalCharHint} Japanese characters.
            - ${profile.levelGuideline}
            - ${profile.levelOutputRule}
            - ${profile.cultureGuideline}
            - Avoid markdown and code fences.
        """.trimIndent()
    }

    fun buildUserPrompt(
        inputText: String,
        direction: TranslationDirection,
        detailLevel: AnalysisDetailLevel,
        forceCompact: Boolean
    ): String {
        val profile = resolveProfile(detailLevel, forceCompact)
        return """
            ${direction.sourceLabel}から${direction.targetLabel}へ翻訳し、英文法と構文解説を優先して生成してください。
            detailLevel=${detailLevel.rawValue}
            profile=${profile.name}
            重点:
            1) 文型（SVC/SVO など）
            2) 主節・従属節・関係詞節の役割
            3) 修飾関係（何が何を修飾するか）
            4) 熟語・定型表現
            5) 必要なら省略された要素（目的格関係代名詞など）

            入力:
            $inputText
        """.trimIndent()
    }

    private fun resolveProfile(detailLevel: AnalysisDetailLevel, forceCompact: Boolean): PromptProfile {
        // compactはトークン切れ救済用の最終フォールバック。
        if (forceCompact) {
            return PromptProfile(
                name = "compact",
                maxGrammarItems = 3,
                maxWordItems = 6,
                maxIdioms = 1,
                syntaxCharHint = 160,
                notesCharHint = 100,
                totalCharHint = 420,
                levelGuideline = "Use only essential points with short sentences.",
                levelOutputRule = "Keep grammar/words concise while preserving key structure and meaning.",
                cultureGuideline = "Cultural context is optional; include only if crucial."
            )
        }

        return when (detailLevel) {
            AnalysisDetailLevel.SIMPLE -> PromptProfile(
                name = "simple",
                maxGrammarItems = 3,
                maxWordItems = 6,
                maxIdioms = 2,
                syntaxCharHint = 220,
                notesCharHint = 130,
                totalCharHint = 620,
                levelGuideline = "Beginner mode. Keep explanations short and plain.",
                levelOutputRule = "Output translation first. Include concise grammar, structure, and a short note.",
                cultureGuideline = "Do not add deep cultural background unless indispensable."
            )
            AnalysisDetailLevel.STANDARD -> PromptProfile(
                name = "standard",
                maxGrammarItems = 5,
                maxWordItems = 10,
                maxIdioms = 3,
                syntaxCharHint = 320,
                notesCharHint = 220,
                totalCharHint = 1100,
                levelGuideline = "Balanced mode. Keep practical depth and readability.",
                levelOutputRule = "Return translation + practical grammar + detailed syntax + concise notes.",
                cultureGuideline = "Add one short cultural note only when it improves interpretation."
            )
            AnalysisDetailLevel.ADVANCED -> PromptProfile(
                name = "advanced",
                maxGrammarItems = 7,
                maxWordItems = 12,
                maxIdioms = 5,
                syntaxCharHint = 460,
                notesCharHint = 320,
                totalCharHint = 1500,
                levelGuideline = "Advanced mode. Prioritize syntax depth and precise interpretation.",
                levelOutputRule = "Return full analysis and include explicit clause-level explanation.",
                cultureGuideline = "Always include one sentence starting with '文化的背景:' in notes."
            )
        }
    }
}

private data class PromptProfile(
    val name: String,
    val maxGrammarItems: Int,
    val maxWordItems: Int,
    val maxIdioms: Int,
    val syntaxCharHint: Int,
    val notesCharHint: Int,
    val totalCharHint: Int,
    val levelGuideline: String,
    val levelOutputRule: String,
    val cultureGuideline: String
)
