package com.example.grsgot.ui.characterlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.grsgot.R
import com.example.grsgot.databinding.FragmentCharacterListBinding
import com.example.grsgot.domain.model.Character
import com.example.grsgot.ui.detail.DetailArgs
import com.example.grsgot.util.Resource
import com.example.grsgot.util.ServiceLocator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class CharacterListFragment : Fragment() {

    private var _binding: FragmentCharacterListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CharacterListViewModel by viewModels {
        viewModelFactory {
            initializer {
                CharacterListViewModel(ServiceLocator.characterRepository)
            }
        }
    }

    private lateinit var adapter: CharacterAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        setupSearch()
        observeCharacters()
    }

    private fun setupRecycler() {
        adapter = CharacterAdapter(::onCharacterClicked)
        binding.recyclerCharacters.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCharacters.adapter = adapter
    }

    private fun setupSearch() {
        binding.searchEdit.doAfterTextChanged { text ->
            viewModel.filter(text.toString())
        }
    }

    private fun onCharacterClicked(character: Character) {
        findNavController().navigate(
            R.id.detailFragment,
            bundleOf(DetailArgs.KEY_CHARACTER_ID to character.id)
        )
    }

    private fun observeCharacters() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.characters.collectLatest(::render)
        }
    }

    private fun render(state: Resource<List<Character>>) {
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