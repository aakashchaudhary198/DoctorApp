package com.example.doctorapp

import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class PatientActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient)

        val name = findViewById<EditText>(R.id.name)
        val age = findViewById<EditText>(R.id.age)
        val gender = findViewById<EditText>(R.id.gender)
        val weight = findViewById<EditText>(R.id.weight)
        val condition = findViewById<EditText>(R.id.condition)
        val saveBtn = findViewById<Button>(R.id.saveBtn)
        val resultText = findViewById<TextView>(R.id.resultText)
        val ref = FirebaseDatabase.getInstance().getReference("Patients")
        saveBtn.setOnClickListener {
            Log.d("TEST", "Save button clicked")
            Toast.makeText(this, "Button Clicked", Toast.LENGTH_SHORT).show()

            if (name.text.toString().isEmpty() ||
                age.text.toString().isEmpty() ||
                gender.text.toString().isEmpty() ||
                weight.text.toString().isEmpty() ||
                condition.text.toString().isEmpty()
            ) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val id = ref.push().key!!

            val map = HashMap<String, Any>()
            map["name"] = name.text.toString()
            map["age"] = age.text.toString()
            map["gender"] = gender.text.toString()
            map["weight"] = weight.text.toString()
            map["condition"] = condition.text.toString()
            map["score"] = 0

            ref.child(id).setValue(map)
                .addOnSuccessListener {
                    Toast.makeText(this, " Saved SUCCESS", Toast.LENGTH_LONG).show()
                    Log.d("FIREBASE", "DATA SAVED SUCCESS")
                }
                .addOnFailureListener {
                    Toast.makeText(this, " ERROR: ${it.message}", Toast.LENGTH_LONG).show()
                    Log.e("FIREBASE", "ERROR: ${it.message}")
                }
        }
    }
}