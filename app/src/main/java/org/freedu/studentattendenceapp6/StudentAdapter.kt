package org.freedu.studentattendenceapp6


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import org.freedu.studentattendenceapp6.databinding.ItemStudentBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudentAdapter(
    private val studentList: List<Student>
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {


    private val db = FirebaseFirestore.getInstance()

    inner class StudentViewHolder(val binding: ItemStudentBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StudentAdapter.StudentViewHolder {
        val binding = ItemStudentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentAdapter.StudentViewHolder, position: Int) {
        val student = studentList[position]
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        holder.binding.tvName.text = student.name
        holder.binding.tvRoll.text = student.roll
        holder.binding.cbPresent.text = student.present.toString()
        holder.binding.cbPresent.setOnCheckedChangeListener { _, isChecked ->

            val updated = mapOf(
                "present" to isChecked,
                "date" to date
            )
            db.collection("attendence").document(student.id).update(updated)
        }
    }

    override fun getItemCount(): Int = studentList.size

}