package com.example.final_project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ProfileFragment : Fragment() {

    private lateinit var employeeProfileSection: LinearLayout
    private lateinit var employerProfileSection: LinearLayout
    private lateinit var jobsRecyclerView: RecyclerView
    private lateinit var createJobButton: Button
    private lateinit var saveButton: Button
    private val jobList = mutableListOf<Job>()
    private lateinit var jobListAdapter: JobListAdapter

    // Assume userType is passed as an argument
    private var userType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            userType = it.getString("userType")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        employeeProfileSection = view.findViewById(R.id.employee_profile_section)
        employerProfileSection = view.findViewById(R.id.employer_profile_section)
        jobsRecyclerView = view.findViewById(R.id.recycler_view_jobs)
        createJobButton = view.findViewById(R.id.button_create_job)
        saveButton = view.findViewById(R.id.button_save)

        val companyNameEditText = view.findViewById<EditText>(R.id.edit_text_company_name)
        val industryEditText = view.findViewById<EditText>(R.id.edit_text_industry)
        val companyDescriptionEditText = view.findViewById<EditText>(R.id.edit_text_company_description)

        // TODO: Get userType from activity/login instead of hardcoding
        val isEmployer = activity is EmployerActivity

        if (isEmployer) {
            employeeProfileSection.visibility = View.GONE
            employerProfileSection.visibility = View.VISIBLE
            setupEmployerProfile()
        } else {
            employeeProfileSection.visibility = View.VISIBLE
            employerProfileSection.visibility = View.GONE
        }

        saveButton.setOnClickListener {
            if (isEmployer) {
                val companyName = companyNameEditText.text.toString().trim()
                val industry = industryEditText.text.toString().trim()
                val companyDescription = companyDescriptionEditText.text.toString().trim()
                // TODO: Save company profile data
            }
            // TODO: Save other profile data
        }
    }

    private fun setupEmployerProfile() {
        jobListAdapter = JobListAdapter(jobList)
        jobsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        jobsRecyclerView.adapter = jobListAdapter

        createJobButton.setOnClickListener {
            showCreateJobDialog()
        }
    }

    private fun showCreateJobDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_create_job, null)
        val jobTitleEditText = dialogView.findViewById<EditText>(R.id.edit_text_job_title)
        val jobDescriptionEditText = dialogView.findViewById<EditText>(R.id.edit_text_job_description)
        val salaryEditText = dialogView.findViewById<EditText>(R.id.edit_text_salary)
        val skillsEditText = dialogView.findViewById<EditText>(R.id.edit_text_skills)

        AlertDialog.Builder(requireContext())
            .setTitle("建立新職缺")
            .setView(dialogView)
            .setPositiveButton("儲存") { dialog, _ ->
                val title = jobTitleEditText.text.toString().trim()
                val description = jobDescriptionEditText.text.toString().trim()
                val salary = salaryEditText.text.toString().trim()
                val skills = skillsEditText.text.toString().trim()
                if (title.isNotEmpty() && description.isNotEmpty()) {
                    val newJob = Job(title, description, salary, skills)
                    jobList.add(newJob)
                    jobListAdapter.notifyItemInserted(jobList.size - 1)
                }
                dialog.dismiss()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    companion object {
        fun newInstance(userType: String): ProfileFragment {
            val fragment = ProfileFragment()
            val args = Bundle()
            args.putString("userType", userType)
            fragment.arguments = args
            return fragment
        }
    }
}
