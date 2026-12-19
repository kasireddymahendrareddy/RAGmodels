package kasireddymahendrareddy.com.ragmodels

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import kasireddymahendrareddy.com.ragmodels.data.DocumentRepository
import kasireddymahendrareddy.com.ragmodels.databinding.ActivityMainBinding
import kasireddymahendrareddy.com.ragmodels.rag.VectorDatabase
import kasireddymahendrareddy.com.ragmodels.ui.BenchmarkFragment
import kasireddymahendrareddy.com.ragmodels.ui.DocsViewerFragment
import kasireddymahendrareddy.com.ragmodels.ui.HelpChatFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setSupportActionBar(binding.toolbar)

        // Initialize Vector Database & Index Document Chunks
        val docs = DocumentRepository.getDocuments()
        VectorDatabase.initialize(docs)

        // ViewPager Adapter Setup
        binding.viewPager.adapter = MainPagerAdapter(this)
        binding.viewPager.offscreenPageLimit = 2

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val itemId = when (position) {
                    0 -> R.id.nav_chat
                    1 -> R.id.nav_benchmark
                    2 -> R.id.nav_docs
                    else -> R.id.nav_chat
                }
                if (binding.bottomNavigation.selectedItemId != itemId) {
                    binding.bottomNavigation.selectedItemId = itemId
                }
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_chat -> {
                    binding.viewPager.currentItem = 0
                    true
                }
                R.id.nav_benchmark -> {
                    binding.viewPager.currentItem = 1
                    true
                }
                R.id.nav_docs -> {
                    binding.viewPager.currentItem = 2
                    true
                }
                else -> false
            }
        }
    }

    private class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 3

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> HelpChatFragment()
                1 -> BenchmarkFragment()
                2 -> DocsViewerFragment()
                else -> HelpChatFragment()
            }
        }
    }
}
