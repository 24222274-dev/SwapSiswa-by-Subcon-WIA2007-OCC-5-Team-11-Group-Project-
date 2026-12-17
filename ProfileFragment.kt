package com.um.swapsiswa.ui.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.um.swapsiswa.databinding.DialogEditProfileBinding
import com.um.swapsiswa.databinding.FragmentProfileBinding
import com.um.swapsiswa.model.HandoverStatus
import com.um.swapsiswa.ui.activities.LoginActivity
import com.um.swapsiswa.ui.adapters.HandoverAdapter
import com.um.swapsiswa.viewmodel.MainViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var historyAdapter: HandoverAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        binding.btnSwitchAccount.setOnClickListener {
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HandoverAdapter(
            handovers = emptyList(),
            onCompleteClick = { item ->
                viewModel.updateHandoverStatus(item.id, HandoverStatus.COMPLETED)
                Toast.makeText(requireContext(), "Exchange status updated!", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvProfileImpactHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            binding.tvProfileName.text = user.name
            binding.tvStudentTag.text = user.studentIdTag
            binding.tvStatHandovers.text = "${user.completedHandovers}"

            binding.tvProfileFaculty.text = user.faculty
            binding.tvProfileCollege.text = user.residentialCollege
            binding.tvProfileSpot.text = user.preferredMeetupSpot
        }

        viewModel.impactStats.observe(viewLifecycleOwner) { stats ->
            binding.tvImpactWaste.text = "${stats.estimatedKgWasteDiverted} kg"
            binding.tvImpactMoney.text = "RM ${stats.totalMoneySavedRm.toInt()}"

            val rankings = stats.collegeRankings
            val rankViews = listOf(
                Pair(binding.tvLeaderCollege1, binding.tvLeaderCount1),
                Pair(binding.tvLeaderCollege2, binding.tvLeaderCount2),
                Pair(binding.tvLeaderCollege3, binding.tvLeaderCount3)
            )

            for (i in rankViews.indices) {
                if (i < rankings.size) {
                    rankViews[i].first.text = "${i + 1}. ${rankings[i].first.substringBefore(" (")}"
                    rankViews[i].second.text = "${rankings[i].second} items reused"
                }
            }
        }

        viewModel.handovers.observe(viewLifecycleOwner) { list ->
            historyAdapter.updateData(list)
        }
    }

    private fun showEditProfileDialog() {
        val user = viewModel.user.value ?: return
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.dialogEtName.setText(user.name)
        dialogBinding.dialogEtFaculty.setText(user.faculty)
        dialogBinding.dialogEtCollege.setText(user.residentialCollege)
        dialogBinding.dialogEtSpot.setText(user.preferredMeetupSpot)

        dialogBinding.dialogBtnProfileCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogBtnProfileSave.setOnClickListener {
            val name = dialogBinding.dialogEtName.text.toString().trim()
            val faculty = dialogBinding.dialogEtFaculty.text.toString().trim()
            val college = dialogBinding.dialogEtCollege.text.toString().trim()
            val spot = dialogBinding.dialogEtSpot.text.toString().trim()

            viewModel.updateProfile(name, faculty, college, spot)
            Toast.makeText(requireContext(), "Profile Updated Successfully!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}