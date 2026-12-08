package com.smarttank.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.smarttank.monitor.databinding.FragmentPumpBinding
import com.smarttank.monitor.viewmodel.WaterTankViewModel

class PumpFragment : Fragment() {

    private var _binding: FragmentPumpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WaterTankViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPumpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.tankState.observe(viewLifecycleOwner) { state ->
            val statusText = if (state.isPumpOn) "ON (Running)" else "OFF (Stopped)"
            val statusColor = if (state.isPumpOn) 0xFF4CAF50.toInt() else 0xFFD32F2F.toInt()
            binding.tvPumpLargeStatus.text = statusText
            binding.tvPumpLargeStatus.setTextColor(statusColor)

            val modeText = if (state.isAutoRefillEnabled) "Mode: AUTOMATIC (Hysteresis Active)" else "Mode: MANUAL Override"
            binding.tvPumpModeDisplay.text = modeText
        }

        binding.btnStartPump.setOnClickListener {
            viewModel.togglePump(true)
        }

        binding.btnStopPump.setOnClickListener {
            viewModel.togglePump(false)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
