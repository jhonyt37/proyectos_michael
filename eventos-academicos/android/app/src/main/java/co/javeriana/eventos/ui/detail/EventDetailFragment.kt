package co.javeriana.eventos.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import co.javeriana.eventos.databinding.FragmentEventDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EventDetailFragment : Fragment() {

    private var _binding: FragmentEventDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EventDetailViewModel by viewModels()

    // ID del usuario logueado — en producción viene del AuthManager/Session
    private val currentUserId = "usuario-demo-uuid"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val eventId = arguments?.getString("eventId") ?: return
        viewModel.loadEvent(eventId)

        setupObservers(eventId)
    }

    private fun setupObservers(eventId: String) {
        viewModel.event.observe(viewLifecycleOwner) { event ->
            event ?: return@observe
            binding.apply {
                tvTitle.text = event.title
                tvDescription.text = event.description
                tvDate.text = "Fecha: ${event.startDateTime.take(16).replace("T", " ")}"
                tvModality.text = "Modalidad: ${event.modality}"
                tvLocation.text = event.location ?: event.virtualLink ?: "Por confirmar"
                tvCapacity.text = "${event.availableSpots} cupos disponibles de ${event.capacity}"
                tvPrice.text = if (event.isFree()) "Gratuito" else "Precio: $${event.price}"
                tvCategory.text = event.category

                btnRegister.isEnabled = event.isAvailable()
                btnRegister.text = when {
                    !event.isAvailable() && event.availableSpots <= 0 -> "Sin cupos"
                    !event.isAvailable() -> "No disponible"
                    else -> if (event.isFree()) "Inscribirse gratis" else "Inscribirse - $${event.price}"
                }

                btnRegister.setOnClickListener {
                    viewModel.register(eventId, currentUserId)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnRegister.isEnabled = !loading
        }

        viewModel.message.observe(viewLifecycleOwner) { message ->
            message?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
