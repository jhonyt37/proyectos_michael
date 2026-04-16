package co.javeriana.disgrafia.ui.test

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import co.javeriana.disgrafia.databinding.FragmentTestProtocolBinding
import co.javeriana.disgrafia.domain.model.TestType

class TestProtocolFragment : Fragment() {

    private var _binding: FragmentTestProtocolBinding? = null
    private val binding get() = _binding!!

    private val testSequence = TestType.values().toList()
    private var currentTestIndex = 0
    private var timer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTestProtocolBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        showCurrentTest()

        binding.btnCapturePhoto.setOnClickListener {
            // TODO: Lanzar CameraX para captura de foto
            Toast.makeText(requireContext(), "Foto capturada (simulado)", Toast.LENGTH_SHORT).show()
            markTestComplete()
        }

        binding.btnNextTest.setOnClickListener {
            if (currentTestIndex < testSequence.size - 1) {
                currentTestIndex++
                showCurrentTest()
            } else {
                Toast.makeText(requireContext(), "¡Protocolo completado! Los datos se sincronizarán cuando haya conexión.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showCurrentTest() {
        timer?.cancel()
        val test = testSequence[currentTestIndex]
        binding.tvTestNumber.text = "Prueba ${currentTestIndex + 1} de ${testSequence.size}"
        binding.tvTestName.text = test.displayName
        binding.tvInstruction.text = test.instruction
        binding.btnCapturePhoto.isEnabled = false
        binding.btnNextTest.isEnabled = false

        if (test.timed) {
            binding.tvTimer.visibility = View.VISIBLE
            startTimer(120)  // 2 minutos para prueba cronometrada
        } else {
            binding.tvTimer.visibility = View.GONE
            binding.btnCapturePhoto.isEnabled = true
        }
    }

    private fun startTimer(seconds: Int) {
        timer = object : CountDownTimer(seconds * 1000L, 1000) {
            override fun onTick(millisLeft: Long) {
                val s = millisLeft / 1000
                binding.tvTimer.text = String.format("%02d:%02d", s / 60, s % 60)
            }
            override fun onFinish() {
                binding.tvTimer.text = "00:00"
                binding.btnCapturePhoto.isEnabled = true
            }
        }.start()
    }

    private fun markTestComplete() {
        binding.btnNextTest.isEnabled = true
    }

    override fun onDestroyView() {
        timer?.cancel()
        super.onDestroyView()
        _binding = null
    }
}
