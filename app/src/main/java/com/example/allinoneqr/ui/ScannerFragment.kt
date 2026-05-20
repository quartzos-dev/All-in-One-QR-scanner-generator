package com.example.allinoneqr.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.allinoneqr.R
import com.example.allinoneqr.databinding.FragmentScannerBinding
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class ScannerFragment : Fragment() {
    private var _binding: FragmentScannerBinding? = null
    private val binding get() = _binding!!

    private val scanner = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            val fmt = result.formatName ?: "UNKNOWN"
            binding.result.text = "${result.contents}\nFormat: $fmt"
            (activity as? CodeEventSink)?.onCodeEvent(result.contents, fmt, false)
        } else {
            binding.result.text = getString(R.string.msg_no_code_scanned)
        }
    }

    private val permissionReq = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchScan() else Toast.makeText(requireContext(), getString(R.string.msg_camera_required), Toast.LENGTH_LONG).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentScannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.scanBtn.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) launchScan() else permissionReq.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchScan() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
            setPrompt(getString(R.string.scan_prompt))
            setBeepEnabled(true)
            setOrientationLocked(false)
            setTorchEnabled(binding.flashSwitch.isChecked)
        }
        scanner.launch(options)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
