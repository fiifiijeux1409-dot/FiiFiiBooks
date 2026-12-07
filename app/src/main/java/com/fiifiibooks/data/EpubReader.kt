
package com.fiifiibooks.data

import android.content.Context
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.net.URI
import java.util.zip.ZipInputStream

data class EpubChapter(
    val title: String,
    val content: String,
    val filePath: String
)

data class EpubContent(
    val title: String,
    val author: String,
    val chapters: List<EpubChapter>
)

class EpubReader(private val context: Context) {

    fun read(uri: Uri): EpubContent {
        val files = mutableMapOf<String, ByteArray>()

        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry

                while (entry != null) {
                    if (!entry.isDirectory) {
                        files[entry.name] = zip.readBytes()
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        } ?: throw IllegalArgumentException("Impossible d'ouvrir le EPUB")

        val container = files["META-INF/container.xml"]
            ?: throw IllegalArgumentException("Structure EPUB invalide")

        val packagePath = findPackagePath(container)
        val packageDocument = files[packagePath]
            ?: throw IllegalArgumentException("Fichier OPF introuvable")

        val metadata = readMetadata(packageDocument)
        val manifest = readManifest(packageDocument)
        val spine = readSpine(packageDocument)

        val chapters = spine.mapNotNull { id ->
            val href = manifest[id] ?: return@mapNotNull null
            val chapterPath = resolvePath(packagePath, href)
            val chapterBytes = files[chapterPath] ?: return@mapNotNull null

            val text = extractText(chapterBytes)

            if (text.isBlank()) {
                null
            } else {
                EpubChapter(
                    title = text.lineSequence().firstOrNull()
                        ?.take(80)
                        ?.ifBlank { "Chapitre" } ?: "Chapitre",
                    content = text,
                    filePath = chapterPath
                )
            }
        }

        return EpubContent(
            title = metadata.first.ifBlank { "Livre sans titre" },
            author = metadata.second.ifBlank { "Auteur inconnu" },
            chapters = chapters
        )
    }

    private fun findPackagePath(xml: ByteArray): String {
        val parser = parser(xml)

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG &&
                parser.name == "rootfile"
            ) {
                return parser.getAttributeValue(null, "full-path")
                    ?: throw IllegalArgumentException("Chemin OPF absent")
            }
            parser.next()
        }

        throw IllegalArgumentException("Fichier OPF non déclaré")
    }

    private fun readMetadata(xml: ByteArray): Pair<String, String> {
        val parser = parser(xml)
        var title = ""
        var author = ""

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name.substringAfter(':')) {
                    "title" -> if (title.isBlank()) {
                        title = parser.nextText().trim()
                    }
                    "creator" -> if (author.isBlank()) {
                        author = parser.nextText().trim()
                    }
                }
            }
            parser.next()
        }

        return title to author
    }

    private fun readManifest(xml: ByteArray): Map<String, String> {
        val parser = parser(xml)
        val manifest = mutableMapOf<String, String>()

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG &&
                parser.name == "item"
            ) {
                val id = parser.getAttributeValue(null, "id")
                val href = parser.getAttributeValue(null, "href")

                if (!id.isNullOrBlank() && !href.isNullOrBlank()) {
                    manifest[id] = href
                }
            }
            parser.next()
        }

        return manifest
    }

    private fun readSpine(xml: ByteArray): List<String> {
        val parser = parser(xml)
        val spine = mutableListOf<String>()
        var insideSpine = false

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "spine" -> insideSpine = true
                    "itemref" -> if (insideSpine) {
                        parser.getAttributeValue(null, "idref")
                            ?.let { spine.add(it) }
                    }
                }
            } else if (parser.eventType == XmlPullParser.END_TAG &&
                parser.name == "spine"
            ) {
                insideSpine = false
            }

            parser.next()
        }

        return spine
    }

    private fun extractText(xml: ByteArray): String {
        val parser = parser(xml)
        val result = StringBuilder()
        val excludedTags = setOf("script", "style", "head")
        var excludedDepth = 0

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.substringAfter(':').lowercase()

                    if (tag in excludedTags) excludedDepth++

                    if (excludedDepth == 0 &&
                        tag in setOf("p", "div", "h1", "h2", "h3", "br", "li")
                    ) {
                        result.append('\n')
                    }
                }

                XmlPullParser.TEXT -> {
                    if (excludedDepth == 0) {
                        result.append(parser.text)
                    }
                }

                XmlPullParser.END_TAG -> {
                    val tag = parser.name.substringAfter(':').lowercase()

                    if (tag in excludedTags && excludedDepth > 0) {
                        excludedDepth--
                    }

                    if (excludedDepth == 0 &&
                        tag in setOf("p", "div", "h1", "h2", "h3", "li")
                    ) {
                        result.append('\n')
                    }
                }
            }

            parser.next()
        }

        return result.toString()
            .replace(Regex("[\\t ]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun resolvePath(packagePath: String, href: String): String {
        val base = URI(packagePath)
        val resolved = base.resolve(href.substringBefore('#').substringBefore('?'))
        return resolved.normalize().path.removePrefix("/")
    }

    private fun parser(xml: ByteArray): XmlPullParser {
        return Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
            setInput(xml.inputStream(), "UTF-8")
        }
    }
}
