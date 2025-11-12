package org.freedu.studentattendenceapp6

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import org.freedu.studentattendenceapp6.databinding.ActivityViewAttendenceBinding
import java.util.Calendar

class ActivityViewAttendence : AppCompatActivity() {
    private lateinit var binding: ActivityViewAttendenceBinding
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private lateinit var adapter: StudentAdapter
    private val attendanceList = mutableListOf<Student>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityViewAttendenceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = StudentAdapter(attendanceList)
        binding.rvAttendance.layoutManager = LinearLayoutManager(this)
        binding.rvAttendance.adapter = adapter

        binding.btnSelectDate.setOnClickListener {
            pickDate()
        }

    }


    private fun pickDate() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(this, { _, y, m, d ->
            val selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d)
            binding.tvSelectedDate.text = selectedDate
            loadAttendanceByDate(selectedDate)
        }, year, month, day)

        datePicker.show()
    }

    private fun loadAttendanceByDate(date: String) {
        db.collection("attendance")
            .whereEqualTo("date", date)
            .get()
            .addOnSuccessListener { result ->
                attendanceList.clear()
                var totalPresent = 0

                for (doc in result) {
                    val student = doc.toObject(Student::class.java)
                    student.id = doc.id
                    attendanceList.add(student)

                    if (student.present) totalPresent++
                }

                adapter.notifyDataSetChanged()
                val totalStudents = attendanceList.size
                binding.tvAttendanceSummary.text = "Total Present: $totalPresent / $totalStudents"

                if (attendanceList.isEmpty()) {
                    Toast.makeText(this, "No attendance found for $date", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}