package com.example.final_project

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream
import java.util.*

class ProfileFragment : Fragment() {

    companion object {
        private const val ARG_USER_TYPE = "user_type"
        private const val TAG = "ProfileFragment"
        fun newInstance(userType: String) = ProfileFragment().apply {
            arguments = Bundle().apply { putString(ARG_USER_TYPE, userType) }
        }
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var userDocRef: DocumentReference

    private lateinit var imageViewProfile: ImageView
    private lateinit var imageViewCompanyLogo: ImageView
    private lateinit var employeeProfileSection: View
    private lateinit var employerProfileSection: View
    private lateinit var skillsChipGroup: ChipGroup
    private lateinit var positionsChipGroup: ChipGroup
    private lateinit var addSkillButton: Button
    private lateinit var addPositionButton: Button
    private lateinit var buttonUploadPhoto: Button
    private lateinit var buttonUploadLogo: Button
    private lateinit var saveButton: Button
    
    private lateinit var spinnerDegree: Spinner
    private lateinit var spinnerExperience: Spinner
    private lateinit var spinnerEducationType: Spinner
    private lateinit var spinnerCity: Spinner

    private lateinit var jobsRecyclerView: RecyclerView
    private lateinit var createJobButton: Button
    private lateinit var jobListAdapter: JobListAdapter
    private val jobList = mutableListOf<Job>()

    private var imageUri: Uri? = null
    private val pickImage = 100

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)
        
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        
        val currentUser = auth.currentUser
        if (currentUser == null) return view
        userDocRef = db.collection("users").document(currentUser.uid)

        initViews(view)
        setupListeners(view)

        return view
    }

    private fun initViews(view: View) {
        imageViewProfile = view.findViewById(R.id.image_view_profile)
        imageViewCompanyLogo = view.findViewById(R.id.image_view_company_logo)
        employeeProfileSection = view.findViewById(R.id.employee_profile_section)
        employerProfileSection = view.findViewById(R.id.employer_profile_section)
        skillsChipGroup = view.findViewById(R.id.chip_group_skills)
        positionsChipGroup = view.findViewById(R.id.chip_group_positions)
        addSkillButton = view.findViewById(R.id.button_add_skill)
        addPositionButton = view.findViewById(R.id.button_add_position)
        buttonUploadPhoto = view.findViewById(R.id.button_upload_photo)
        buttonUploadLogo = view.findViewById(R.id.button_upload_logo)
        saveButton = view.findViewById(R.id.button_save)
        
        spinnerDegree = view.findViewById(R.id.spinner_degree)
        spinnerExperience = view.findViewById(R.id.spinner_experience)
        spinnerEducationType = view.findViewById(R.id.spinner_education_type)
        spinnerCity = view.findViewById(R.id.spinner_city)

        jobsRecyclerView = view.findViewById(R.id.recycler_view_jobs)
        createJobButton = view.findViewById(R.id.button_create_job)
    }

    private fun setupListeners(view: View) {
        userDocRef.get().addOnSuccessListener { document ->
            if (view == null || !isAdded) return@addOnSuccessListener
            val roleInDb = document.getString("role")
            val userTypeArg = arguments?.getString(ARG_USER_TYPE)
            val finalRole = roleInDb ?: userTypeArg

            if (finalRole == "employer") {
                employeeProfileSection.visibility = View.GONE
                employerProfileSection.visibility = View.VISIBLE
                setupEmployerProfile(view)
                loadEmployerProfile(userDocRef)
            } else {
                employeeProfileSection.visibility = View.VISIBLE
                employerProfileSection.visibility = View.GONE
                loadEmployeeProfile(userDocRef)
            }
        }

        addSkillButton.setOnClickListener { showAddChipDialog(skillsChipGroup, "新增專長") }
        addPositionButton.setOnClickListener { showAddChipDialog(positionsChipGroup, "新增應徵職位") }
        buttonUploadPhoto.setOnClickListener { openGallery() }
        buttonUploadLogo.setOnClickListener { openGallery() }

        saveButton.setOnClickListener {
            saveUserProfile()
        }
    }

    private fun openGallery() {
        val gallery = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
        startActivityForResult(gallery, pickImage)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == pickImage) {
            imageUri = data?.data
            if (imageUri != null) {
                val currentUser = auth.currentUser ?: return
                db.collection("users").document(currentUser.uid).get().addOnSuccessListener { doc ->
                    if (view == null || !isAdded) return@addOnSuccessListener
                    val role = doc.getString("role")
                    if (role == "employer") {
                        imageViewCompanyLogo.setImageURI(imageUri)
                    } else {
                        imageViewProfile.setImageURI(imageUri)
                    }
                }
            }
        }
    }

    private fun showAddChipDialog(chipGroup: ChipGroup, title: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_skill, null)
        val skillEditText = dialogView.findViewById<TextInputEditText>(R.id.edit_text_skill)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("新增") { dialog, _ ->
                val text = skillEditText.text.toString().trim()
                if (text.isNotEmpty()) {
                    addChipToGroup(text, chipGroup)
                }
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun addChipToGroup(text: String, chipGroup: ChipGroup) {
        val chip = Chip(chipGroup.context)
        chip.text = text
        chip.isCloseIconVisible = true
        chip.setOnCloseIconClickListener { chipGroup.removeView(chip) }
        chipGroup.addView(chip)
    }

    private fun setupEmployerProfile(view: View) {
        jobListAdapter = JobListAdapter(jobList, { showJobDialog(it) }, { deleteJob(it) })
        jobsRecyclerView.layoutManager = LinearLayoutManager(view.context)
        jobsRecyclerView.adapter = jobListAdapter
        createJobButton.setOnClickListener { showJobDialog(null) }
    }

    private fun showJobDialog(job: Job?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_create_job, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.edit_text_job_title)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.edit_text_job_description)
        val salaryEditText = dialogView.findViewById<EditText>(R.id.edit_text_salary)
        val citySpinner = dialogView.findViewById<Spinner>(R.id.spinner_job_city)
        val skillsChipGroup = dialogView.findViewById<ChipGroup>(R.id.chip_group_job_skills)
        val benefitsChipGroup = dialogView.findViewById<ChipGroup>(R.id.chip_group_job_benefits)
        val addSkillButton = dialogView.findViewById<Button>(R.id.button_add_job_skill)
        val addBenefitButton = dialogView.findViewById<Button>(R.id.button_add_job_benefit)

        addSkillButton.setOnClickListener { showAddChipDialog(skillsChipGroup, "新增技能") }
        addBenefitButton.setOnClickListener { showAddChipDialog(benefitsChipGroup, "新增福利") }

        job?.let {
            titleEditText.setText(it.title)
            descriptionEditText.setText(it.description)
            salaryEditText.setText(it.salary)
            val cities = resources.getStringArray(R.array.cities_array)
            val cityIndex = cities.indexOf(it.city)
            if (cityIndex >= 0) citySpinner.setSelection(cityIndex)
            it.skills.forEach { skill -> addChipToGroup(skill, skillsChipGroup) }
            it.benefits.forEach { benefit -> addChipToGroup(benefit, benefitsChipGroup) }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (job == null) "建立新職缺" else "編輯職缺")
            .setView(dialogView)
            .setPositiveButton("儲存") { _, _ ->
                val title = titleEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()
                val salary = salaryEditText.text.toString().trim()
                val city = citySpinner.selectedItem.toString()
                val skills = (0 until skillsChipGroup.childCount).map { (skillsChipGroup.getChildAt(it) as Chip).text.toString() }
                val benefits = (0 until benefitsChipGroup.childCount).map { (benefitsChipGroup.getChildAt(it) as Chip).text.toString() }

                if (title.isNotEmpty()) {
                    val currentUserId = auth.currentUser?.uid ?: ""
                    val newJob = job?.copy(title = title, description = description, salary = salary, city = city, skills = skills, benefits = benefits) ?: Job(id = UUID.randomUUID().toString(), title = title, description = description, salary = salary, city = city, skills = skills, benefits = benefits, companyId = currentUserId, companyName = "")
                    userDocRef.collection("jobs").document(newJob.id).set(newJob).addOnSuccessListener { loadEmployerJobs(userDocRef) }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun deleteJob(job: Job) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("刪除職缺")
            .setMessage("您確定要刪除此職缺嗎？")
            .setPositiveButton("刪除") { _, _ -> userDocRef.collection("jobs").document(job.id).delete().addOnSuccessListener { loadEmployerJobs(userDocRef) } }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun loadEmployeeProfile(userDocRef: DocumentReference) {
        userDocRef.get().addOnSuccessListener { document ->
            if (view == null || !isAdded || document == null || !document.exists()) return@addOnSuccessListener
            
            view?.findViewById<EditText>(R.id.edit_text_name)?.setText(document.getString("name"))
            view?.findViewById<EditText>(R.id.edit_text_age)?.setText(document.getString("age"))
            view?.findViewById<EditText>(R.id.edit_text_personality)?.setText(document.getString("personality"))
            view?.findViewById<EditText>(R.id.edit_text_introduction)?.setText(document.getString("introduction"))
            view?.findViewById<EditText>(R.id.edit_text_school)?.setText(document.getString("school"))
            
            val city = document.getString("city")
            if (city != null) {
                val cities = resources.getStringArray(R.array.cities_array)
                val cityIndex = cities.indexOf(city)
                if (cityIndex >= 0) spinnerCity.setSelection(cityIndex)
            }
            
            val educationType = document.getString("educationType")
            if (educationType != null) {
                val eduTypes = resources.getStringArray(R.array.education_type_array)
                val eduIndex = eduTypes.indexOf(educationType)
                if (eduIndex >= 0) spinnerEducationType.setSelection(eduIndex)
            }

            val degree = document.getString("education")
            if (degree != null) {
                val degrees = resources.getStringArray(R.array.degree_array)
                val degreeIndex = degrees.indexOf(degree)
                if (degreeIndex >= 0) spinnerDegree.setSelection(degreeIndex)
            }
            
            val expCategory = document.getString("experienceCategory")
            if (expCategory != null) {
                val experiences = resources.getStringArray(R.array.experience_array)
                val expIndex = experiences.indexOf(expCategory)
                if (expIndex >= 0) spinnerExperience.setSelection(expIndex)
            }
            
            view?.findViewById<EditText>(R.id.edit_text_experience)?.setText(document.getString("experience"))

            skillsChipGroup.removeAllViews()
            (document.get("skills") as? List<String>)?.forEach { addChipToGroup(it, skillsChipGroup) }

            positionsChipGroup.removeAllViews()
            (document.get("desiredPositions") as? List<String>)?.forEach { addChipToGroup(it, positionsChipGroup) }
            
            val photoUrl = document.getString("photoUrl")
            if (!photoUrl.isNullOrEmpty()) {
                loadBase64Image(photoUrl, imageViewProfile)
            }
        }
    }

    private fun loadEmployerProfile(userDocRef: DocumentReference) {
        userDocRef.get().addOnSuccessListener { document ->
            if (view == null || !isAdded || document == null || !document.exists()) return@addOnSuccessListener
            view?.findViewById<EditText>(R.id.edit_text_company_name)?.setText(document.getString("companyName"))
            view?.findViewById<EditText>(R.id.edit_text_industry)?.setText(document.getString("industry"))
            view?.findViewById<EditText>(R.id.edit_text_company_description)?.setText(document.getString("companyDescription"))
            val logoUrl = document.getString("logoUrl")
            if (!logoUrl.isNullOrEmpty()) loadBase64Image(logoUrl, imageViewCompanyLogo)
        }
        loadEmployerJobs(userDocRef)
    }

    private fun loadBase64Image(base64Str: String, imageView: ImageView) {
        try {
            val decodedString = Base64.decode(base64Str, Base64.DEFAULT)
            val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
            imageView.setImageBitmap(decodedByte)
        } catch (e: Exception) {
            Glide.with(this).load(base64Str).placeholder(R.drawable.ic_launcher_foreground).into(imageView)
        }
    }

    private fun loadEmployerJobs(userDocRef: DocumentReference) {
        userDocRef.collection("jobs").get().addOnSuccessListener { documents ->
            if (view == null || !isAdded) return@addOnSuccessListener
            jobList.clear()
            for (document in documents) {
                val job = document.toObject(Job::class.java)
                if (job != null) {
                    job.id = document.id
                    jobList.add(job)
                }
            }
            jobListAdapter.notifyDataSetChanged()
        }
    }

    private fun saveUserProfile() {
        if (imageUri != null) {
            val base64Image = uriToBase64(imageUri!!)
            saveProfileData(base64Image)
        } else {
            saveProfileData(null)
        }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            val ratio = originalBitmap.height.toFloat() / originalBitmap.width.toFloat()
            val targetWidth = 800
            val targetHeight = (targetWidth * ratio).toInt()
            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val bytes = outputStream.toByteArray()
            Base64.encodeToString(bytes, Base64.DEFAULT)
        } catch (e: Exception) {
            null
        }
    }

    private fun saveProfileData(imageUrl: String?) {
        val userProfile = mutableMapOf<String, Any>()
        userDocRef.get().addOnSuccessListener { doc ->
            if (view == null || !isAdded) return@addOnSuccessListener
            val role = doc.getString("role") ?: arguments?.getString(ARG_USER_TYPE) ?: "employee"
            
            if (role == "employer") {
                userProfile["role"] = "employer"
                userProfile["companyName"] = view?.findViewById<EditText>(R.id.edit_text_company_name)?.text.toString()
                userProfile["industry"] = view?.findViewById<EditText>(R.id.edit_text_industry)?.text.toString()
                userProfile["companyDescription"] = view?.findViewById<EditText>(R.id.edit_text_company_description)?.text.toString()
                if (imageUrl != null) userProfile["logoUrl"] = imageUrl
            } else {
                userProfile["role"] = "employee"
                userProfile["name"] = view?.findViewById<EditText>(R.id.edit_text_name)?.text.toString()
                userProfile["age"] = view?.findViewById<EditText>(R.id.edit_text_age)?.text.toString()
                userProfile["personality"] = view?.findViewById<EditText>(R.id.edit_text_personality)?.text.toString()
                
                val positions = (0 until positionsChipGroup.childCount).map { (positionsChipGroup.getChildAt(it) as Chip).text.toString() }
                userProfile["desiredPositions"] = positions
                
                userProfile["experienceCategory"] = spinnerExperience.selectedItem?.toString() ?: ""
                userProfile["experience"] = view?.findViewById<EditText>(R.id.edit_text_experience)?.text.toString()
                userProfile["introduction"] = view?.findViewById<EditText>(R.id.edit_text_introduction)?.text.toString()
                userProfile["school"] = view?.findViewById<EditText>(R.id.edit_text_school)?.text.toString()
                userProfile["educationType"] = spinnerEducationType.selectedItem?.toString() ?: ""
                userProfile["education"] = spinnerDegree.selectedItem?.toString() ?: ""
                userProfile["city"] = spinnerCity.selectedItem?.toString() ?: ""
                val skills = (0 until skillsChipGroup.childCount).map { (skillsChipGroup.getChildAt(it) as Chip).text.toString() }
                userProfile["skills"] = skills
                if (imageUrl != null) userProfile["photoUrl"] = imageUrl
            }

            userDocRef.set(userProfile, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener { Toast.makeText(context, "個人檔案已儲存", Toast.LENGTH_SHORT).show() }
                .addOnFailureListener { Toast.makeText(context, "儲存失敗", Toast.LENGTH_SHORT).show() }
        }
    }
}
