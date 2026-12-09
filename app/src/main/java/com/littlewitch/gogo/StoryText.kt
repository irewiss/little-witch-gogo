package com.littlewitch.gogo

import android.content.Context

/**
 * The Grimoire's Story texts, read from assets/story/ch1.txt (written in the story thread, 2026-12-09):
 * per beat the in-game narration ("N:" lines), the Journal entry (">" lines are Gogo's bubbles) and the
 * locked teaser; then the place pages with their layers. Replacing that file updates the texts.
 */
object StoryText {
    sealed class Para { data class Text(val s: String) : Para(); data class Say(val s: String) : Para() }
    data class Entry(val id: String, val title: String, val narration: List<String>, val body: List<Para>, val teaser: String?)
    data class Layer(val title: String, val tier: Int, val unlock: String?, val body: String)
    data class Page(val name: String, val subtitle: String, val layers: List<Layer>)
    data class Book(val beats: Map<String, Entry>, val places: Map<String, Page>)

    @Volatile private var book: Book? = null

    fun get(ctx: Context): Book = book ?: synchronized(this) {
        book ?: parse(ctx.assets.open("story/ch1.txt").bufferedReader().use { it.readText() }).also { book = it }
    }
    fun beat(ctx: Context, id: String): Entry? = get(ctx).beats[id]
    fun place(ctx: Context, name: String): Page? = get(ctx).places[name.uppercase()]

    private val BEAT = Regex("""^BEAT (\w+) - (.+?) \[Tier.*$""")
    private val LAYER = Regex("""^(.+?) \[Tier (\d)(?:, (.+?))?\](?:\s*\(.*\))?\s*$""")
    private fun unquote(s: String) = s.trim().removePrefix("\"").removeSuffix("\"")

    fun parse(text: String): Book {
        val lines = text.replace("\r", "").lines()
        val beats = LinkedHashMap<String, Entry>()
        val places = LinkedHashMap<String, Page>()
        var i = 0
        var inPlaces = false
        while (i < lines.size) {
            val l = lines[i]
            if (l.trim() == "PLACE PAGES") { inPlaces = true; i++; continue }
            if (!inPlaces) {
                val m = BEAT.find(l)
                if (m == null) { i++; continue }
                val id = m.groupValues[1]
                var title = m.groupValues[2]
                val narr = ArrayList<String>()
                val body = ArrayList<Para>()
                var teaser: String? = null
                var inJournal = false
                val para = StringBuilder()
                fun flush() { if (para.isNotBlank()) body += Para.Text(para.toString().trim()); para.clear() }
                i++
                while (i < lines.size && !lines[i].startsWith("-----") && !lines[i].startsWith("=====")) {
                    val s = lines[i]
                    when {
                        s.startsWith("N:") -> narr += s.removePrefix("N:").trim()
                        s.startsWith("JOURNAL:") -> { inJournal = true; title = unquote(s.removePrefix("JOURNAL:")) }
                        s.startsWith("Locked teaser:") -> {
                            flush()
                            teaser = unquote(s.removePrefix("Locked teaser:")).takeUnless { it.startsWith("none") }
                            inJournal = false
                        }
                        inJournal && s.startsWith(">") -> { flush(); body += Para.Say(s.removePrefix(">").trim()) }
                        inJournal && s.isBlank() -> flush()
                        inJournal -> { if (para.isNotEmpty()) para.append(' '); para.append(s.trim()) }
                    }
                    i++
                }
                flush()
                beats[id] = Entry(id, title, narr, body, teaser)
                continue
            }
            // A place page: its name in capitals between two dashed lines.
            val name = l.trim()
            if (name.isNotEmpty() && name == name.uppercase() && name.all { it.isLetter() || it == ' ' } &&
                i > 0 && lines[i - 1].startsWith("-----")) {
                var subtitle = ""
                val layers = ArrayList<Layer>()
                var cur: Triple<String, Int, String?>? = null
                val para = StringBuilder()
                fun flushLayer() {
                    cur?.let { (t, tier, unlock) -> layers += Layer(t, tier, unlock, para.toString().trim()) }
                    para.clear(); cur = null
                }
                i++
                while (i < lines.size && !lines[i].startsWith("-----") && !lines[i].startsWith("=====")) {
                    val s = lines[i]
                    val lm = LAYER.find(s)
                    when {
                        s.startsWith("Subtitle:") -> subtitle = unquote(s.removePrefix("Subtitle:"))
                        lm != null -> {
                            flushLayer()
                            cur = Triple(lm.groupValues[1], lm.groupValues[2].toInt(), lm.groupValues[3].ifBlank { null })
                        }
                        cur != null && s.isBlank() -> if (para.isNotEmpty()) para.append("\n\n")
                        cur != null -> { if (para.isNotEmpty() && !para.endsWith("\n")) para.append(' '); para.append(s.trim()) }
                    }
                    i++
                }
                flushLayer()
                places[name] = Page(name.lowercase().replaceFirstChar { it.uppercase() }, subtitle, layers)
                continue
            }
            i++
        }
        return Book(beats, places)
    }
}
