package com.pauline24.LockIn

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.pauline24.LockIn.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnCreateAccount.setOnClickListener { createAccount() }

        binding.tvGoToLogin.setOnClickListener {
            finish() // back to LoginActivity
        }
    }

    private fun createAccount() {
        val name = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirmPassword.text.toString()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            toast("Please fill in all fields")
            return
        }
        if (password.length < 6) {
            toast("Password must be at least 6 characters")
            return
        }
        if (password != confirm) {
            toast("Passwords don't match")
            return
        }

        binding.btnCreateAccount.isEnabled = false
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Save the full name on the new account, then continue
                    val profile = UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()
                    val user = task.result?.user
                    if (user != null) {
                        user.updateProfile(profile).addOnCompleteListener { goToDashboard() }
                    } else {
                        goToDashboard()
                    }
                } else {
                    binding.btnCreateAccount.isEnabled = true
                    toast(task.exception?.localizedMessage ?: "Sign up failed")
                }
            }
    }

    private fun goToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finishAffinity() // closes Register and Login so Back doesn't return to them
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}