package com.example.allinoneqr.ui

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.allinoneqr.R
import com.example.allinoneqr.databinding.FragmentGeneratorBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

class GeneratorFragment : Fragment() {
    private var _binding: FragmentGeneratorBinding? = null
    private val binding get() = _binding!!
    private val formats = listOf(
        BarcodeFormat.QR_CODE, BarcodeFormat.AZTEC, BarcodeFormat.DATA_MATRIX, BarcodeFormat.PDF_417,
        BarcodeFormat.CODE_39, BarcodeFormat.CODE_93, BarcodeFormat.CODE_128, BarcodeFormat.CODABAR,
        BarcodeFormat.EAN_8, BarcodeFormat.EAN_13, BarcodeFormat.ITF, BarcodeFormat.UPC_A, BarcodeFormat.UPC_E
    )
    private val qrErrorLevels = ErrorCorrectionLevel.entries

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.formatSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, formats.map { it.name })
        binding.errorCorrectionSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, qrErrorLevels.map { it.name })
        binding.generateBtn.setOnClickListener {
            val content = binding.contentInput.text.toString().trim()
            if (content.isBlank()) return@setOnClickListener Toast.makeText(requireContext(), getString(R.string.msg_enter_content), Toast.LENGTH_SHORT).show()
            val format = formats[binding.formatSpinner.selectedItemPosition]
            runCatching {
                val bitmap = generate(content, format)
                binding.codeImage.setImageBitmap(bitmap)
                (activity as? CodeEventSink)?.onCodeEvent(content, format.name, true)
            }.onFailure {
                Toast.makeText(requireContext(), getString(R.string.msg_invalid_unsupported, format.name), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun generate(content: String, format: BarcodeFormat): Bitmap {
        val foreground = parseColorOrDefault(binding.foregroundColorInput.text.toString(), Color.BLACK)
        val background = parseColorOrDefault(binding.backgroundColorInput.text.toString(), Color.WHITE)

        val hints = mutableMapOf<EncodeHintType, Any>(EncodeHintType.MARGIN to 1)
        if (format == BarcodeFormat.QR_CODE) {
            hints[EncodeHintType.ERROR_CORRECTION] = qrErrorLevels[binding.errorCorrectionSpinner.selectedItemPosition]
        }

        val matrix: BitMatrix = MultiFormatWriter().encode(content, format, 900, 900, hints)
        val bmp = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
        for (x in 0 until matrix.width) for (y in 0 until matrix.height) bmp.setPixel(x, y, if (matrix[x, y]) foreground else background)
        return bmp
    }

    private fun parseColorOrDefault(raw: String, default: Int): Int = runCatching {
        val normalized = raw.trim().ifBlank { return default }
        Color.parseColor(normalized)
    }.getOrDefault(default)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
