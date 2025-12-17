package com.example.final_project

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class JobListAdapter(private val jobList: List<Job>) : RecyclerView.Adapter<JobListAdapter.JobViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_job, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobList[position]
        holder.bind(job)
    }

    override fun getItemCount(): Int = jobList.size

    class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.text_view_job_title)
        private val descriptionText: TextView = itemView.findViewById(R.id.text_view_job_description)
        private val salaryText: TextView = itemView.findViewById(R.id.text_view_salary)
        private val skillsText: TextView = itemView.findViewById(R.id.text_view_skills)

        fun bind(job: Job) {
            titleText.text = job.title
            descriptionText.text = job.description
            salaryText.text = "薪水: ${job.salary}"
            skillsText.text = "所需技能: ${job.skills}"
        }
    }
}
