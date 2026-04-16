package co.javeriana.disgrafia.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import co.javeriana.disgrafia.R
import co.javeriana.disgrafia.databinding.FragmentStudentFormBinding

class StudentFormFragment : Fragment() {

    private var _binding: FragmentStudentFormBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val consentTimestamp = arguments?.getLong("consentTimestamp") ?: System.currentTimeMillis()

        binding.btnStartTest.setOnClickListener {
            val name = binding.etFirstName.text.toString().trim()
            val lastName = binding.etLastName.text.toString().trim()
            val age = binding.etAge.text.toString().trim()
            val grade = binding.etGrade.text.toString().trim()
            val school = binding.etSchool.text.toString().trim()

            if (name.isEmpty() || lastName.isEmpty() || age.isEmpty() || grade.isEmpty() || school.isEmpty()) {
                Toast.makeText(requireContext(), "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // TODO: Guardar en Room vía ViewModel
            val studentId = "student-${System.currentTimeMillis()}"

            findNavController().navigate(
                R.id.action_student_to_test,
                bundleOf("studentId" to studentId)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
