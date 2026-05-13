package com.libraria.app.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.libraria.app.LibrariaApp
import com.libraria.app.databinding.ActivityAuthBinding
import com.libraria.app.library.LibraryActivity
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(
            (application as LibrariaApp).userRepository,
            (application as LibrariaApp).sessionManager
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auto-skip if already logged in
        val session = (application as LibrariaApp).sessionManager
        if (session.isLoggedIn()) {
            goToLibrary()
            return
        }

        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupActions()
        observeViewModel()
    }

    private fun setupTabs() {
        binding.tabSignIn.setOnClickListener { showSignIn() }
        binding.tabSignUp.setOnClickListener { showSignUp() }
        binding.btnForgotPassword.setOnClickListener { showReset() }
        showSignIn()
    }

    private fun showSignIn() {
        binding.tabSignIn.isSelected = true
        binding.tabSignUp.isSelected = false
        binding.layoutName.visibility = View.GONE
        binding.btnForgotPassword.visibility = View.VISIBLE
        binding.btnSubmit.text = "Sign in"
    }

    private fun showSignUp() {
        binding.tabSignIn.isSelected = false
        binding.tabSignUp.isSelected = true
        binding.layoutName.visibility = View.VISIBLE
        binding.btnForgotPassword.visibility = View.GONE
        binding.btnSubmit.text = "Create account"
    }

    private fun showReset() {
        binding.tabSignIn.isSelected = false
        binding.tabSignUp.isSelected = false
        binding.layoutName.visibility = View.GONE
        binding.btnForgotPassword.visibility = View.GONE
        binding.btnSubmit.text = "Reset password"
        Toast.makeText(this, "Enter email and new password to reset", Toast.LENGTH_LONG).show()
    }

    private fun setupActions() {
        binding.btnSubmit.setOnClickListener {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val name     = binding.etName.text.toString().trim()

            when {
                binding.tabSignIn.isSelected -> viewModel.signIn(email, password)
                binding.tabSignUp.isSelected -> viewModel.signUp(name, email, password)
                else -> viewModel.resetPassword(email, password)
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is AuthUiState.Idle    -> setLoading(false)
                    is AuthUiState.Loading -> setLoading(true)
                    is AuthUiState.Success -> {
                        if (binding.btnSubmit.text == "Reset password") {
                            Toast.makeText(this@AuthActivity, "Password reset successfully! Please sign in.", Toast.LENGTH_LONG).show()
                            showSignIn()
                        } else {
                            goToLibrary()
                        }
                    }
                    is AuthUiState.Error   -> {
                        setLoading(false)
                        Toast.makeText(this@AuthActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSubmit.isEnabled = !loading
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSubmit.text = if (loading) "Please wait…" else
            when {
                binding.tabSignIn.isSelected -> "Sign in"
                binding.tabSignUp.isSelected -> "Create account"
                else -> "Reset password"
            }
    }

    private fun goToLibrary() {
        startActivity(Intent(this, LibraryActivity::class.java))
        finish()
    }
}
