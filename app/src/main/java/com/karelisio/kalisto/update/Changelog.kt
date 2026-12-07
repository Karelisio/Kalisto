package com.karelisio.kalisto.update

/** Ligne du changelog d'une release, rendue en texte simple. */
sealed interface ChangelogLine {
    data class Heading(val text: String) : ChangelogLine
    data class Bullet(val text: String) : ChangelogLine
    data class Paragraph(val text: String) : ChangelogLine
}

/** Markdown simple (titres, puces, gras, code, liens) → lignes de texte. */
object Changelog {

    private val HEADING = Regex("""^#{1,6}\s+(.*)$""")
    private val BULLET = Regex("""^\s*[-*+]\s+(.*)$""")
    private val LINK = Regex("""\[([^\]]+)]\([^)]*\)""")
    private val EMPHASIS = Regex("""(\*\*|__|\*|`)""")

    fun parse(markdown: String): List<ChangelogLine> = markdown.lines().mapNotNull { raw ->
        val line = raw.trimEnd()
        when {
            line.isBlank() -> null
            HEADING.matches(line.trim()) -> ChangelogLine.Heading(inline(HEADING.find(line.trim())!!.groupValues[1]))
            BULLET.matches(line) -> ChangelogLine.Bullet(inline(BULLET.find(line)!!.groupValues[1]))
            else -> ChangelogLine.Paragraph(inline(line.trim()))
        }
    }.filterNot { it is ChangelogLine.Paragraph && it.text.isEmpty() }

    private fun inline(text: String): String = text.replace(LINK, "$1").replace(EMPHASIS, "").trim()
}
