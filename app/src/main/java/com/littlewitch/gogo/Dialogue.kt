package com.littlewitch.gogo

import android.content.Context

/**
 * Gogo's lines, written by Raphael in the text files in assets/dialogue (format at the top of gogo.txt).
 * A block is a list of beats: a line Gogo says (tap to continue), or a choice of two answers, each with Gogo's
 * reaction; the line after a choice is shared. Several blocks with the same id: one is picked at random.
 */
object Dialogue {
    sealed class Beat {
        /** [wake]: Gogo may fall asleep on this line if the player stops tapping, and says this when she is woken (null: never). */
        data class Line(val expr: String, val text: String, val wake: String? = null) : Beat()
        /** [wakes]: the same for her reactions, by reaction. */
        data class Choice(val expr: String, val answers: List<Pair<String, String>>, val wakes: Map<String, String> = emptyMap()) : Beat()
    }

    private var blocks: Map<String, List<List<Beat>>>? = null

    fun load(ctx: Context): Map<String, List<List<Beat>>> {
        blocks?.let { return it }
        val out = LinkedHashMap<String, MutableList<List<Beat>>>()
        val files = ctx.assets.list("dialogue")?.filter { it.endsWith(".txt") } ?: emptyList()
        for (f in files) {
            val text = ctx.assets.open("dialogue/$f").bufferedReader().use { it.readText() }
            parse(text).forEach { (id, beats) -> out.getOrPut(id) { mutableListOf() } += beats }
        }
        return out.also { blocks = it }
    }

    fun parse(text: String): List<Pair<String, List<Beat>>> {
        val out = mutableListOf<Pair<String, List<Beat>>>()
        var id: String? = null
        var beats = mutableListOf<Beat>()
        var expr = "happy"
        var answers = mutableListOf<Pair<String, String>>()
        var wakes = emptyMap<String, String>()
        fun flushChoice() {
            if (answers.isNotEmpty()) { beats += Beat.Choice(expr, answers.toList(), wakes); answers = mutableListOf(); wakes = emptyMap() }
        }
        fun flush() {
            flushChoice()
            id?.let { if (beats.isNotEmpty()) out += it to beats.toList() }
            beats = mutableListOf(); expr = "happy"
        }
        for (raw in text.lines()) {
            val line = raw.trim()
            when {
                line.isEmpty() || line.startsWith("#") -> {}
                line.startsWith("===") -> { flush(); id = line.removePrefix("===").trim() }
                line.startsWith("(") && line.endsWith(")") -> { flushChoice(); expr = line.drop(1).dropLast(1).trim().lowercase() }
                line.startsWith("?") -> answers += line.drop(1).trim() to ""
                line.startsWith("-") && answers.isNotEmpty() ->
                    answers[answers.lastIndex] = answers.last().first to line.drop(1).trim()
                line.startsWith("~") -> {
                    val wake = line.drop(1).trim(); val said = beats.lastOrNull()
                    if (answers.isNotEmpty()) wakes = wakes + (answers.last().second to wake)
                    else if (said is Beat.Line) beats[beats.lastIndex] = said.copy(wake = wake)
                }
                else -> { flushChoice(); beats += Beat.Line(expr, line) }
            }
        }
        flush()
        return out
    }

    /** A line still in [brackets]: a note for Raphael saying what goes there, never shown to players. */
    fun placeholder(s: String) = s.trim().let { it.startsWith("[") && it.endsWith("]") }

    /** A block without its [bracket] placeholders. A choice keeps only its written answers; a placeholder reaction is dropped. */
    private fun written(beats: List<Beat>): List<Beat> = beats.mapNotNull { b ->
        when (b) {
            is Beat.Line -> b.takeUnless { placeholder(it.text) }
            is Beat.Choice -> b.answers.filterNot { placeholder(it.first) }.map { (a, r) -> a to (if (placeholder(r)) "" else r) }
                .takeIf { it.isNotEmpty() }?.let { b.copy(answers = it) }
        }
    }

    /**
     * A block by id with {tokens} filled in. Lines Raphael hasn't written yet (still in [brackets] in the file) are left
     * out, so a block made only of placeholders, or a missing one, is empty: the caller then goes straight on
     * (DialogueScreen closes at once on an empty list). The placeholders stay in the files for him (2026-12-24, bug B2 of
     * the transitions review: they showed in the game).
     */
    fun block(ctx: Context, id: String, tokens: Map<String, String> = emptyMap()): List<Beat> {
        val pick = load(ctx)[id]?.map { written(it) }?.filter { it.isNotEmpty() }?.randomOrNull() ?: return emptyList()
        fun fill(s: String) = tokens.entries.fold(s) { acc, (k, v) -> acc.replace("{$k}", v) }
        return pick.map { b ->
            when (b) {
                is Beat.Line -> b.copy(text = fill(b.text), wake = b.wake?.let(::fill))
                is Beat.Choice -> b.copy(answers = b.answers.map { fill(it.first) to fill(it.second) }, wakes = b.wakes.entries.associate { fill(it.key) to fill(it.value) })
            }
        }
    }

    /** Every line of a block (one-liners for speech bubbles; faces ignored). */
    fun lines(ctx: Context, id: String): List<String> = block(ctx, id).filterIsInstance<Beat.Line>().map { it.text }

    fun has(ctx: Context, id: String) = load(ctx).containsKey(id)
}
