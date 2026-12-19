package kasireddymahendrareddy.com.ragmodels.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import kasireddymahendrareddy.com.ragmodels.R
import kasireddymahendrareddy.com.ragmodels.data.ChatMessage
import kasireddymahendrareddy.com.ragmodels.data.EvaluationResult
import kasireddymahendrareddy.com.ragmodels.data.SenderType
import kasireddymahendrareddy.com.ragmodels.data.TextChunk
import java.util.Locale

class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder>(ChatDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val layoutUser: LinearLayout = itemView.findViewById(R.id.layoutUserMessage)
        private val layoutAssistant: LinearLayout = itemView.findViewById(R.id.layoutAssistantMessage)
        private val tvUserText: TextView = itemView.findViewById(R.id.tvUserText)
        private val tvAssistantText: TextView = itemView.findViewById(R.id.tvAssistantText)
        private val tvModeBadge: TextView = itemView.findViewById(R.id.tvModeBadge)
        private val tvLatencyBadge: TextView = itemView.findViewById(R.id.tvLatencyBadge)
        private val layoutContext: LinearLayout = itemView.findViewById(R.id.layoutContextContainer)
        private val tvContextSnippet: TextView = itemView.findViewById(R.id.tvContextSnippet)
        private val tvSimilarityScore: TextView = itemView.findViewById(R.id.tvSimilarityScore)

        fun bind(msg: ChatMessage) {
            if (msg.sender == SenderType.USER) {
                layoutUser.visibility = View.VISIBLE
                layoutAssistant.visibility = View.GONE
                tvUserText.text = msg.text
            } else {
                layoutUser.visibility = View.GONE
                layoutAssistant.visibility = View.VISIBLE
                tvAssistantText.text = msg.text

                if (msg.isRagMode) {
                    tvModeBadge.text = "🟢 RAG Grounded"
                    tvModeBadge.setBackgroundColor(Color.parseColor("#D1FAE5"))
                    tvModeBadge.setTextColor(Color.parseColor("#065F46"))
                } else {
                    tvModeBadge.text = "🟠 Plain LLM Baseline"
                    tvModeBadge.setBackgroundColor(Color.parseColor("#FFEDD5"))
                    tvModeBadge.setTextColor(Color.parseColor("#9A3412"))
                }

                tvLatencyBadge.text = "⚡ ${msg.latencyMs} ms"

                if (msg.retrievedChunks.isNotEmpty()) {
                    layoutContext.visibility = View.VISIBLE
                    val topResult = msg.retrievedChunks.first()
                    tvContextSnippet.text = "[${topResult.chunk.section}] ${topResult.chunk.text}"
                    val matchPct = String.format(Locale.US, "%.1f", topResult.similarityScore * 100f)
                    tvSimilarityScore.text = "Top Similarity Match: $matchPct% (${topResult.chunk.category})"
                } else {
                    layoutContext.visibility = View.GONE
                }
            }
        }
    }

    class ChatDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean = oldItem == newItem
    }
}

class BenchmarkAdapter : ListAdapter<EvaluationResult, BenchmarkAdapter.BenchmarkViewHolder>(BenchmarkDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BenchmarkViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_benchmark_card, parent, false)
        return BenchmarkViewHolder(view)
    }

    override fun onBindViewHolder(holder: BenchmarkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class BenchmarkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvQuestionId: TextView = itemView.findViewById(R.id.tvQuestionId)
        private val tvCategoryTag: TextView = itemView.findViewById(R.id.tvCategoryTag)
        private val tvHitBadge: TextView = itemView.findViewById(R.id.tvHitBadge)
        private val tvQuestionText: TextView = itemView.findViewById(R.id.tvQuestionText)
        private val tvGroundTruth: TextView = itemView.findViewById(R.id.tvGroundTruth)
        private val tvPlainBadge: TextView = itemView.findViewById(R.id.tvPlainBadge)
        private val tvPlainResponse: TextView = itemView.findViewById(R.id.tvPlainResponse)
        private val tvRagBadge: TextView = itemView.findViewById(R.id.tvRagBadge)
        private val tvRagResponse: TextView = itemView.findViewById(R.id.tvRagResponse)
        private val tvRetrievedSection: TextView = itemView.findViewById(R.id.tvRetrievedSection)

        fun bind(res: EvaluationResult) {
            tvQuestionId.text = "Q${res.question.id}"
            tvCategoryTag.text = res.question.category
            tvQuestionText.text = res.question.question
            tvGroundTruth.text = res.question.groundTruth

            val simPct = String.format(Locale.US, "%.1f", res.topSimilarityScore * 100f)
            tvHitBadge.text = if (res.topKHit) "🎯 Top-1 Hit ($simPct%)" else "⚠️ Low Match ($simPct%)"

            // Plain LLM Output
            tvPlainResponse.text = res.plainResponse
            val plainAccPct = (res.plainFactualAccuracy * 100).toInt()
            if (res.plainHallucinated) {
                tvPlainBadge.text = "🚨 Hallucinated ($plainAccPct% Acc)"
                tvPlainBadge.setBackgroundColor(Color.parseColor("#FEE2E2"))
                tvPlainBadge.setTextColor(Color.parseColor("#991B1B"))
            } else {
                tvPlainBadge.text = "⚠️ Parametric ($plainAccPct% Acc)"
                tvPlainBadge.setBackgroundColor(Color.parseColor("#FEF3C7"))
                tvPlainBadge.setTextColor(Color.parseColor("#92400E"))
            }

            // RAG Grounded Output
            tvRagResponse.text = res.ragResponse
            val ragAccPct = (res.ragFactualAccuracy * 100).toInt()
            tvRagBadge.text = "✅ Grounded & Cited ($ragAccPct% Acc)"

            if (res.retrievedChunks.isNotEmpty()) {
                val topChunk = res.retrievedChunks.first().chunk
                tvRetrievedSection.text = "📌 Source Citation: [${topChunk.section}]"
            } else {
                tvRetrievedSection.text = "📌 Source Citation: [App Documentation]"
            }
        }
    }

    class BenchmarkDiffCallback : DiffUtil.ItemCallback<EvaluationResult>() {
        override fun areItemsTheSame(oldItem: EvaluationResult, newItem: EvaluationResult): Boolean = oldItem.question.id == newItem.question.id
        override fun areContentsTheSame(oldItem: EvaluationResult, newItem: EvaluationResult): Boolean = oldItem == newItem
    }
}

class ChunkAdapter : ListAdapter<TextChunk, ChunkAdapter.ChunkViewHolder>(ChunkDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChunkViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chunk, parent, false)
        return ChunkViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChunkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ChunkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCategory: TextView = itemView.findViewById(R.id.tvChunkCategory)
        private val tvChunkId: TextView = itemView.findViewById(R.id.tvChunkId)
        private val tvSection: TextView = itemView.findViewById(R.id.tvChunkSection)
        private val tvText: TextView = itemView.findViewById(R.id.tvChunkText)
        private val tvVectorPreview: TextView = itemView.findViewById(R.id.tvVectorPreview)

        fun bind(chunk: TextChunk) {
            tvCategory.text = chunk.category
            tvChunkId.text = chunk.id
            tvSection.text = chunk.section
            tvText.text = chunk.text

            val vectorStr = if (chunk.embedding.isNotEmpty()) {
                val preview = chunk.embedding.take(6).joinToString(", ") { String.format(Locale.US, "%.2f", it) }
                "Vector Embedding (${chunk.embedding.size}-D): [$preview, ...]"
            } else {
                "Vector Embedding: Unindexed"
            }
            tvVectorPreview.text = vectorStr
        }
    }

    class ChunkDiffCallback : DiffUtil.ItemCallback<TextChunk>() {
        override fun areItemsTheSame(oldItem: TextChunk, newItem: TextChunk): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: TextChunk, newItem: TextChunk): Boolean = oldItem == newItem
    }
}
