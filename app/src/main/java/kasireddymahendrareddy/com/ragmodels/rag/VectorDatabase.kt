package kasireddymahendrareddy.com.ragmodels.rag

import kasireddymahendrareddy.com.ragmodels.data.AppDocument
import kasireddymahendrareddy.com.ragmodels.data.RetrievalResult
import kasireddymahendrareddy.com.ragmodels.data.TextChunk
import kotlin.math.max

object VectorDatabase {

    private val indexedChunks = mutableListOf<TextChunk>()
    private val docFreqs = mutableMapOf<String, Int>()
    private var isInitialized = false

    fun initialize(documents: List<AppDocument>) {
        if (isInitialized) return

        indexedChunks.clear()
        docFreqs.clear()

        // 1. Chunk documents
        val rawChunks = mutableListOf<TextChunk>()
        for (doc in documents) {
            val chunks = TextChunker.chunkDocument(doc)
            rawChunks.addAll(chunks)
        }

        // 2. Compute Document Frequencies for TF-IDF
        for (chunk in rawChunks) {
            val tokens = EmbeddingEngine.tokenize(chunk.text)
            chunk.termFrequencies = EmbeddingEngine.computeTermFrequencies(tokens)
            val uniqueTokens = tokens.toSet()
            for (t in uniqueTokens) {
                docFreqs[t] = (docFreqs[t] ?: 0) + 1
            }
        }

        // 3. Compute dense vector embeddings
        val totalDocs = max(1, rawChunks.size)
        for (chunk in rawChunks) {
            chunk.embedding = EmbeddingEngine.generateEmbedding(
                text = "${chunk.section} ${chunk.text}",
                docFreqs = docFreqs,
                totalDocs = totalDocs
            )
            indexedChunks.add(chunk)
        }

        isInitialized = true
    }

    fun search(query: String, topK: Int = 3): List<RetrievalResult> {
        if (!isInitialized || indexedChunks.isEmpty()) return emptyList()

        val queryTokens = EmbeddingEngine.tokenize(query)
        val queryVector = EmbeddingEngine.generateEmbedding(
            text = query,
            docFreqs = docFreqs,
            totalDocs = max(1, indexedChunks.size)
        )

        val scoredResults = mutableListOf<Pair<TextChunk, Float>>()

        for (chunk in indexedChunks) {
            // Dense vector cosine similarity
            val cosineSim = EmbeddingEngine.cosineSimilarity(queryVector, chunk.embedding)

            // Keyword BM25/TF-IDF match score
            var bm25Score = 0.0f
            val chunkLower = chunk.text.lowercase() + " " + chunk.section.lowercase()
            for (qt in queryTokens) {
                if (chunkLower.contains(qt)) {
                    bm25Score += 0.25f
                }
            }

            // Combined Hybrid Rank Score
            val combinedScore = (cosineSim * 0.70f) + (bm25Score * 0.30f)
            scoredResults.add(Pair(chunk, combinedScore.coerceIn(0.0f, 1.0f)))
        }

        // Sort descending by similarity score
        scoredResults.sortByDescending { it.second }

        val topKResults = scoredResults.take(topK)
        return topKResults.mapIndexed { index, (chunk, score) ->
            RetrievalResult(
                chunk = chunk,
                similarityScore = score,
                rank = index + 1
            )
        }
    }

    fun getAllChunks(): List<TextChunk> = indexedChunks.toList()

    fun getIndexSize(): Int = indexedChunks.size
}
