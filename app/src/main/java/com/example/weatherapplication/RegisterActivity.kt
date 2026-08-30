package com.example.weatherapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.weatherapplication.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.btnLogin.setOnClickListener {
            finish()
        }
    }

    private fun registerUser() {

        val email =
            binding.etEmail.text.toString().trim()

        val password =
            binding.etPassword.text.toString().trim()

        val confirmPassword =
            binding.etConfirmPassword.text.toString().trim()

        if (email.isEmpty()) {

            showError("Please enter your email.")
            return
        }

        if (password.length < 6) {

            showError(
                "Password must contain at least 6 characters."
            )

            return
        }

        if (password != confirmPassword) {

            showError(
                "Passwords do not match."
            )

            return
        }

        binding.progressBar.visibility =
            View.VISIBLE

        binding.tvError.visibility =
            View.GONE

        binding.btnRegister.isEnabled =
            false

        auth.createUserWithEmailAndPassword(
            email,
            password
        ).addOnCompleteListener { task ->

            binding.progressBar.visibility =
                View.GONE

            binding.btnRegister.isEnabled =
                true

            if (task.isSuccessful) {

                startActivity(
                    Intent(
                        this,
                        MainActivity::class.java
                    )
                )

                finish()

            } else {

                showError(
                    task.exception?.message
                        ?: "Registration failed."
                )
            }
        }
    }

    private fun showError(message: String) {

        binding.tvError.visibility =
            View.VISIBLE

        binding.tvError.text =
            message
    }
}