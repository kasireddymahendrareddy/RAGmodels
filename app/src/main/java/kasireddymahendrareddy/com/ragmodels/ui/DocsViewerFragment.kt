package kasireddymahendrareddy.com.ragmodels.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import kasireddymahendrareddy.com.ragmodels.data.TextChunk
import kasireddymahendrareddy.com.ragmodels.databinding.FragmentDocsViewerBinding
import kasireddymahendrareddy.com.ragmodels.rag.VectorDatabase

class DocsViewerFragment : Fragment() {

    private var _binding: FragmentDocsViewerBinding? = null
    private val binding get() = _binding!!

    private val chunkAdapter = ChunkAdapter()
    private var allChunks: List<TextChunk> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDocsViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvChunks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = chunkAdapter
        }

        allChunks = VectorDatabase.getAllChunks()
        val indexSize = VectorDatabase.getIndexSize()

        binding.tvVectorDbStats.text = "Total Indexed Chunks: $indexSize | Vector Dim: 32-D | Model: Cosine + BM25 Hybrid"
        chunkAdapter.submitList(allChunks)

        binding.chipGroupDocs.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val selectedId = checkedIds.first()
            filterChunks(selectedId)
        }
    }

    private fun filterChunks(chipId: Int) {
        val filtered = when (chipId) {
            binding.chipDocPrivacy.id -> allChunks.filter { it.category == "Privacy Policy" }
            binding.chipDocManual.id -> allChunks.filter { it.category == "User Manual" }
            binding.chipDocBilling.id -> allChunks.filter { it.category == "Billing & FAQs" }
            else -> allChunks
        }
        chunkAdapter.submitList(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
