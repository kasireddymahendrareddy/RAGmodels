package kasireddymahendrareddy.com.ragmodels.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kasireddymahendrareddy.com.ragmodels.benchmark.EvaluationSuite
import kasireddymahendrareddy.com.ragmodels.data.BenchmarkSummary
import kasireddymahendrareddy.com.ragmodels.data.EvaluationResult
import kasireddymahendrareddy.com.ragmodels.databinding.FragmentBenchmarkBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class BenchmarkFragment : Fragment() {

    private var _binding: FragmentBenchmarkBinding? = null
    private val binding get() = _binding!!

    private val benchmarkAdapter = BenchmarkAdapter()
    private var allResults: List<EvaluationResult> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBenchmarkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvBenchmarkResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = benchmarkAdapter
        }

        binding.btnRunBenchmark.setOnClickListener {
            runEvaluation()
        }

        // Setup Filter Chips
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val selectedId = checkedIds.first()
            filterResults(selectedId)
        }

        // Auto-run benchmark on first view load
        runEvaluation()
    }

    private fun runEvaluation() {
        binding.btnRunBenchmark.isEnabled = false
        binding.layoutProgress.visibility = View.VISIBLE
        binding.progressBar.progress = 0

        lifecycleScope.launch(Dispatchers.Default) {
            val (results, summary) = EvaluationSuite.runBenchmark { current, total ->
                val pct = ((current.toFloat() / total) * 100).toInt()
                lifecycleScope.launch(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.progressBar.progress = pct
                        binding.tvProgressStatus.text = "Evaluating Question $current of $total ($pct%)..."
                    }
                }
            }

            allResults = results

            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.layoutProgress.visibility = View.GONE
                    binding.btnRunBenchmark.isEnabled = true
                    updateDashboard(summary)
                    filterResults(binding.chipGroupFilter.checkedChipId)
                }
            }
        }
    }

    private fun updateDashboard(summary: BenchmarkSummary) {
        val ragAccStr = String.format(Locale.US, "%.1f", summary.ragAvgAccuracy)
        val plainAccStr = String.format(Locale.US, "%.1f", summary.plainAvgAccuracy)
        binding.tvAccuracyVal.text = "RAG: $ragAccStr% | Plain: $plainAccStr%"

        val accImpStr = String.format(Locale.US, "+%.0f", summary.accuracyImprovementPercent)
        binding.tvAccuracyImp.text = "$accImpStr% Accuracy Boost"

        val ragHalStr = String.format(Locale.US, "%.1f", summary.ragHallucinationRate)
        val plainHalStr = String.format(Locale.US, "%.1f", summary.plainHallucinationRate)
        binding.tvHallucinationVal.text = "RAG: $ragHalStr% | Plain: $plainHalStr%"

        val halRedStr = String.format(Locale.US, "-%.0f", summary.hallucinationReductionPercent)
        binding.tvHallucinationRed.text = "$halRedStr% Hallucination Drop"

        val hitStr = String.format(Locale.US, "%.1f", summary.topKHitRate)
        binding.tvHitRateVal.text = "$hitStr% Hit Rate"

        val simStr = String.format(Locale.US, "%.1f", summary.avgSimilarityScore)
        binding.tvSimilarityVal.text = "$simStr% Cosine Match"
    }

    private fun filterResults(chipId: Int) {
        val filtered = when (chipId) {
            binding.filterPrivacy.id -> allResults.filter { it.question.category == "Privacy Policy" }
            binding.filterManual.id -> allResults.filter { it.question.category == "User Manual" }
            binding.filterBilling.id -> allResults.filter { it.question.category == "Billing & FAQs" }
            else -> allResults
        }
        benchmarkAdapter.submitList(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
