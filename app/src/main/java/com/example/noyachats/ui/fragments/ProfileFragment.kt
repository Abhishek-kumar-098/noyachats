package com.example.noyachats.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.databinding.FragmentProfileBinding
import com.example.noyachats.ui.activities.AuthActivity
import com.example.noyachats.utils.TokenManager
import com.example.noyachats.viewmodel.ChatViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var tokenManager: TokenManager
    private val viewModel: ChatViewModel by activityViewModels {
        ChatViewModel.Factory(ChatRepository(TokenManager(requireContext())))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tokenManager = TokenManager(requireContext())

        binding.tvUsername.text = tokenManager.getUsername()
        binding.tvUserId.text   = "ID: ${tokenManager.getUserIdSync().takeLast(8).uppercase()}"

        val avatar = tokenManager.getAvatar()
        if (avatar.isNotEmpty()) {
            Glide.with(this).load(avatar).circleCrop().into(binding.ivAvatar)
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
