package kasireddymahendrareddy.com.ragmodels.data

enum class SenderType { USER, ASSISTANT }

data class AppDocument(
    val id: String,
    val title: String,
    val category: String,
    val content: String
)

data class TextChunk(
    val id: String,
    val docId: String,
    val docTitle: String,
    val category: String,
    val section: String,
    val text: String,
    val wordCount: Int,
    var embedding: FloatArray = floatArrayOf(),
    var termFrequencies: Map<String, Float> = emptyMap()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as TextChunk
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}

data class RetrievalResult(
    val chunk: TextChunk,
    val similarityScore: Float,
    val rank: Int
)

data class ChatMessage(
    val id: String,
    val sender: SenderType,
    val text: String,
    val isRagMode: Boolean = true,
    val retrievedChunks: List<RetrievalResult> = emptyList(),
    val latencyMs: Long = 0L,
    val groundedStatus: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class EvaluationQuestion(
    val id: Int,
    val category: String,
    val question: String,
    val groundTruth: String,
    val relevantSection: String,
    val targetKeywords: List<String>
)

data class EvaluationResult(
    val question: EvaluationQuestion,
    val plainResponse: String,
    val plainFactualAccuracy: Float,
    val plainHallucinated: Boolean,
    val ragResponse: String,
    val ragFactualAccuracy: Float,
    val ragHallucinated: Boolean,
    val retrievedChunks: List<RetrievalResult>,
    val topKHit: Boolean,
    val topSimilarityScore: Float,
    val ragLatencyMs: Long,
    val plainLatencyMs: Long
)

data class BenchmarkSummary(
    val totalQuestions: Int,
    val plainAvgAccuracy: Float,
    val plainHallucinationRate: Float,
    val ragAvgAccuracy: Float,
    val ragHallucinationRate: Float,
    val topKHitRate: Float,
    val avgSimilarityScore: Float,
    val accuracyImprovementPercent: Float,
    val hallucinationReductionPercent: Float
)
