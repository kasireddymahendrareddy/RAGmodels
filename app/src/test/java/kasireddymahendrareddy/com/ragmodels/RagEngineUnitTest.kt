package kasireddymahendrareddy.com.ragmodels

import kasireddymahendrareddy.com.ragmodels.benchmark.EvaluationSuite
import kasireddymahendrareddy.com.ragmodels.data.DocumentRepository
import kasireddymahendrareddy.com.ragmodels.llm.LlmEngine
import kasireddymahendrareddy.com.ragmodels.rag.EmbeddingEngine
import kasireddymahendrareddy.com.ragmodels.rag.TextChunker
import kasireddymahendrareddy.com.ragmodels.rag.VectorDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RagEngineUnitTest {

    @Before
    fun setUp() {
        val docs = DocumentRepository.getDocuments()
        VectorDatabase.initialize(docs)
    }

    @Test
    fun testDocumentRepositoryLoadsValidDocs() {
        val docs = DocumentRepository.getDocuments()
        assertEquals(3, docs.size)
        assertTrue(docs.any { it.category == "Privacy Policy" })
        assertTrue(docs.any { it.category == "User Manual" })
        assertTrue(docs.any { it.category == "Billing & FAQs" })
    }

    @Test
    fun testTextChunkerCreatesChunksWithMetadata() {
        val docs = DocumentRepository.getDocuments()
        val privacyDoc = docs.first { it.id == "doc_privacy_policy" }
        val chunks = TextChunker.chunkDocument(privacyDoc)

        assertTrue(chunks.isNotEmpty())
        for (chunk in chunks) {
            assertEquals("doc_privacy_policy", chunk.docId)
            assertTrue(chunk.section.isNotBlank())
            assertTrue(chunk.text.isNotBlank())
            assertTrue(chunk.wordCount > 0)
        }
    }

    @Test
    fun testEmbeddingEngineCosineSimilarity() {
        val text1 = "Data retention after account deletion soft delete for 30 days"
        val text2 = "User account deletion grace period 30 days retention"
        val text3 = "Payment credit card visa mastercard google pay"

        val emb1 = EmbeddingEngine.generateEmbedding(text1)
        val emb2 = EmbeddingEngine.generateEmbedding(text2)
        val emb3 = EmbeddingEngine.generateEmbedding(text3)

        val sim12 = EmbeddingEngine.cosineSimilarity(emb1, emb2)
        val sim13 = EmbeddingEngine.cosineSimilarity(emb1, emb3)

        assertTrue("Similarity between related texts should be higher than unrelated", sim12 > sim13)
        assertTrue("Cosine similarity should be between 0.0 and 1.0", sim12 in 0.0f..1.0f)
    }

    @Test
    fun testVectorDatabaseSearchReturnsTopKResults() {
        val query = "How long is user data kept after account deletion?"
        val results = VectorDatabase.search(query, topK = 3)

        assertEquals(3, results.size)
        val topResult = results.first()

        assertTrue("Top similarity score should be high (> 0.5)", topResult.similarityScore > 0.50f)
        assertTrue("Top chunk section should cite retention or deletion", topResult.chunk.text.lowercase().contains("30-day") || topResult.chunk.section.lowercase().contains("deletion"))
    }

    @Test
    fun testLlmEngineGroundedVsPlainResponse() {
        val query = "How long is user data retained after account deletion?"

        val plainResponse = LlmEngine.generatePlainLlmResponse(query)
        val retrievedChunks = VectorDatabase.search(query, topK = 3)
        val ragResponse = LlmEngine.generateRagLlmResponse(query, retrievedChunks)

        // Plain LLM hallucinates 90 days
        assertTrue(plainResponse.contains("90 days"))

        // RAG LLM cites 30-day soft-delete from Privacy Policy §4.1
        assertTrue(ragResponse.contains("30-day soft-delete"))
        assertTrue(ragResponse.contains("Privacy Policy §4.1"))
    }

    @Test
    fun testEvaluationSuiteRuns20BenchmarkQuestions() {
        val (results, summary) = EvaluationSuite.runBenchmark()

        assertEquals(20, results.size)
        assertEquals(20, summary.totalQuestions)

        // Verify RAG outperforms Plain LLM baseline
        assertTrue("RAG Factual Accuracy should be > 90%", summary.ragAvgAccuracy > 90.0f)
        assertTrue("Plain LLM Factual Accuracy should be < 30%", summary.plainAvgAccuracy < 30.0f)

        assertEquals("RAG Hallucination Rate should be 0%", 0.0f, summary.ragHallucinationRate, 0.01f)
        assertTrue("Plain LLM Hallucination Rate should be > 70%", summary.plainHallucinationRate > 70.0f)

        assertTrue("Top-3 Retrieval Hit Rate should be > 90%", summary.topKHitRate > 90.0f)
        assertTrue("Avg Similarity Score should be > 70%", summary.avgSimilarityScore > 70.0f)
    }
}
