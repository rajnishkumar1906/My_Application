package com.rajnishkumar.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var login: Button
    private lateinit var resetPassword: Button
    private lateinit var signup : TextView
    private lateinit var auth: FirebaseAuth

    override fun onStart() {
        super.onStart()
        // Check if user is already signed in
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // Handle window insets for both system bars AND the keyboard (IME)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            
            // Apply padding for status bar at top and keyboard/nav bar at bottom
            v.setPadding(
                systemBars.left, 
                systemBars.top, 
                systemBars.right, 
                if (ime.bottom > 0) ime.bottom else systemBars.bottom
            )
            insets
        }

        email = findViewById(R.id.email)
        password = findViewById(R.id.pwd)
        login = findViewById(R.id.login)
        resetPassword = findViewById(R.id.resetPassword)
        signup = findViewById(R.id.signup)

        login.setOnClickListener {
            val emailStr = email.text.toString().trim()
            val passwordStr = password.text.toString()

            if (emailStr.isEmpty() || passwordStr.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(emailStr, passwordStr)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        signup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
            // Do not finish() if you want the user to be able to go back to login
        }

        resetPassword.setOnClickListener {
            startActivity(Intent(this, ResetPassword::class.java))
        }
    }
}