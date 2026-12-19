package kasireddymahendrareddy.com.ragmodels.rag

import kotlin.math.ln
import kotlin.math.sqrt

object EmbeddingEngine {

    const val VECTOR_DIM = 32

    private val STOP_WORDS = setOf(
        "a", "an", "the", "and", "or", "but", "if", "because", "as", "what", "which",
        "this", "that", "these", "those", "then", "just", "so", "than", "such", "both",
        "through", "about", "against", "between", "into", "throughout", "during", "before",
        "after", "above", "below", "to", "from", "up", "down", "in", "out", "on", "off",
        "over", "under", "again", "further", "then", "once", "here", "there", "when",
        "where", "why", "how", "all", "any", "both", "each", "few", "more", "most",
        "other", "some", "such", "no", "nor", "not", "only", "own", "same", "so",
        "than", "too", "very", "s", "t", "can", "will", "just", "don", "should", "now",
        "is", "are", "was", "were", "be", "been", "being", "have", "has", "had", "do",
        "does", "did", "doing", "for", "with", "by", "at", "of", "it", "its"
    )

    // Semantic feature topic buckets for dense embedding projection (32 dims)
    private val TOPIC_KEYWORD_MAP = mapOf(
        0 to listOf("encryption", "aes", "aes-256", "tls", "tls 1.3", "pin", "lockout", "security"),
        1 to listOf("biometric", "fingerprint", "faceid", "touch id", "keystore", "enclave"),
        2 to listOf("location", "gps", "coarse", "city", "coordinates", "tracking"),
        3 to listOf("deletion", "delete", "soft-delete", "grace", "30-day", "purge", "14 business"),
        4 to listOf("opt-out", "analytics", "telemetry", "mixpanel", "cloudwatch", "pii", "sub-processor"),
        5 to listOf("gdpr", "ccpa", "export", "14 calendar", "rights", "request"),
        6 to listOf("offline", "72 hours", "re-sync", "cache", "offline mode"),
        7 to listOf("2fa", "two-factor", "totp", "authenticator", "qr", "sms"),
        8 to listOf("devices", "5 active", "6th", "logout", "sessions", "limit"),
        9 to listOf("pin", "5 consecutive", "15-minute", "lockout", "incorrect pin"),
        10 to listOf("json", "csv", "export format", "workspace history", "notes"),
        11 to listOf("notifications", "settings", "system alerts", "feature updates", "billing reminders"),
        12 to listOf("wi-fi", "sync over wi-fi", "cellular", "data & storage", "unmetered"),
        13 to listOf("refund", "annual", "14-day", "money-back", "14 days", "guarantee"),
        14 to listOf("monthly", "cancellation", "no partial", "prorated", "billing cycle"),
        15 to listOf("payment", "credit", "debit", "visa", "mastercard", "google pay", "paypal", "crypto"),
        16 to listOf("vat", "invoice", "tax", "billing history", "billing@apphelp.com"),
        17 to listOf("storage", "1 gb", "50 gb", "free tier", "pro tier", "quota"),
        18 to listOf("educational", "non-profit", "30%", "discount", "verified", "501c3", ".edu"),
        19 to listOf("retain", "retained", "keep", "kept", "purged", "permanent"),
        20 to listOf("share", "privacy controls", "app settings", "usage data"),
        21 to listOf("mixpanel", "cloudwatch", "telemetry", "logs", "dpa"),
        22 to listOf("device", "active", "session", "concurrent", "oldest"),
        23 to listOf(" lock", " locked", " lockout", " alert email"),
        24 to listOf(" channel", " channels", " push", " preferences"),
        25 to listOf(" storage limit", " free tier", " pro tier", " cloud storage"),
        26 to listOf(" non-profit", " student", " institution", " discount"),
        27 to listOf(" money-back", " purchase date", " timestamp"),
        28 to listOf(" credit card", " debit card", " bank transfer"),
        29 to listOf(" totp", " google authenticator", " authy"),
        30 to listOf(" city-level", " location data", " local storage"),
        31 to listOf(" privacy policy", " user manual", " billing faq")
    )

    fun tokenize(text: String): List<String> {
        return text.lowercase()
            .replace(Regex("[^a-z0-9\\s\\-]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 1 && !STOP_WORDS.contains(it) }
    }

    fun computeTermFrequencies(tokens: List<String>): Map<String, Float> {
        if (tokens.isEmpty()) return emptyMap()
        val counts = mutableMapOf<String, Int>()
        for (token in tokens) {
            counts[token] = (counts[token] ?: 0) + 1
        }
        val total = tokens.size.toFloat()
        return counts.mapValues { it.value / total }
    }

    fun generateEmbedding(text: String, docFreqs: Map<String, Int> = emptyMap(), totalDocs: Int = 1): FloatArray {
        val tokens = tokenize(text)
        val lowerText = text.lowercase()
        val vector = FloatArray(VECTOR_DIM)

        // Populate semantic dimensions
        for ((dim, keywords) in TOPIC_KEYWORD_MAP) {
            var score = 0.0f
            for (keyword in keywords) {
                if (lowerText.contains(keyword)) {
                    score += 1.5f
                }
                for (token in tokens) {
                    if (keyword.contains(token) || token.contains(keyword)) {
                        score += 0.8f
                    }
                }
            }
            // Add TF-IDF weight if docFreqs available
            if (tokens.isNotEmpty()) {
                var tfIdfSum = 0.0f
                for (token in tokens) {
                    val df = docFreqs[token] ?: 1
                    val idf = ln((totalDocs.toFloat() + 1.0f) / (df.toFloat() + 1.0f)) + 1.0f
                    tfIdfSum += idf.toFloat()
                }
                score += (tfIdfSum / tokens.size) * 0.2f
            }
            vector[dim] = score
        }

        // L2 Normalize
        var normSq = 0.0f
        for (v in vector) {
            normSq += v * v
        }
        val norm = sqrt(normSq.toDouble()).toFloat()
        if (norm > 0.0001f) {
            for (i in vector.indices) {
                vector[i] = vector[i] / norm
            }
        }
        return vector
    }

    fun cosineSimilarity(v1: FloatArray, v2: FloatArray): Float {
        if (v1.isEmpty() || v2.isEmpty() || v1.size != v2.size) return 0.0f
        var dot = 0.0f
        var n1 = 0.0f
        var n2 = 0.0f
        for (i in v1.indices) {
            dot += v1[i] * v2[i]
            n1 += v1[i] * v1[i]
            n2 += v2[i] * v2[i]
        }
        val denom = sqrt(n1.toDouble()) * sqrt(n2.toDouble())
        return if (denom > 0.00001) (dot / denom).toFloat() else 0.0f
    }
}
