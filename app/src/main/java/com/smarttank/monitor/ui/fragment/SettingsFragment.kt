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

        binding.btnSaveSettings.setOnClickListener {
            saveSettings()
        }
    }

    private fun saveSettings() {
        val name = binding.etTankName.text.toString().ifBlank { "Main Tank" }
        val capacity = binding.etCapacity.text.toString().toDoubleOrNull() ?: 1000.0
        val emptyDist = binding.etEmptyDist.text.toString().toDoubleOrNull() ?: 200.0
        val fullDist = binding.etFullDist.text.toString().toDoubleOrNull() ?: 20.0
        val url = binding.etEsp32Url.text.toString().ifBlank { "http://192.168.1.100" }
        val isSim = binding.switchSimMode.isChecked

        if (emptyDist <= fullDist) {
            Toast.makeText(requireContext(), "Error: Empty distance must be greater than full distance!", Toast.LENGTH_LONG).show()
            return
        }

        val config = TankConfig(
            tankName = name,
            capacityLitres = capacity,
            emptyDistanceCm = emptyDist,
            fullDistanceCm = fullDist,
            esp32BaseUrl = url,
            isSimulationMode = isSim
        )

        Toast.makeText(requireContext(), "Settings saved successfully!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
