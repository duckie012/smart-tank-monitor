package com.smarttank.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.smarttank.monitor.databinding.FragmentSettingsBinding
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.viewmodel.WaterTankViewModel

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WaterTankViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadCurrentConfig()

        binding.btnSaveSettings.setOnClickListener {
            saveSettings()
        }

        binding.btnCalibrate.setOnClickListener {
            calibrateEmptyTank()
        }
    }

    private fun loadCurrentConfig() {
        val config = viewModel.getConfig()
        binding.etTankName.setText(config.tankName)
        binding.etCapacity.setText(config.capacityLitres.toString())
        binding.etEmptyDist.setText(config.emptyDistanceCm.toString())
        binding.etFullDist.setText(config.fullDistanceCm.toString())
        binding.etPumpStart.setText(config.pumpStartPercent.toString())
        binding.etPumpStop.setText(config.pumpStopPercent.toString())
        binding.etEsp32Url.setText(config.esp32BaseUrl)
        binding.switchSimMode.isChecked = config.isSimulationMode
    }

    private fun saveSettings() {
        val name = binding.etTankName.text.toString().ifBlank { "Main Tank" }
        val capacity = binding.etCapacity.text.toString().toDoubleOrNull() ?: 1000.0
        val emptyDist = binding.etEmptyDist.text.toString().toDoubleOrNull() ?: 200.0
        val fullDist = binding.etFullDist.text.toString().toDoubleOrNull() ?: 20.0
        val pumpStart = binding.etPumpStart.text.toString().toIntOrNull() ?: 30
        val pumpStop = binding.etPumpStop.text.toString().toIntOrNull() ?: 95
        val url = binding.etEsp32Url.text.toString().ifBlank { "http://192.168.1.100" }
        val isSim = binding.switchSimMode.isChecked

        if (emptyDist <= fullDist) {
            Toast.makeText(requireContext(), "Error: Empty distance must be greater than full distance!", Toast.LENGTH_LONG).show()
            return
        }

        if (pumpStart >= pumpStop) {
            Toast.makeText(requireContext(), "Error: Pump start threshold must be less than pump stop threshold!", Toast.LENGTH_LONG).show()
            return
        }

        if (pumpStart !in 1..99 || pumpStop !in 1..100) {
            Toast.makeText(requireContext(), "Error: Pump setpoints must be between 1% and 100%!", Toast.LENGTH_LONG).show()
            return
        }

        val config = TankConfig(
            tankName = name,
            capacityLitres = capacity,
            emptyDistanceCm = emptyDist,
            fullDistanceCm = fullDist,
            pumpStartPercent = pumpStart,
            pumpStopPercent = pumpStop,
            esp32BaseUrl = url,
            isSimulationMode = isSim
        )

        if (!config.isValid) {
            Toast.makeText(requireContext(), "Error: Invalid configuration parameters!", Toast.LENGTH_LONG).show()
            return
        }

        viewModel.updateConfig(config) { success, error ->
            if (success) {
                Toast.makeText(requireContext(), "Settings saved & synced successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Saved locally, but ESP32 sync failed: $error", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun calibrateEmptyTank() {
        binding.btnCalibrate.isEnabled = false
        binding.btnCalibrate.text = "Calibrating HC-SR04..."
        viewModel.calibrateEmptyTank { success, newDistance, error ->
            binding.btnCalibrate.isEnabled = true
            binding.btnCalibrate.text = "CALIBRATE EMPTY TANK (HC-SR04 POST /api/calibrate)"
            if (success) {
                if (newDistance != null) {
                    binding.etEmptyDist.text = android.text.Editable.Factory.getInstance().newEditable(newDistance.toString())
                }
                Toast.makeText(requireContext(), "Empty Tank Calibrated Successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Calibration Failed: $error", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
