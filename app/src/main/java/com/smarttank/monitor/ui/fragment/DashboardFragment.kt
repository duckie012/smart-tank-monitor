package com.smarttank.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.smarttank.monitor.databinding.FragmentDashboardBinding
import com.smarttank.monitor.viewmodel.WaterTankViewModel

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WaterTankViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.tankState.observe(viewLifecycleOwner) { state ->
            binding.waterTankView.setWaterLevel(state.waterLevelPercentage, state.waterStatus)
            binding.tvVolume.text = "${state.currentVolumeLiters.toInt()} L / ${state.totalCapacityLiters.toInt()} L"
            binding.tvTemperature.text = "${state.waterTemperatureC} °C"
            binding.tvTds.text = "${state.waterTdsPpm} PPM"
            binding.tvStatusMessage.text = state.statusMessage

            val config = viewModel.getConfig()
            binding.tvTankName.text = config.tankName
            binding.tvSourceBadge.text = if (config.isSimulationMode) "SIMULATION" else "ESP32 LAN"

            if (binding.switchPump.isChecked != state.isPumpOn) {
                binding.switchPump.isChecked = state.isPumpOn
            }
            if (binding.switchAutoRefill.isChecked != state.isAutoRefillEnabled) {
                binding.switchAutoRefill.isChecked = state.isAutoRefillEnabled
            }

            // Hide/show simulation card based on mode
            binding.simulationCard.visibility = if (config.isSimulationMode) View.VISIBLE else View.GONE
        }
    }

    private fun setupListeners() {
        binding.switchPump.setOnCheckedChangeListener { _, isChecked ->
            viewModel.togglePump(isChecked)
        }

        binding.switchAutoRefill.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleAutoRefill(isChecked)
        }

        binding.btnRefill.setOnClickListener {
            viewModel.simulateRefill()
        }

        binding.btnDrain.setOnClickListener {
            viewModel.simulateDrain()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
