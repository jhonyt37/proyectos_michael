package co.javeriana.disgrafia.ui.consent

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import co.javeriana.disgrafia.R
import co.javeriana.disgrafia.databinding.FragmentConsentBinding

/**
 * Pantalla obligatoria de validación del consentimiento informado.
 * Requisito legal: el docente DEBE confirmar que tiene el consentimiento
 * firmado por el padre/acudiente antes de iniciar la prueba.
 * Se guarda un log con fecha/hora del momento de validación.
 */
class ConsentFragment : Fragment() {

    private var _binding: FragmentConsentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConsentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnContinue.isEnabled = false

        binding.checkboxConsent.setOnCheckedChangeListener { _, isChecked ->
            binding.btnContinue.isEnabled = isChecked
        }

        binding.btnContinue.setOnClickListener {
            if (!binding.checkboxConsent.isChecked) {
                Toast.makeText(
                    requireContext(),
                    "Debe confirmar que tiene el consentimiento informado firmado",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // Pasar el timestamp de validación al siguiente fragmento
            val consentTimestamp = System.currentTimeMillis()
            val bundle = Bundle().apply {
                putLong("consentTimestamp", consentTimestamp)
            }
            findNavController().navigate(R.id.action_consent_to_student_form, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
