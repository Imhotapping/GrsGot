package com.example.grsgot.ui.detail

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
import coil.load
import com.example.grsgot.R
import com.example.grsgot.databinding.FragmentDetailBinding
import com.example.grsgot.domain.model.Character
import com.example.grsgot.ui.characterlist.CharacterAdapter
import com.example.grsgot.util.Resource
import com.example.grsgot.util.ServiceLocator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels {
        viewModelFactory {
            initializer {
                DetailViewModel(
                    repository = ServiceLocator.characterRepository,
                    characterId = readCharacterId(),
                    houseName = readHouseName()
                )
            }
        }
    }

    private lateinit var characterAdapter: CharacterAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMembersRecycler()
        observeDetail()
    }


    private fun readCharacterId(): Int? {
        val args = requireArguments()
        return if (args.containsKey(DetailArgs.KEY_CHARACTER_ID))
            args.getInt(DetailArgs.KEY_CHARACTER_ID) else null
    }

    private fun readHouseName(): String? =
        requireArguments().getString(DetailArgs.KEY_HOUSE_NAME)


    private fun setupMembersRecycler() {
        characterAdapter = CharacterAdapter(::onMemberClicked)
        binding.recyclerMembers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMembers.adapter = characterAdapter
    }

    private fun onMemberClicked(character: Character) {
        findNavController().navigate(
            R.id.detailFragment,
            bundleOf(DetailArgs.KEY_CHARACTER_ID to character.id)
        )
    }

    private fun observeDetail() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.detail.collectLatest(::render)
        }
    }

    private fun render(state: Resource<DetailViewModel.DetailData>) {
        binding.progressBar.visibility = if (state is Resource.Loading) View.VISIBLE else View.GONE
        binding.textError.visibility = if (state is Resource.Error) View.VISIBLE else View.GONE

        when (state) {
            is Resource.Loading -> Unit
            is Resource.Success -> renderContent(state.data)
            is Resource.Error -> binding.textError.text =
                state.message.ifBlank { getString(R.string.error_unknown) }
        }
    }

    private fun renderContent(data: DetailViewModel.DetailData) {
        when (data) {
            is DetailViewModel.DetailData.CharacterDetail -> showCharacter(data.character)
            is DetailViewModel.DetailData.HouseDetail -> showHouse(data)
        }
    }

    private fun showCharacter(character: Character) {
        binding.characterScroll.visibility = View.VISIBLE
        binding.houseMembersGroup.visibility = View.GONE

        binding.textName.text = character.fullName
        binding.textHouse.text = character.house
        binding.textTitle.text = character.title
        binding.imageCharacter.load(character.imageUrl) {
            placeholder(android.R.drawable.ic_menu_gallery)
            error(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun showHouse(data: DetailViewModel.DetailData.HouseDetail) {
        binding.characterScroll.visibility = View.GONE
        binding.houseMembersGroup.visibility = View.VISIBLE

        binding.textHouseTitle.text = data.houseName
        characterAdapter.submitList(data.members)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}