package com.example.noyachats.ui.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.databinding.FragmentChatBinding
import com.example.noyachats.ui.adapters.MessagesAdapter
import com.example.noyachats.utils.TokenManager
import com.example.noyachats.viewmodel.ChatViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatViewModel by activityViewModels {
        ChatViewModel.Factory(ChatRepository(TokenManager(requireContext())))
    }
    private lateinit var adapter: MessagesAdapter
    private lateinit var roomId: String
    private var typingJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        roomId = arguments?.getString("roomId") ?: return
        binding.tvChatName.text = arguments?.getString("roomName") ?: "Chat"

        setupRecyclerView()
        setupInput()
        setupObservers()

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        viewModel.loadMessages(roomId)
    }

    private fun setupRecyclerView() {
        adapter = MessagesAdapter(viewModel.currentUserId)
        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
            adapter = this@ChatFragment.adapter
            itemAnimator = null
        }
    }

    private fun setupInput() {
        binding.etMessage.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                typingJob?.cancel()
                if (!s.isNullOrBlank()) {
                    viewModel.sendTyping(roomId, true)
                    typingJob = MainScope().launch {
                        delay(2000)
                        viewModel.sendTyping(roomId, false)
                    }
                } else {
                    viewModel.sendTyping(roomId, false)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.sendMessage(roomId, text)
                binding.etMessage.setText("")
                viewModel.sendTyping(roomId, false)
            }
        }
    }

    private fun setupObservers() {
        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            adapter.submitList(messages) {
                if (messages.isNotEmpty())
                    binding.rvMessages.scrollToPosition(messages.size - 1)
            }
        }
        viewModel.isTyping.observe(viewLifecycleOwner) { typing ->
            binding.typingIndicator.visibility =
                if (typing) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        typingJob?.cancel()
        _binding = null
    }
}
