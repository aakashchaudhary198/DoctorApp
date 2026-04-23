package com.example.doctorapp

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class DoctorActivity : AppCompatActivity() {

    lateinit var listView: ListView
    lateinit var list: ArrayList<HashMap<String, Any>>
    lateinit var ref: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor)

        listView = findViewById(R.id.patientList)
        list = ArrayList()

        ref = FirebaseDatabase.getInstance().getReference("Patients")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                list.clear()

                for (data in snapshot.children) {

                    val map = HashMap<String, Any>()
                    map["id"] = data.key ?: ""

                    map["name"] = data.child("name").getValue(String::class.java) ?: ""
                    map["age"] = data.child("age").getValue(String::class.java) ?: ""
                    map["gender"] = data.child("gender").getValue(String::class.java) ?: ""
                    map["weight"] = data.child("weight").getValue(String::class.java) ?: ""
                    map["condition"] = data.child("condition").getValue(String::class.java) ?: ""
                    list.add(map)
                }

                listView.adapter = MyAdapter()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    inner class MyAdapter : BaseAdapter() {

        override fun getCount(): Int = list.size

        override fun getItem(position: Int): Any = list[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {

            val view = layoutInflater.inflate(R.layout.patient_item, null)

            val info = view.findViewById<TextView>(R.id.patientInfo)
            val scoreInput = view.findViewById<EditText>(R.id.scoreInput)
            val btn = view.findViewById<Button>(R.id.assignBtn)

            val data = list[position]

            val id = data["id"].toString()
            val name = data["name"].toString()
            val age = data["age"].toString()
            val gender = data["gender"].toString()
            val weight = data["weight"].toString()
            val condition = data["condition"].toString()

            info.text = "Name: $name\nAge: $age\nGender: $gender\nWeight: $weight\nCondition: $condition"

            btn.setOnClickListener {

                val score = scoreInput.text.toString()

                if (score.isEmpty()) {
                    Toast.makeText(this@DoctorActivity, "Enter score", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                ref.child(id).child("score").setValue(score)

                Toast.makeText(this@DoctorActivity, "Score Assigned", Toast.LENGTH_SHORT).show()
            }

            return view
        }
    }
}