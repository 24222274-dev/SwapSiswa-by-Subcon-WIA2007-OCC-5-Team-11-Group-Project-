package com.um.swapsiswa.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.um.swapsiswa.databinding.FragmentAiAssistantBinding
import com.um.swapsiswa.ui.activities.ItemDetailActivity
import com.um.swapsiswa.ui.adapters.AiMatchAdapter
import com.um.swapsiswa.viewmodel.MainViewModel

class AiAssistantFragment : Fragment() {

    private var _binding: FragmentAiAssistantBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var aiMatchAdapter: AiMatchAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupWishlistMatcher()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        aiMatchAdapter = AiMatchAdapter(
            matches = emptyList(),
            onItemClick = { match ->
                val intent = Intent(requireContext(), ItemDetailActivity::class.java).apply {
                    putExtra("EXTRA_LISTING", match.listing)
                }
                startActivity(intent)
            }
        )

        binding.rvAiMatches.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = aiMatchAdapter
        }
    }

    private fun setupWishlistMatcher() {
        binding.btnRunAiMatcher.setOnClickListener {
            val query = binding.etWishlistQuery.text.toString().trim()
            viewModel.runSmartSwapMatcher(query, "All")
            Toast.makeText(requireContext(), "AI Recommendation Refreshed!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.aiSwapMatches.observe(viewLifecycleOwner) { matches ->
            aiMatchAdapter.updateData(matches)
            binding.tvMatchCountHeader.text = "AI Recommendations (${matches.size} matches found)"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}