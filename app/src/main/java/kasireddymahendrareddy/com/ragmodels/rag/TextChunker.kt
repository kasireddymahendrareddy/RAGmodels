package kasireddymahendrareddy.com.ragmodels.rag

import kasireddymahendrareddy.com.ragmodels.data.AppDocument
import kasireddymahendrareddy.com.ragmodels.data.TextChunk

object TextChunker {

    fun chunkDocument(doc: AppDocument): List<TextChunk> {
        val chunks = mutableListOf<TextChunk>()
        val rawParagraphs = doc.content.split("\n\n")

        var currentSection = doc.title
        var chunkIndex = 1

        for (paragraph in rawParagraphs) {
            val trimmed = paragraph.trim()
            if (trimmed.isEmpty()) continue

            // Check if section header present like [Privacy Policy §2.3 ...]
            if (trimmed.startsWith("[")) {
                val endIdx = trimmed.indexOf("]")
                if (endIdx > 1) {
                    currentSection = trimmed.substring(1, endIdx).trim()
                }
            }

            val words = trimmed.split(Regex("\\s+"))
            val wordCount = words.size

            val chunkId = "${doc.id}_chunk_${chunkIndex++}"
            val chunk = TextChunk(
                id = chunkId,
                docId = doc.id,
                docTitle = doc.title,
                category = doc.category,
                section = currentSection,
                text = trimmed,
                wordCount = wordCount
            )
            chunks.add(chunk)
        }

        return chunks
    }
}
