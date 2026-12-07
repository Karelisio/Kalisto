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

    private val SECTION = Regex("""^##\s+v?(\S+)\s*$""")

    /**
     * Section `## X.Y.Z` de CHANGELOG.md (sans son titre), comme la publie le workflow de
     * release ; null si la version n'y figure pas ou si la section est vide.
     */
    fun section(markdown: String, version: String): String? {
        val lines = markdown.lines()
        val start = lines.indexOfFirst { SECTION.matchEntire(it.trim())?.groupValues?.get(1) == version }
        if (start < 0) return null
        val end = (start + 1 until lines.size).firstOrNull { lines[it].trimStart().startsWith("## ") } ?: lines.size
        return lines.subList(start + 1, end).joinToString("\n").trim().ifEmpty { null }
    }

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
