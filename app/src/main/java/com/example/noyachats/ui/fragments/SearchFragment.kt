package com.example.noyachats.ui.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.databinding.FragmentSearchBinding
import com.example.noyachats.ui.adapters.UserSearchAdapter
import com.example.noyachats.utils.TokenManager
import com.example.noyachats.viewmodel.ChatViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatViewModel by activityViewModels {
        ChatViewModel.Factory(ChatRepository(TokenManager(requireContext())))
    }
    private lateinit var adapter: UserSearchAdapter
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = UserSearchAdapter { user -> viewModel.startDirectChat(user.id) }
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SearchFragment.adapter
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                val q = s.toString().trim()
                binding.tvHint.visibility =
                    if (q.isEmpty()) View.VISIBLE else View.GONE
                searchJob = MainScope().launch {
                    delay(400)
                    viewModel.searchUsers(q)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        viewModel.searchResults.observe(viewLifecycleOwner) { users ->
            adapter.submitList(users)
            binding.tvNoResults.visibility =
                if (users.isEmpty() && binding.etSearch.text?.isNotBlank() == true)
                    View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }
}
