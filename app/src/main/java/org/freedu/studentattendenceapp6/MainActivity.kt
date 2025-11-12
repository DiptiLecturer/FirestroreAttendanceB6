package org.freedu.studentattendenceapp6

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import org.freedu.studentattendenceapp6.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val studentList = ArrayList<Student>()
    private lateinit var adapter: StudentAdapter
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = StudentAdapter(studentList)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnAddStudent.setOnClickListener {

            val name = binding.etName.text.toString()
            val roll = binding.etRoll.text.toString()

            if (name.isNotEmpty() && roll.isNotEmpty()) {
                addStudent(name, roll)
                binding.etName.text.clear()
                binding.etRoll.text.clear()
            } else {
                Toast.makeText(this, "Please enter name and roll", Toast.LENGTH_SHORT).show()
            }
            binding.btnViewAttendance.setOnClickListener {

                val intent = Intent(this, ActivityViewAttendence::class.java)
                startActivity(intent)
            }
            listenToFirestore()


        }

    }

    private fun listenToFirestore() {
        listener = db.collection("attendence").addSnapshotListener { snapshots, e ->
            if (e != null) return@addSnapshotListener
            studentList.clear()
            for (doc in snapshots!!) {
                val students = doc.toObject(Student::class.java)
                studentList.add(students)
            }
            adapter.notifyDataSetChanged()

        }
    }

    private fun addStudent(name: String, roll: String) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val docRef = db.collection("attendence").document()
        val student = Student(docRef.id, name, roll, false, date)

        docRef.set(student).addOnSuccessListener {
            Toast.makeText(this, "Student Added", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        listener?.remove()
    }
}