package com.rajnishkumar.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

data class User(val id: String? = null, val name: String? = null, val age: Int? = null)

class FirebaseCrudActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var etName: EditText
    private lateinit var etAge: EditText
    private lateinit var tvDisplay: TextView
    private var userId: String? = "-N123456789" // Using a dummy ID for simple Update/Delete demo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_firebase_crud)

        database = FirebaseDatabase.getInstance().getReference("users")

        etName = findViewById(R.id.etName)
        etAge = findViewById(R.id.etAge)
        tvDisplay = findViewById(R.id.tvDisplay)

        findViewById<Button>(R.id.btnCreate).setOnClickListener {
            val name = etName.text.toString()
            val age = etAge.text.toString().toIntOrNull()
            if (name.isNotEmpty() && age != null) {
                val id = database.push().key ?: return@setOnClickListener
                val user = User(id, name, age)
                database.child(id).setValue(user).addOnSuccessListener {
                    userId = id
                    Toast.makeText(this, "Created!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<Button>(R.id.btnRead).setOnClickListener {
            database.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val sb = StringBuilder()
                    for (postSnapshot in snapshot.children) {
                        val user = postSnapshot.getValue(User::class.java)
                        sb.append("${user?.name} - ${user?.age}\n")
                    }
                    tvDisplay.text = sb.toString()
                }
                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@FirebaseCrudActivity, "Failed", Toast.LENGTH_SHORT).show()
                }
            })
        }

        findViewById<Button>(R.id.btnUpdate).setOnClickListener {
            val name = etName.text.toString()
            val age = etAge.text.toString().toIntOrNull()
            if (userId != null && name.isNotEmpty() && age != null) {
                val user = User(userId, name, age)
                database.child(userId!!).setValue(user)
            }
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            if (userId != null) {
                database.child(userId!!).removeValue()
            }
        }
    }
}