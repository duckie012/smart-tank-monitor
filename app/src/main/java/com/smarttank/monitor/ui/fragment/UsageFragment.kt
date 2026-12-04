package com.smarttank.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.smarttank.monitor.data.local.entity.ReadingEntity
import com.smarttank.monitor.databinding.FragmentUsageBinding
import com.smarttank.monitor.ui.adapter.ReadingAdapter
import com.smarttank.monitor.viewmodel.WaterTankViewModel

class UsageFragment : Fragment() {

    private var _binding: FragmentUsageBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WaterTankViewModel by activityViewModels()
    private val adapter = ReadingAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvReadings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReadings.adapter = adapter

        // Sample initial data list
        val sampleList = listOf(
            ReadingEntity(timestamp = System.currentTimeMillis(), distanceCm = 50.0, waterLevelPercent = 75, volumeLitres = 750.0, source = "SIMULATION"),
            ReadingEntity(timestamp = System.currentTimeMillis() - 3600000, distanceCm = 70.0, waterLevelPercent = 65, volumeLitres = 650.0, source = "SIMULATION"),
            ReadingEntity(timestamp = System.currentTimeMillis() - 7200000, distanceCm = 110.0, waterLevelPercent = 50, volumeLitres = 500.0, source = "SIMULATION")
        )
        adapter.submitList(sampleList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
