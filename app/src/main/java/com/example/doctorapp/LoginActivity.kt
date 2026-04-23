package com.example.doctorapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val registerBtn = findViewById<Button>(R.id.registerBtn)

        val radioDoctor = findViewById<RadioButton>(R.id.radioDoctor)
        val radioPatient = findViewById<RadioButton>(R.id.radioPatient)

        auth = FirebaseAuth.getInstance()

        // 🔐 LOGIN
        loginBtn.setOnClickListener {

            val emailTxt = email.text.toString().trim()
            val passTxt = password.text.toString().trim()

            if (emailTxt.isEmpty() || passTxt.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(emailTxt, passTxt)
                .addOnSuccessListener {

                    val userId = auth.currentUser!!.uid
                    val ref = FirebaseDatabase.getInstance().getReference("Users")

                    ref.child(userId).get().addOnSuccessListener { snapshot ->

                        val role = snapshot.child("role").getValue(String::class.java)

                        if (role == "doctor") {
                            startActivity(Intent(this, DoctorActivity::class.java))
                        } else if (role == "patient") {
                            startActivity(Intent(this, PatientActivity::class.java))
                        } else {
                            Toast.makeText(this, "Role not found", Toast.LENGTH_SHORT).show()
                        }

                        finish()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Login Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }

        // 🆕 REGISTER
        registerBtn.setOnClickListener {

            val emailTxt = email.text.toString().trim()
            val passTxt = password.text.toString().trim()

            if (emailTxt.isEmpty() || passTxt.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = when {
                radioDoctor.isChecked -> "doctor"
                radioPatient.isChecked -> "patient"
                else -> {
                    Toast.makeText(this, "Select Role", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            auth.createUserWithEmailAndPassword(emailTxt, passTxt)
                .addOnSuccessListener {

                    val userId = auth.currentUser!!.uid
                    val ref = FirebaseDatabase.getInstance().getReference("Users")

                    val userMap = HashMap<String, String>()
                    userMap["email"] = emailTxt
                    userMap["role"] = role

                    ref.child(userId).setValue(userMap).addOnSuccessListener {

                        Toast.makeText(this, "Register Success", Toast.LENGTH_SHORT).show()

                        if (role == "doctor") {
                            startActivity(Intent(this, DoctorActivity::class.java))
                        } else {
                            startActivity(Intent(this, PatientActivity::class.java))
                        }

                        finish()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Register Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}