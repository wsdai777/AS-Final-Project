package com.example.final_project

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class JobListAdapter(
    private val jobList: MutableList<Job>,
    private val onEdit: (Job) -> Unit,
    private val onDelete: (Job) -> Unit
) : RecyclerView.Adapter<JobListAdapter.JobViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_job, parent, false)
        return JobViewHolder(view, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobList[position]
        holder.bind(job)
    }

    override fun getItemCount(): Int = jobList.size

    class JobViewHolder(
        itemView: View,
        private val onEdit: (Job) -> Unit,
        private val onDelete: (Job) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.text_view_job_title)
        private val descriptionText: TextView = itemView.findViewById(R.id.text_view_job_description)
        private val salaryText: TextView = itemView.findViewById(R.id.text_view_job_salary)
        private val cityText: TextView = itemView.findViewById(R.id.text_view_job_city)
        private val skillsChipGroup: ChipGroup = itemView.findViewById(R.id.chip_group_job_skills)
        private val benefitsChipGroup: ChipGroup = itemView.findViewById(R.id.chip_group_job_benefits)
        private val editButton: Button = itemView.findViewById(R.id.button_edit_job)
        private val deleteButton: Button = itemView.findViewById(R.id.button_delete_job)

        fun bind(job: Job) {
            titleText.text = job.title
            descriptionText.text = job.description
            salaryText.text = "薪水: ${job.salary} 月薪"
            cityText.text = "地點: ${job.city}"

            skillsChipGroup.removeAllViews()
            job.skills.forEach { skill ->
                val chip = Chip(itemView.context)
                chip.text = skill
                skillsChipGroup.addView(chip)
            }

            benefitsChipGroup.removeAllViews()
            job.benefits.forEach { benefit ->
                val chip = Chip(itemView.context)
                chip.text = benefit
                benefitsChipGroup.addView(chip)
            }

            editButton.setOnClickListener { onEdit(job) }
            deleteButton.setOnClickListener { onDelete(job) }
        }
    }
}
