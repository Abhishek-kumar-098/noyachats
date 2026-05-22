package com.example.noyachats.ui.activities

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.noyachats.data.api.RetrofitClient
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.databinding.ActivityAuthBinding
import com.example.noyachats.utils.SocketManager
import com.example.noyachats.utils.TokenManager
import com.example.noyachats.viewmodel.AuthState
import com.example.noyachats.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var tokenManager: TokenManager

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModel.Factory(ChatRepository(tokenManager))
    }

    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tokenManager = TokenManager(applicationContext)
        RetrofitClient.init(tokenManager)
        SocketManager.init(tokenManager)

        // Auto-login if token exists
        lifecycleScope.launch {
            if (tokenManager.isLoggedIn()) {
                navigateToMain()
                return@launch
            }
        }

        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAnimations()
        setupTabs()
        setupObservers()
        setupClickListeners()
    }

    private fun setupAnimations() {
        binding.cardAuth.alpha = 0f
        binding.cardAuth.translationY = 60f
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(binding.cardAuth, "alpha", 0f, 1f).apply { duration = 600 },
                ObjectAnimator.ofFloat(binding.cardAuth, "translationY", 60f, 0f).apply { duration = 600 }
            )
            startDelay = 200
            start()
        }
    }

    private fun setupTabs() {
        binding.tabLogin.setOnClickListener    { if (!isLoginMode) switchToLogin() }
        binding.tabRegister.setOnClickListener { if (isLoginMode)  switchToRegister() }
    }

    private fun switchToLogin() {
        isLoginMode = true
        binding.loginFields.visibility    = View.VISIBLE
        binding.registerFields.visibility = View.GONE
        binding.btnSubmit.text = "Sign In"
        binding.tabLogin.setTextColor(getColor(com.example.noyachats.R.color.nova_primary))
        binding.tabLogin.setBackgroundResource(com.example.noyachats.R.drawable.bg_tab_active)
        binding.tabRegister.setTextColor(getColor(com.example.noyachats.R.color.text_secondary))
        binding.tabRegister.setBackgroundResource(android.R.color.transparent)
    }

    private fun switchToRegister() {
        isLoginMode = false
        binding.loginFields.visibility    = View.GONE
        binding.registerFields.visibility = View.VISIBLE
        binding.btnSubmit.text = "Create Account"
        binding.tabRegister.setTextColor(getColor(com.example.noyachats.R.color.nova_primary))
        binding.tabRegister.setBackgroundResource(com.example.noyachats.R.drawable.bg_tab_active)
        binding.tabLogin.setTextColor(getColor(com.example.noyachats.R.color.text_secondary))
        binding.tabLogin.setBackgroundResource(android.R.color.transparent)
    }

    private fun setupClickListeners() {
        binding.btnSubmit.setOnClickListener {
            if (isLoginMode) {
                val email    = binding.etLoginEmail.text.toString().trim()
                val password = binding.etLoginPassword.text.toString().trim()
                if (email.isNotEmpty() && password.isNotEmpty())
                    viewModel.login(email, password)
                else showError("Please fill in all fields")
            } else {
                val username = binding.etRegUsername.text.toString().trim()
                val email    = binding.etRegEmail.text.toString().trim()
                val password = binding.etRegPassword.text.toString().trim()
                if (username.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty())
                    viewModel.register(username, email, password)
                else showError("Please fill in all fields")
            }
        }
    }

    private fun setupObservers() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthState.Loading -> showLoading(true)
                is AuthState.Success -> { showLoading(false); navigateToMain() }
                is AuthState.Error   -> { showLoading(false); showError(state.message) }
            }
        }
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSubmit.isEnabled    = !loading
        binding.tvError.visibility     = View.GONE
    }

    private fun showError(message: String) {
        binding.tvError.text       = message
        binding.tvError.visibility = View.VISIBLE
        ObjectAnimator.ofFloat(
            binding.cardAuth, "translationX",
            0f, -12f, 12f, -8f, 8f, -4f, 4f, 0f
        ).apply { duration = 400 }.start()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
