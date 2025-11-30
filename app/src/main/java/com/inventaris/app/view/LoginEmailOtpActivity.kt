package com.inventaris.app.view

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.inventaris.app.R

class LoginEmailOtpActivity : AppCompatActivity() {

    private lateinit var edtEmailOtp: EditText
    private lateinit var btnKirimLinkOtp: Button
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_email_otp)

        edtEmailOtp = findViewById(R.id.edtEmailOtp)
        btnKirimLinkOtp = findViewById(R.id.btnKirimOtpEmail)

        btnKirimLinkOtp.setOnClickListener {
            val email = edtEmailOtp.text.toString().trim()

            // validasi kosong
            if (email.isEmpty()) {
                edtEmailOtp.error = "Email wajib diisi"
                return@setOnClickListener
            }

            // validasi format email
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmailOtp.error = "Format email tidak valid"
                return@setOnClickListener
            }

            sendOtpLink(email)
        }
    }

    private fun sendOtpLink(email: String) {

        // ✅ HARUS sama dengan domain Dynamic Links kamu
        // contohmu: appinventaris.page.link
        val dynamicLink = "https://appinventaris.page.link/login"

        val actionCodeSettings = ActionCodeSettings.newBuilder()
            .setUrl(dynamicLink)
            .setHandleCodeInApp(true)
            // ✅ pakai packageName biar gak salah
            .setAndroidPackageName(packageName, true, null)
            .build()

        // simpan email untuk dipakai di OtpHandlerActivity
        getSharedPreferences("otp", MODE_PRIVATE)
            .edit()
            .putString("email", email)
            .apply()

        btnKirimLinkOtp.isEnabled = false

        auth.sendSignInLinkToEmail(email, actionCodeSettings)
            .addOnSuccessListener {
                Toast.makeText(this, "Link OTP dikirim, cek email ya!", Toast.LENGTH_LONG).show()
                btnKirimLinkOtp.isEnabled = true
                edtEmailOtp.setText("")
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal kirim: ${it.message}", Toast.LENGTH_LONG).show()
                btnKirimLinkOtp.isEnabled = true
            }
    }
}
