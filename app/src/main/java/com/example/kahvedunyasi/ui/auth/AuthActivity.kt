package com.example.kahvedunyasi.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.UserRepository
import com.example.kahvedunyasi.ui.main.MainActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val authTabs = findViewById<TabLayout>(R.id.authTabs)
        val loginContainer = findViewById<FrameLayout>(R.id.loginContainer)
        val registerContainer = findViewById<FrameLayout>(R.id.registerContainer)
        val loginUsernameInput = findViewById<TextInputEditText>(R.id.loginUsernameInput)
        val loginPasswordInput = findViewById<TextInputEditText>(R.id.loginPasswordInput)
        val registerUsernameInput = findViewById<TextInputEditText>(R.id.registerUsernameInput)
        val registerEmailInput = findViewById<TextInputEditText>(R.id.registerEmailInput)
        val registerPasswordInput = findViewById<TextInputEditText>(R.id.registerPasswordInput)
        val registerConfirmPasswordInput = findViewById<TextInputEditText>(R.id.registerConfirmPasswordInput)

        authTabs.addTab(authTabs.newTab().setText(getString(R.string.login)))
        authTabs.addTab(authTabs.newTab().setText(getString(R.string.register)))
        authTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val loginVisible = tab.position == 0
                loginContainer.visibility = if (loginVisible) android.view.View.VISIBLE else android.view.View.GONE
                registerContainer.visibility = if (loginVisible) android.view.View.GONE else android.view.View.VISIBLE
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit

            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        findViewById<MaterialButton>(R.id.loginButton).setOnClickListener {
            val username = loginUsernameInput.text?.toString().orEmpty().trim()
            val password = loginPasswordInput.text?.toString().orEmpty()
            if (username.isBlank() || password.isBlank()) {
                toast("Kullanici adi ve sifre gereklidir.")
                return@setOnClickListener
            }

            val result = UserRepository.login(username, password)
            toast(result.message)
            if (result.success) openMain()
        }

        findViewById<MaterialButton>(R.id.registerButton).setOnClickListener {
            val username = registerUsernameInput.text?.toString().orEmpty().trim()
            val email = registerEmailInput.text?.toString().orEmpty().trim()
            val password = registerPasswordInput.text?.toString().orEmpty()
            val confirmPassword = registerConfirmPasswordInput.text?.toString().orEmpty()

            if (username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                toast("Tum alanlari doldurun.")
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                toast("Gecerli bir e-posta girin.")
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                toast("Sifreler eslesmiyor.")
                return@setOnClickListener
            }

            val result = UserRepository.registerUser(username, email, password)
            toast(result.message)
            if (result.success) openMain()
        }

        findViewById<MaterialButton>(R.id.guestButton).setOnClickListener {
            UserRepository.loginAsGuest()
            openMain()
        }
    }

    private fun openMain() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
        )
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
