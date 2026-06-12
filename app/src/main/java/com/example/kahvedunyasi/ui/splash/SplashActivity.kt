package com.example.kahvedunyasi.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.OrderRepository
import com.example.kahvedunyasi.data.repository.UserRepository
import com.example.kahvedunyasi.ui.auth.AuthActivity
import com.example.kahvedunyasi.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        UserRepository.init(applicationContext)
        OrderRepository.init(applicationContext)

        Handler(Looper.getMainLooper()).postDelayed({
            val destination = if (UserRepository.isLoggedIn()) MainActivity::class.java else AuthActivity::class.java
            startActivity(Intent(this, destination))
            finish()
        }, 1200L)
    }
}
