package com.example.weatherapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.weatherapplication.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            goToMain()
        }

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.btnRegister.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }
    }

    private fun loginUser() {

        val email =
            binding.etEmail.text.toString().trim()

        val password =
            binding.etPassword.text.toString().trim()

        if (email.isEmpty()) {

            binding.tvError.visibility = View.VISIBLE
            binding.tvError.text =
                "Please enter your email."

            return
        }

        if (password.isEmpty()) {

            binding.tvError.visibility = View.VISIBLE
            binding.tvError.text =
                "Please enter your password."

            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE
        binding.btnLogin.isEnabled = false

        auth.signInWithEmailAndPassword(
            email,
            password
        ).addOnCompleteListener { task ->

            binding.progressBar.visibility =
                View.GONE

            binding.btnLogin.isEnabled = true

            if (task.isSuccessful) {

                Toast.makeText(
                    this,
                    "Login successful",
                    Toast.LENGTH_SHORT
                ).show()

                goToMain()

            } else {

                binding.tvError.visibility =
                    View.VISIBLE

                binding.tvError.text =
                    task.exception?.message
                        ?: "Login failed."
            }
        }
    }

    private fun goToMain() {

        startActivity(
            Intent(
                this,
                MainActivity::class.java
            )
        )

        finish()
    }
}