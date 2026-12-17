package com.um.swapsiswa.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.um.swapsiswa.R
import com.um.swapsiswa.databinding.FragmentCreateListingBinding
import com.um.swapsiswa.model.ExchangeMode
import com.um.swapsiswa.model.ItemCondition
import com.um.swapsiswa.model.ListingCategory
import com.um.swapsiswa.ui.activities.MainActivity
import com.um.swapsiswa.viewmodel.MainViewModel

class CreateListingFragment : Fragment() {

    private var _binding: FragmentCreateListingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private var selectedImageUriStr: String = ""

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUriStr = uri.toString()
            binding.ivPhotoPreview.visibility = View.VISIBLE
            binding.ivPhotoPreview.setImageURI(uri)
        }
    }

    private val categories = listOf(
        ListingCategory.TEXTBOOKS,
        ListingCategory.DORM_ESSENTIALS,
        ListingCategory.ELECTRONICS,
        ListingCategory.STUDY_GEAR,
        ListingCategory.CLOTHING
    )

    private val zones = listOf(
        "FSKTM / Tech Zone",
        "KK7-KK12 Zone",
        "Central Library / Perdanasiswa",
        "KK1-KK6 Zone",
        "Faculty of Science & Engineering"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateListingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinners()
        setupPhotoPicker()
        setupAiAutoSuggest()
        setupSubmitButton()
        observeViewModel()
    }

    private fun setupSpinners() {
        // Category spinner
        val catNames = categories.map { it.displayName }
        val catAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, catNames)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter

        // Zone spinner
        val zoneAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, zones)
        zoneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerZone.adapter = zoneAdapter

        // Meetup spot spinner
        val spots = viewModel.getHandoverSpots().map { "${it.name} (${it.zone})" }
        val spotAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, spots)
        spotAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMeetupSpot.adapter = spotAdapter
    }

    private fun setupPhotoPicker() {
        binding.btnSelectPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    private fun setupAiAutoSuggest() {
        binding.btnAiAutoSuggest.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val desc = binding.etDescription.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter an item title first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.generateAiListingSuggestions(title, desc)
            Toast.makeText(requireContext(), "AI evaluated listing details & campus policy!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.aiListingSuggestion.observe(viewLifecycleOwner) { suggestion ->
            if (suggestion != null) {
                binding.cardAiSuggestionPreview.visibility = View.VISIBLE
                binding.tvAiSuggestedTags.text = "Category: ${suggestion.suggestedCategory.displayName} | Tags: ${suggestion.suggestedTags.joinToString(" ")}"
                binding.tvAiSafetyStatus.text = suggestion.safetyNote

                // Auto-select category spinner
                val catIndex = categories.indexOf(suggestion.suggestedCategory)
                if (catIndex != -1) {
                    binding.spinnerCategory.setSelection(catIndex)
                }

                // Auto-select condition
                when (suggestion.suggestedCondition) {
                    ItemCondition.LIKE_NEW -> binding.rbConditionLikeNew.isChecked = true
                    ItemCondition.GOOD -> binding.rbConditionGood.isChecked = true
                    ItemCondition.FAIR -> binding.rbConditionFair.isChecked = true
                }
            } else {
                binding.cardAiSuggestionPreview.visibility = View.GONE
            }
        }
    }

    private fun setupSubmitButton() {
        binding.btnSubmitListing.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val desc = binding.etDescription.text.toString().trim()
            val targetOrPrice = binding.etTargetOrPrice.text.toString().trim()

            if (title.isEmpty() || desc.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in title and description", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val category = categories[binding.spinnerCategory.selectedItemPosition]

            val condition = when {
                binding.rbConditionLikeNew.isChecked -> ItemCondition.LIKE_NEW
                binding.rbConditionFair.isChecked -> ItemCondition.FAIR
                else -> ItemCondition.GOOD
            }

            val exchangeMode = when {
                binding.rbModeFree.isChecked -> ExchangeMode.FREE
                binding.rbModeLowCost.isChecked -> ExchangeMode.LOW_COST
                else -> ExchangeMode.SWAP
            }

            val selectedZone = zones[binding.spinnerZone.selectedItemPosition]
            val spotName = viewModel.getHandoverSpots().getOrNull(binding.spinnerMeetupSpot.selectedItemPosition)?.name ?: "Central Library Lobby"

            val tags = viewModel.aiListingSuggestion.value?.suggestedTags ?: listOf("#UMPassItOn", "#CampusReuse")

            viewModel.addListing(
                title = title,
                category = category,
                condition = condition,
                exchangeMode = exchangeMode,
                priceOrSwapTarget = targetOrPrice,
                zone = selectedZone,
                meetupSpot = spotName,
                description = desc,
                tags = tags,
                imageUriStr = selectedImageUriStr
            )

            viewModel.clearAiSuggestions()
            Toast.makeText(requireContext(), "Listing Posted to UM Feed!", Toast.LENGTH_LONG).show()

            // Reset form
            binding.etTitle.setText("")
            binding.etDescription.setText("")
            binding.etTargetOrPrice.setText("")
            selectedImageUriStr = ""
            binding.ivPhotoPreview.visibility = View.GONE

            // Navigate back to Discovery feed
            (activity as? MainActivity)?.selectNavigationTab(R.id.navigation_discovery)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}