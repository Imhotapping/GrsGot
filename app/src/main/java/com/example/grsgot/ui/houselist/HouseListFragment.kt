package com.example.grsgot.ui.houselist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.grsgot.R
import com.example.grsgot.databinding.FragmentHouseListBinding
import com.example.grsgot.domain.model.House
import com.example.grsgot.ui.detail.DetailArgs
import com.example.grsgot.util.Resource
import com.example.grsgot.util.ServiceLocator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class HouseListFragment : Fragment() {

    private var _binding: FragmentHouseListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HouseListViewModel by viewModels {
        viewModelFactory {
            initializer {
                HouseListViewModel(ServiceLocator.characterRepository)
            }
        }
    }

    private lateinit var adapter: HouseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHouseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        observeHouses()
    }

    private fun setupRecycler() {
        adapter = HouseAdapter(::onHouseClicked)
        binding.recyclerHouses.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHouses.adapter = adapter
    }

    private fun onHouseClicked(house: House) {
        findNavController().navigate(
            R.id.detailFragment,
            bundleOf(DetailArgs.KEY_HOUSE_NAME to house.name)
        )
    }

    private fun observeHouses() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.houses.collectLatest(::render)
        }
    }

    private fun render(state: Resource<List<House>>) {
        binding.progressBar.visibility = if (state is Resource.Loading) View.VISIBLE else View.GONE
        binding.textError.visibility = if (state is Resource.Error) View.VISIBLE else View.GONE

        when (state) {
            is Resource.Loading -> Unit
            is Resource.Success -> adapter.submitList(state.data)
            is Resource.Error -> binding.textError.text =
                state.message.ifBlank { getString(R.string.error_unknown) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}