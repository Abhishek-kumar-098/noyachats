package com.example.noyachats.ui.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.noyachats.R
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.databinding.FragmentRoomsBinding
import com.example.noyachats.ui.adapters.RoomsAdapter
import com.example.noyachats.utils.TokenManager
import com.example.noyachats.viewmodel.ChatViewModel

class RoomsFragment : Fragment() {

    private var _binding: FragmentRoomsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatViewModel by activityViewModels {
        ChatViewModel.Factory(ChatRepository(TokenManager(requireContext())))
    }
    private lateinit var adapter: RoomsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoomsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupSearch()
        binding.fabNewChat.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)
        }
        viewModel.loadRooms()
    }

    private fun setupRecyclerView() {
        adapter = RoomsAdapter(viewModel.currentUserId) { room ->
            findNavController().navigate(
                R.id.action_rooms_to_chat,
                bundleOf(
                    "roomId"   to room.id,
                    "roomName" to room.name,
                    "roomType" to room.type
                )
            )
        }
        binding.rvRooms.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@RoomsFragment.adapter
            itemAnimator = null
        }
    }

    private fun setupObservers() {
        viewModel.rooms.observe(viewLifecycleOwner) { rooms ->
            adapter.submitList(rooms)
            binding.emptyState.visibility =
                if (rooms.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.newRoom.observe(viewLifecycleOwner) { room ->
            findNavController().navigate(
                R.id.action_rooms_to_chat,
                bundleOf(
                    "roomId"   to room.id,
                    "roomName" to room.name,
                    "roomType" to room.type
                )
            )
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val q = s.toString()
                val filtered = viewModel.rooms.value?.filter {
                    it.name.contains(q, true) ||
                    it.members.any { m -> m.username.contains(q, true) }
                } ?: emptyList()
                adapter.submitList(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
