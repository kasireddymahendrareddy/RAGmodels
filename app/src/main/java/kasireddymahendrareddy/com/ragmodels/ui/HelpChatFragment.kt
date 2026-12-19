package kasireddymahendrareddy.com.ragmodels.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kasireddymahendrareddy.com.ragmodels.data.ChatMessage
import kasireddymahendrareddy.com.ragmodels.data.SenderType
import kasireddymahendrareddy.com.ragmodels.databinding.FragmentHelpChatBinding
import kasireddymahendrareddy.com.ragmodels.llm.LlmEngine
import kasireddymahendrareddy.com.ragmodels.rag.VectorDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.system.measureTimeMillis

class HelpChatFragment : Fragment() {

    private var _binding: FragmentHelpChatBinding? = null
    private val binding get() = _binding!!

    private val chatAdapter = ChatAdapter()
    private val messageList = mutableListOf<ChatMessage>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHelpChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvChatMessages.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }

        // Welcome Assistant Message
        if (messageList.isEmpty()) {
            messageList.add(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = SenderType.ASSISTANT,
                    text = "Hello! I am your In-App Mobile Help Assistant powered by Retrieval-Augmented Generation (RAG). Ask me anything about our Privacy Policy, User Manual, or Billing & FAQs!",
                    isRagMode = true
                )
            )
            chatAdapter.submitList(messageList.toList())
        }

        binding.switchRagMode.setOnCheckedChangeListener { _, isChecked ->
            binding.tvModeSubtitle.text = if (isChecked) {
                "🟢 RAG Active: Grounded on app Privacy Policy, User Manual & FAQs with citations."
            } else {
                "🟠 Plain LLM Active: Parametric knowledge baseline (prone to hallucinations)."
            }
        }

        // Setup Suggestion Chips
        binding.chip1.setOnClickListener { sendQuery("How long is user data retained after account deletion?") }
        binding.chip2.setOnClickListener { sendQuery("What is the refund policy duration for annual plans?") }
        binding.chip3.setOnClickListener { sendQuery("Where are biometric authentication credentials stored?") }
        binding.chip4.setOnClickListener { sendQuery("How long can the app operate in offline mode?") }
        binding.chip5.setOnClickListener { sendQuery("What payment methods are supported for billing?") }

        binding.btnSend.setOnClickListener {
            val text = binding.etQuery.text?.toString()?.trim() ?: ""
            if (text.isNotEmpty()) {
                sendQuery(text)
                binding.etQuery.setText("")
            }
        }

        binding.etQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                val text = binding.etQuery.text?.toString()?.trim() ?: ""
                if (text.isNotEmpty()) {
                    sendQuery(text)
                    binding.etQuery.setText("")
                }
                true
            } else false
        }
    }

    private fun sendQuery(query: String) {
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = SenderType.USER,
            text = query
        )
        messageList.add(userMsg)
        chatAdapter.submitList(messageList.toList())
        binding.rvChatMessages.smoothScrollToPosition(messageList.size - 1)

        val isRag = binding.switchRagMode.isChecked

        lifecycleScope.launch(Dispatchers.Default) {
            var answer = ""
            var retrievedChunks = emptyList<kasireddymahendrareddy.com.ragmodels.data.RetrievalResult>()

            val timeMs = measureTimeMillis {
                if (isRag) {
                    retrievedChunks = VectorDatabase.search(query, topK = 3)
                    answer = LlmEngine.generateRagLlmResponse(query, retrievedChunks)
                } else {
                    answer = LlmEngine.generatePlainLlmResponse(query)
                }
            }

            val assistantMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = SenderType.ASSISTANT,
                text = answer,
                isRagMode = isRag,
                retrievedChunks = retrievedChunks,
                latencyMs = timeMs,
                groundedStatus = if (isRag) "Grounded on Vector Store Context" else "Parametric Baseline"
            )

            withContext(Dispatchers.Main) {
                messageList.add(assistantMsg)
                chatAdapter.submitList(messageList.toList()) {
                    binding.rvChatMessages.smoothScrollToPosition(messageList.size - 1)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
