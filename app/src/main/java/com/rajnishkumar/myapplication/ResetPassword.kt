package com.rajnishkumar.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class ResetPassword : AppCompatActivity() {

    private lateinit var email : EditText
    private lateinit var resetpwd : Button
    private lateinit var backToLogin : TextView
    private lateinit var auth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password)

        // Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        email = findViewById(R.id.email)
        resetpwd = findViewById(R.id.resetPassword)
        backToLogin = findViewById(R.id.backToLogin)
        auth = FirebaseAuth.getInstance()

        resetpwd.setOnClickListener {
            val emailStr = email.text.toString().trim()
            
            if(emailStr.isEmpty()){
                Toast.makeText(this, "Please enter your registered email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Log the email to verify exactly what is being sent
            Log.d("FirebaseReset", "Sending reset email to: '$emailStr'")

            auth.sendPasswordResetEmail(emailStr)
                .addOnCompleteListener { task ->
                    if(task.isSuccessful) {
                        Log.d("FirebaseReset", "Firebase accepted the request for: $emailStr")
                        Toast.makeText(this, "If '$emailStr' is registered, a link has been sent. Please check your Inbox and Spam folder.", Toast.LENGTH_LONG).show()
                        
                        // Go back to login after a short delay
                        resetpwd.postDelayed({
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        }, 3000)
                    } else {
                        Log.e("FirebaseReset", "Firebase Error: ${task.exception?.message}")
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        backToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}