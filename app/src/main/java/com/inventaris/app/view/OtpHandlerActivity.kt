package com.inventaris.app.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class OtpHandlerActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val link = intent?.data.toString()

        if (auth.isSignInWithEmailLink(link)) {
            val savedEmail = getSharedPreferences("otp", MODE_PRIVATE)
                .getString("email", null)

            if (savedEmail == null) {
                Toast.makeText(this, "Email tidak ditemukan, ulangi login OTP.", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, LoginEmailOtpActivity::class.java))
                finish()
                return
            }

            auth.signInWithEmailLink(savedEmail, link)
                .addOnSuccessListener {
                    Toast.makeText(this, "Login OTP Email berhasil!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, ItemListActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "OTP Email gagal: ${it.message}", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginEmailOtpActivity::class.java))
                    finish()
                }

        } else {
            // kalau dibuka tanpa link OTP
            startActivity(Intent(this, LoginEmailOtpActivity::class.java))
            finish()
        }
    }
}
