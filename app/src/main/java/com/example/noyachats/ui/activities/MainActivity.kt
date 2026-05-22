package com.example.noyachats.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.example.noyachats.R
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.databinding.ActivityMainBinding
import com.example.noyachats.utils.TokenManager
import com.example.noyachats.viewmodel.ChatViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var tokenManager: TokenManager

    private val viewModel: ChatViewModel by viewModels {
        ChatViewModel.Factory(ChatRepository(tokenManager))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tokenManager = TokenManager(applicationContext)

        if (!tokenManager.isLoggedIn()) {
            navigateToAuth()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        setupToolbar()
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)
    }

    private fun setupToolbar() {
        val avatar = tokenManager.getAvatar()
        if (avatar.isNotEmpty()) {
            Glide.with(this).load(avatar).circleCrop().into(binding.ivAvatar)
        }
        binding.ivAvatar.setOnClickListener {
            navController.navigate(R.id.profileFragment)
        }
        binding.btnSearch.setOnClickListener {
            navController.navigate(R.id.searchFragment)
        }
    }

    fun logout() {
        viewModel.logout()
        navigateToAuth()
    }

    private fun navigateToAuth() {
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
