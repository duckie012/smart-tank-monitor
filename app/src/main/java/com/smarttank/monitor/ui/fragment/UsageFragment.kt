package com.smarttank.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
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

        viewModel.recentReadings.observe(viewLifecycleOwner) { readings ->
            adapter.submitList(readings)

            if (readings.isNotEmpty()) {
                var totalConsumed = 0.0
                var totalRefilled = 0.0
                for (i in 0 until readings.size - 1) {
                    val curr = readings[i].volumeLitres
                    val prev = readings[i + 1].volumeLitres
                    val diff = curr - prev
                    if (diff < 0) {
                        totalConsumed += -diff
                    } else if (diff > 0) {
                        totalRefilled += diff
                    }
                }
                binding.tvUsageEst.text = "Consumed: ~${totalConsumed.toInt()} L | Refilled: ~${totalRefilled.toInt()} L"
            } else {
                binding.tvUsageEst.text = "No usage history recorded yet."
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
