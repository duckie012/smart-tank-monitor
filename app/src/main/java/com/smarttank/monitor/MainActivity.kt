package com.smarttank.monitor

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.smarttank.monitor.databinding.ActivityMainBinding
import com.smarttank.monitor.viewmodel.WaterTankViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WaterTankViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.tankState.observe(this) { state ->
            binding.waterTankView.setWaterLevel(state.waterLevelPercentage, state.waterStatus)
            binding.tvVolume.text = "${state.currentVolumeLiters.toInt()} L"
            binding.tvTemperature.text = "${state.waterTemperatureC} °C"
            binding.tvTds.text = "${state.waterTdsPpm} PPM"
            binding.tvStatusMessage.text = "Status: ${state.statusMessage}"

            if (binding.switchPump.isChecked != state.isPumpOn) {
                binding.switchPump.isChecked = state.isPumpOn
            }
            if (binding.switchAutoRefill.isChecked != state.isAutoRefillEnabled) {
                binding.switchAutoRefill.isChecked = state.isAutoRefillEnabled
            }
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
}
