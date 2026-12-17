package com.um.swapsiswa.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.um.swapsiswa.R
import com.um.swapsiswa.databinding.FragmentDiscoveryBinding
import com.um.swapsiswa.model.ExchangeMode
import com.um.swapsiswa.model.ListingCategory
import com.um.swapsiswa.ui.activities.ItemDetailActivity
import com.um.swapsiswa.ui.adapters.ListingAdapter
import com.um.swapsiswa.viewmodel.MainViewModel

class DiscoveryFragment : Fragment() {

    private var _binding: FragmentDiscoveryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var listingAdapter: ListingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiscoveryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupCategories()
        setupModeFilter()
        setupCampusZoneSpinner()
        observeViewModel()

        binding.tvResetFilters.setOnClickListener {
            resetFilters()
        }

        binding.btnResetEmptyState.setOnClickListener {
            resetFilters()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadInitialData()
    }

    private fun setupRecyclerView() {
        listingAdapter = ListingAdapter(
            listings = emptyList(),
            onItemClick = { listing ->
                val intent = Intent(requireContext(), ItemDetailActivity::class.java).apply {
                    putExtra("EXTRA_LISTING", listing)
                }
                startActivity(intent)
            },
            onSaveClick = { listing ->
                viewModel.toggleSaveListing(listing.id)
            }
        )

        binding.rvListings.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = listingAdapter
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                viewModel.setSearchQuery(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
        }
    }

    private fun setupCategories() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val category = when (checkedIds.first()) {
                R.id.chipCatTextbooks -> ListingCategory.TEXTBOOKS
                R.id.chipCatDorm -> ListingCategory.DORM_ESSENTIALS
                R.id.chipCatElectronics -> ListingCategory.ELECTRONICS
                R.id.chipCatLab -> ListingCategory.STUDY_GEAR
                R.id.chipCatAttire -> ListingCategory.CLOTHING
                else -> ListingCategory.ALL
            }
            viewModel.setSelectedCategory(category)
        }
    }

    private fun setupModeFilter() {
        binding.chipGroupMode.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val mode = when (checkedIds.first()) {
                R.id.chipModeFree -> ExchangeMode.FREE
                R.id.chipModeSwap -> ExchangeMode.SWAP
                R.id.chipModeLowCost -> ExchangeMode.LOW_COST
                else -> null
            }
            viewModel.setSelectedExchangeMode(mode)
        }
    }

    private fun setupCampusZoneSpinner() {
        val zones = listOf("All Zones", "FSKTM / Tech Zone", "KK7-KK12 Zone", "Central Library / Perdanasiswa", "KK1-KK6 Zone")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, zones)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCampusZone.adapter = spinnerAdapter

        binding.spinnerCampusZone.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedZone = zones[position]
                viewModel.setSelectedZone(selectedZone)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun resetFilters() {
        binding.etSearch.setText("")
        binding.chipCatAll.isChecked = true
        binding.chipModeAll.isChecked = true
        binding.spinnerCampusZone.setSelection(0)
        viewModel.setSearchQuery("")
        viewModel.setSelectedCategory(ListingCategory.ALL)
        viewModel.setSelectedExchangeMode(null)
        viewModel.setSelectedZone("All Zones")
    }

    private fun observeViewModel() {
        viewModel.filteredListings.observe(viewLifecycleOwner) { list ->
            listingAdapter.updateData(list)
            binding.tvResultsHeader.text = "Showing ${list.size} UM Listings"
            if (list.isEmpty()) {
                binding.layoutEmptyState.visibility = View.VISIBLE
                binding.rvListings.visibility = View.GONE
            } else {
                binding.layoutEmptyState.visibility = View.GONE
                binding.rvListings.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}