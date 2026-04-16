package co.javeriana.eventos.ui.catalog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import co.javeriana.eventos.R
import co.javeriana.eventos.databinding.FragmentCatalogBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CatalogViewModel by viewModels()
    private lateinit var adapter: EventAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter { event ->
            findNavController().navigate(
                R.id.action_catalog_to_detail,
                bundleOf("eventId" to event.id)
            )
        }
        binding.rvEvents.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.events.observe(viewLifecycleOwner) { events ->
            adapter.submitList(events)
            binding.tvEmpty.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.swipeRefresh.isRefreshing = loading
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener { viewModel.loadEvents() }
        binding.chipAll.setOnClickListener { viewModel.clearFilters() }
        binding.chipPresencial.setOnClickListener { viewModel.filterByModality("PRESENCIAL") }
        binding.chipVirtual.setOnClickListener { viewModel.filterByModality("VIRTUAL") }
        binding.chipHybrid.setOnClickListener { viewModel.filterByModality("HYBRID") }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
