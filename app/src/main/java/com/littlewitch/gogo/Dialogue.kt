package com.littlewitch.gogo

import android.content.Context

/**
 * Gogo's lines, written by Raphael in the text files in assets/dialogue (format at the top of gogo.txt).
 * A block is a list of beats: a line Gogo says (tap to continue), or a choice of two answers, each with Gogo's
 * reaction; the line after a choice is shared. Several blocks with the same id: one is picked at random.
 */
object Dialogue {
    sealed class Beat {
        data class Line(val expr: String, val text: String) : Beat()
        data class Choice(val expr: String, val answers: List<Pair<String, String>>) : Beat()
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
        fun flushChoice() {
            if (answers.isNotEmpty()) { beats += Beat.Choice(expr, answers.toList()); answers = mutableListOf() }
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
                else -> { flushChoice(); beats += Beat.Line(expr, line) }
            }
        }
        flush()
        return out
    }

    /** A block by id with {tokens} filled in, or a visible placeholder when Raphael hasn't written it yet. */
    fun block(ctx: Context, id: String, tokens: Map<String, String> = emptyMap()): List<Beat> {
        val pick = load(ctx)[id]?.randomOrNull() ?: listOf(Beat.Line("happy", "[Line to write: $id]"))
        fun fill(s: String) = tokens.entries.fold(s) { acc, (k, v) -> acc.replace("{$k}", v) }
        return pick.map { b ->
            when (b) {
                is Beat.Line -> b.copy(text = fill(b.text))
                is Beat.Choice -> b.copy(answers = b.answers.map { fill(it.first) to fill(it.second) })
            }
        }
    }

    /** Every line of a block (one-liners for speech bubbles; faces ignored). */
    fun lines(ctx: Context, id: String): List<String> = block(ctx, id).filterIsInstance<Beat.Line>().map { it.text }

    fun has(ctx: Context, id: String) = load(ctx).containsKey(id)
}
