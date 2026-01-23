package com.example.final_project

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.final_project.cardstack.CardStackAdapter
import com.example.final_project.cardstack.User
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.yuyakaido.android.cardstackview.*

class MatchingFragment : Fragment(), CardStackListener {

    private lateinit var cardStackView: CardStackView
    private lateinit var incompleteProfileLayout: View
    private lateinit var noResultsLayout: View
    private lateinit var progressBar: ProgressBar
    
    private lateinit var manager: CardStackLayoutManager
    private lateinit var adapter: CardStackAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var cardItems = mutableListOf<User>()
    private var swipedIds = mutableSetOf<String>()
    private var userRole: String = ""
    private var filterCriteria = mutableMapOf<String, Any>()
    
    private var filterButton: ImageButton? = null
    private var swipesListener: ListenerRegistration? = null
    private var cardsListener: ListenerRegistration? = null

    private var rawEmployees = mutableListOf<Employee>()
    private var rawJobs = mutableListOf<Job>()

    // 定義學歷權重，數值越大代表學歷越高
    private val educationWeights = mapOf(
        "博士" to 7,
        "碩士" to 6,
        "學士" to 5,
        "副學士" to 4,
        "專科" to 4,
        "高中職" to 3,
        "國中" to 2,
        "國小" to 1,
        "不限學位" to 0
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_matching, container, false)
        cardStackView = view.findViewById(R.id.card_stack_view)
        incompleteProfileLayout = view.findViewById(R.id.layout_incomplete_profile)
        noResultsLayout = view.findViewById(R.id.layout_no_results)
        progressBar = view.findViewById(R.id.progress_bar_matching)
        
        setupCardStackView()
        setupActionBarFilter()
        checkProfileAndLoad()
        return view
    }

    private fun checkProfileAndLoad() {
        val currentUser = auth.currentUser ?: return
        progressBar.visibility = View.VISIBLE
        
        db.collection("users").document(currentUser.uid).get(Source.DEFAULT)
            .addOnSuccessListener { document ->
                if (view == null || !isAdded) return@addOnSuccessListener
                val role = document.getString("role") ?: ""
                userRole = role
                
                if (role == "employer") {
                    val hasName = !document.getString("companyName").isNullOrEmpty()
                    val hasDesc = !document.getString("companyDescription").isNullOrEmpty()
                    
                    document.reference.collection("jobs").get().addOnSuccessListener { jobSnaps ->
                        val hasJobs = !jobSnaps.isEmpty
                        val isComplete = hasName && hasDesc && hasJobs
                        updateUiBasedOnProfile(isComplete)
                    }
                } else {
                    val isComplete = (document.get("desiredPositions") as? List<*>)?.isNotEmpty() == true
                    updateUiBasedOnProfile(isComplete)
                }
            }.addOnFailureListener {
                progressBar.visibility = View.GONE
                incompleteProfileLayout.visibility = View.VISIBLE
            }
    }

    private fun updateUiBasedOnProfile(isComplete: Boolean) {
        progressBar.visibility = View.GONE
        if (!isComplete) {
            cardStackView.visibility = View.GONE
            incompleteProfileLayout.visibility = View.VISIBLE
            filterButton?.visibility = View.INVISIBLE
            view?.findViewById<TextView>(R.id.text_view_incomplete_hint)?.text = 
                if (userRole == "employer") "請填寫公司簡介並至少建立一個職缺後才能開始配對" 
                else "請完整填寫個人檔案後再開始配對"
        } else {
            cardStackView.visibility = View.VISIBLE
            incompleteProfileLayout.visibility = View.GONE
            filterButton?.visibility = View.VISIBLE
            startRealtimeListeners()
        }
    }

    private fun startRealtimeListeners() {
        val currentUser = auth.currentUser ?: return
        
        swipesListener?.remove()
        swipesListener = db.collection("users").document(currentUser.uid).collection("swipes")
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                swipedIds.clear()
                snapshots?.forEach { swipedIds.add(it.id) }
                applyFilterAndDisplay() 
            }

        if (userRole == "employer") {
            cardsListener?.remove()
            cardsListener = db.collection("users").whereEqualTo("role", "employee")
                .addSnapshotListener { snapshots, e ->
                    if (e != null) { progressBar.visibility = View.GONE; return@addSnapshotListener }
                    rawEmployees.clear()
                    snapshots?.forEach { doc ->
                        if (doc.id != auth.currentUser?.uid) {
                            val ageValue = doc.get("age")
                            val ageInt = when(ageValue) {
                                is Number -> ageValue.toInt()
                                is String -> ageValue.toIntOrNull() ?: 0
                                else -> 0
                            }
                            
                            val name = doc.getString("name")
                            if (!name.isNullOrEmpty()) {
                                rawEmployees.add(Employee(
                                    id = doc.id,
                                    name = name,
                                    desiredPositions = (doc.get("desiredPositions") as? List<String>) ?: emptyList(),
                                    skills = (doc.get("skills") as? List<String>) ?: emptyList(),
                                    experience = (doc.getString("experience") ?: "") + "\n" + (doc.getString("introduction") ?: ""),
                                    experienceCategory = doc.getString("experienceCategory") ?: "不限經驗",
                                    education = doc.getString("education") ?: "學歷未填",
                                    educationType = doc.getString("educationType") ?: "不限類型",
                                    photoUrl = doc.getString("photoUrl") ?: "",
                                    age = ageInt
                                ))
                            }
                        }
                    }
                    applyFilterAndDisplay()
                }
        } else {
            cardsListener?.remove()
            cardsListener = db.collectionGroup("jobs").addSnapshotListener { snapshots, e ->
                if (e != null) { progressBar.visibility = View.GONE; return@addSnapshotListener }
                
                val currentJobs = mutableListOf<Job>()
                val snapshotList = snapshots?.documents ?: emptyList()
                
                if (snapshotList.isEmpty()) {
                    rawJobs = currentJobs
                    applyFilterAndDisplay()
                    return@addSnapshotListener
                }

                var fetchedCount = 0
                snapshotList.forEach { jobDoc ->
                    val companyId = jobDoc.getString("companyId") ?: jobDoc.reference.parent.parent?.id ?: ""
                    
                    db.collection("users").document(companyId).get().addOnSuccessListener { userDoc ->
                        val cName = userDoc.getString("companyName")
                        val cDesc = userDoc.getString("companyDescription")
                        
                        if (!cName.isNullOrEmpty() && !cDesc.isNullOrEmpty()) {
                            val companyLogo = userDoc.getString("logoUrl") ?: ""
                            val jobLogo = jobDoc.getString("logoUrl") ?: ""
                            val finalLogo = if (!jobLogo.isNullOrEmpty()) jobLogo else companyLogo
                            
                            currentJobs.add(Job(
                                id = jobDoc.id,
                                title = jobDoc.getString("title") ?: "未命名的職位",
                                companyName = cName,
                                companyId = companyId,
                                companyDescription = cDesc,
                                city = jobDoc.getString("city") ?: "地區未填",
                                salary = jobDoc.getString("salary") ?: "薪資面議",
                                skills = (jobDoc.get("skills") as? List<String>) ?: emptyList(),
                                description = jobDoc.getString("description") ?: "無工作內容描述",
                                logoUrl = finalLogo
                            ))
                        }
                        
                        fetchedCount++
                        if (fetchedCount == snapshotList.size) { 
                            rawJobs = currentJobs
                            applyFilterAndDisplay() 
                        }
                    }.addOnFailureListener {
                        fetchedCount++
                        if (fetchedCount == snapshotList.size) { rawJobs = currentJobs; applyFilterAndDisplay() }
                    }
                }
            }
        }
    }

    private fun applyFilterAndDisplay() {
        if (view == null || !isAdded) return
        progressBar.visibility = View.GONE
        cardItems.clear()

        if (userRole == "employer") {
            val fRawKeywords = (filterCriteria["skills"] as? String ?: "").trim().lowercase()
            val keywords = fRawKeywords.split(Regex("[\\s,，]+")).filter { it.isNotEmpty() }
            
            val fEduType = (filterCriteria["eduType"] as? String ?: "不限類型")
            val fDegree = (filterCriteria["degree"] as? String ?: "不限學位")
            val fExp = (filterCriteria["experience"] as? String ?: "不限經驗")
            val fAgeMin = (filterCriteria["ageMin"] as? String)?.toIntOrNull() ?: 0
            val fAgeMax = (filterCriteria["ageMax"] as? String)?.toIntOrNull() ?: 0

            rawEmployees.forEach { emp ->
                if (emp.id in swipedIds || emp.name.isEmpty()) return@forEach
                
                if (keywords.isNotEmpty()) {
                    val searchContent = (emp.name + emp.skills.joinToString() + emp.desiredPositions.joinToString() + emp.experience).lowercase()
                    val isMatch = keywords.any { searchContent.contains(it) }
                    if (!isMatch) return@forEach
                }
                
                if (fEduType != "不限類型" && emp.educationType != fEduType) return@forEach
                
                // 改良後的學歷篩選邏輯：包含以上
                if (fDegree != "不限學位") {
                    val filterWeight = educationWeights[fDegree] ?: 0
                    val empWeight = educationWeights[emp.education] ?: 0
                    if (empWeight < filterWeight) return@forEach
                }

                if (fExp != "不限經驗" && emp.experienceCategory != fExp) return@forEach
                if (fAgeMin > 0 && emp.age > 0 && emp.age < fAgeMin) return@forEach
                if (fAgeMax > 0 && emp.age > 0 && emp.age > fAgeMax) return@forEach

                cardItems.add(User(
                    id = emp.id,
                    name = emp.name,
                    imageUrl = emp.photoUrl,
                    age = emp.age,
                    subtitle = "應徵：${emp.desiredPositions.take(1).joinToString()}",
                    skills = emp.skills
                ))
            }
        } else {
            val fCity = (filterCriteria["city"] as? String ?: "不限地區").replace("臺", "台")
            val fMinSalary = (filterCriteria["minSalary"] as? String)?.toIntOrNull() ?: 0
            val fRawJobKeywords = (filterCriteria["jobSkills"] as? String ?: "").trim().lowercase()
            val jobKeywords = fRawJobKeywords.split(Regex("[\\s,，]+")).filter { it.isNotEmpty() }

            rawJobs.forEach { job ->
                if (job.id in swipedIds || job.title.isEmpty()) return@forEach
                
                if (fCity != "不限地區") {
                    val jobCityNorm = job.city.replace("臺", "台")
                    if (!jobCityNorm.contains(fCity) && !fCity.contains(jobCityNorm)) return@forEach
                }
                
                val salaryInt = job.salary.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
                if (fMinSalary > 0 && salaryInt < fMinSalary) return@forEach
                
                if (jobKeywords.isNotEmpty()) {
                    val jobContent = (job.title + job.companyName + job.skills.joinToString() + job.description).lowercase()
                    val isJobMatch = jobKeywords.any { jobContent.contains(it) }
                    if (!isJobMatch) return@forEach
                }

                cardItems.add(User(
                    id = job.id,
                    name = job.companyName,
                    imageUrl = job.logoUrl,
                    age = 0,
                    subtitle = "${job.title} | ${job.city}",
                    skills = job.skills
                ))
            }
        }

        if (cardItems.isEmpty()) {
            cardStackView.visibility = View.GONE
            noResultsLayout.visibility = View.VISIBLE
        } else {
            cardStackView.visibility = View.VISIBLE
            noResultsLayout.visibility = View.GONE
            adapter.setUsers(cardItems)
        }
    }

    private fun showDetailDialog(user: User) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_job_detail, null)
        val titleTextView = dialogView.findViewById<TextView>(R.id.text_view_detail_title)
        val contentTextView = dialogView.findViewById<TextView>(R.id.text_view_detail_content)

        if (userRole == "employer") {
            val emp = rawEmployees.find { it.id == user.id }
            if (emp != null) {
                titleTextView.text = emp.name
                val ageText = if (emp.age > 0) "${emp.age} 歲" else "未提供年齡"
                contentTextView.text = "【基本資料】\n" +
                        "應徵職位：${emp.desiredPositions.joinToString(", ")}\n" +
                        "年齡：$ageText\n\n" +
                        "【學歷與經驗】\n" +
                        "學歷：${emp.educationType} ${emp.education}\n" +
                        "經驗：${emp.experienceCategory}\n" +
                        "詳細經歷：\n${emp.experience}\n\n" +
                        "【專業技能】\n" +
                        "${emp.skills.joinToString(", ")}"
            }
        } else {
            val job = rawJobs.find { it.id == user.id }
            if (job != null) {
                titleTextView.text = job.title
                contentTextView.text = "【公司資訊】\n" +
                        "公司名稱：${job.companyName}\n" +
                        "公司簡介：\n${job.companyDescription}\n\n" +
                        "【職位內容】\n" +
                        "工作地點：${job.city}\n" +
                        "薪資待遇：${job.salary}\n" +
                        "內容描述：\n${job.description}\n\n" +
                        "【要求技能】\n" +
                        "${job.skills.joinToString(", ")}"
            }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setPositiveButton("關閉", null)
            .show()
    }

    private fun setupActionBarFilter() {
        filterButton = activity?.findViewById(R.id.action_bar_filter_button)
        filterButton?.setOnClickListener { showFilterDialog() }
    }

    private fun showFilterDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_filter, null)
        val employeeLayout = dialogView.findViewById<LinearLayout>(R.id.layout_filter_employee)
        val employerLayout = dialogView.findViewById<LinearLayout>(R.id.layout_filter_employer)

        if (userRole == "employer") {
            employeeLayout.visibility = View.GONE
            employerLayout.visibility = View.VISIBLE
            dialogView.findViewById<EditText>(R.id.edit_text_filter_skills_employee).apply {
                setText(filterCriteria["skills"] as? String ?: "")
            }
            
            val degreeSpinner = dialogView.findViewById<Spinner>(R.id.spinner_filter_degree)
            val expSpinner = dialogView.findViewById<Spinner>(R.id.spinner_filter_experience)
            val eduTypeSpinner = dialogView.findViewById<Spinner>(R.id.spinner_filter_edu_type)
            
            val degreeArray = resources.getStringArray(R.array.degree_array)
            val expArray = resources.getStringArray(R.array.experience_array)
            val eduTypeArray = resources.getStringArray(R.array.education_type_array)
            
            degreeSpinner.setSelection(degreeArray.indexOf(filterCriteria["degree"] as? String ?: "不限學位").coerceAtLeast(0))
            expSpinner.setSelection(expArray.indexOf(filterCriteria["experience"] as? String ?: "不限經驗").coerceAtLeast(0))
            eduTypeSpinner.setSelection(eduTypeArray.indexOf(filterCriteria["eduType"] as? String ?: "不限類型").coerceAtLeast(0))
            
            dialogView.findViewById<EditText>(R.id.edit_text_filter_age_min).setText(filterCriteria["ageMin"] as? String ?: "")
            dialogView.findViewById<EditText>(R.id.edit_text_filter_age_max).setText(filterCriteria["ageMax"] as? String ?: "")
            
        } else {
            employeeLayout.visibility = View.VISIBLE
            employerLayout.visibility = View.GONE
            dialogView.findViewById<EditText>(R.id.edit_text_filter_salary).setText(filterCriteria["minSalary"] as? String ?: "")
            dialogView.findViewById<EditText>(R.id.edit_text_filter_skills_job).setText(filterCriteria["jobSkills"] as? String ?: "")
            
            val citySpinner = dialogView.findViewById<Spinner>(R.id.spinner_filter_city)
            val cityArray = resources.getStringArray(R.array.cities_array)
            val lastCity = filterCriteria["city"] as? String ?: "不限地區"
            citySpinner.setSelection(cityArray.indexOf(lastCity).coerceAtLeast(0))
        }

        MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setPositiveButton("套用") { _, _ ->
                if (userRole == "employer") {
                    filterCriteria["skills"] = dialogView.findViewById<EditText>(R.id.edit_text_filter_skills_employee).text.toString()
                    filterCriteria["degree"] = dialogView.findViewById<Spinner>(R.id.spinner_filter_degree).selectedItem.toString()
                    filterCriteria["experience"] = dialogView.findViewById<Spinner>(R.id.spinner_filter_experience).selectedItem.toString()
                    filterCriteria["eduType"] = dialogView.findViewById<Spinner>(R.id.spinner_filter_edu_type).selectedItem.toString()
                    filterCriteria["ageMin"] = dialogView.findViewById<EditText>(R.id.edit_text_filter_age_min).text.toString()
                    filterCriteria["ageMax"] = dialogView.findViewById<EditText>(R.id.edit_text_filter_age_max).text.toString()
                } else {
                    filterCriteria["city"] = dialogView.findViewById<Spinner>(R.id.spinner_filter_city).selectedItem.toString()
                    filterCriteria["minSalary"] = dialogView.findViewById<EditText>(R.id.edit_text_filter_salary).text.toString()
                    filterCriteria["jobSkills"] = dialogView.findViewById<EditText>(R.id.edit_text_filter_skills_job).text.toString()
                }
                applyFilterAndDisplay()
            }
            .setNegativeButton("清除全部") { _, _ ->
                filterCriteria.clear()
                applyFilterAndDisplay()
            }
            .show()
    }

    override fun onCardSwiped(direction: Direction?) {
        val position = manager.topPosition - 1
        if (position < 0 || position >= cardItems.size) return
        val swipedItem = cardItems[position]
        val myUid = auth.currentUser?.uid ?: return
        recordSwipe(myUid, swipedItem.id)
        if (direction == Direction.Right) {
            val targetUid = if (userRole == "employer") swipedItem.id else {
                rawJobs.find { it.id == swipedItem.id }?.companyId ?: ""
            }
            val jobId = if (userRole == "employee") swipedItem.id else null
            
            val likeData = mutableMapOf<String, Any>(
                "fromUserId" to myUid,
                "timestamp" to System.currentTimeMillis()
            )
            if (jobId != null) {
                likeData["jobId"] = jobId
            }

            if (targetUid.isNotEmpty()) {
                db.collection("users").document(targetUid).collection("likes").document(myUid)
                    .set(likeData, SetOptions.merge())
                    .addOnSuccessListener { checkMatch(myUid, targetUid, swipedItem.name, jobId) }
            }
        }
    }

    private fun checkMatch(myUid: String, targetUid: String, targetName: String, currentJobId: String?) {
        db.collection("users").document(myUid).collection("likes").document(targetUid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val employerUid = if (userRole == "employer") myUid else targetUid
                    val employeeUid = if (userRole == "employee") myUid else targetUid
                    val matchedJobId = if (userRole == "employer") doc.getString("jobId") else currentJobId
                    createChatRoom(employerUid, employeeUid, matchedJobId)
                    showMatchDialog(targetName)
                }
            }
    }

    private fun showMatchDialog(targetName: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("🎉 配對成功！")
            .setMessage("您與 $targetName 互相感興趣，現在就去聊天室進一步洽談吧！")
            .setPositiveButton("太棒了", null)
            .show()
    }

    private fun createChatRoom(employerUid: String, employeeUid: String, jobId: String?) {
        val roomId = if (employerUid < employeeUid) "${employerUid}_${employeeUid}" else "${employeeUid}_${employerUid}"
        val roomData = mapOf(
            "members" to listOf(employerUid, employeeUid),
            "lastMessage" to "配對成功！",
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("chats").document(roomId).set(roomData, SetOptions.merge())
            .addOnSuccessListener {
                sendEmployeeInfoMessage(roomId, employeeUid, employerUid, jobId)
            }
    }

    private fun sendEmployeeInfoMessage(roomId: String, employeeUid: String, employerUid: String, jobId: String?) {
        db.collection("users").document(employeeUid).get().addOnSuccessListener { empDoc ->
            if (!empDoc.exists()) return@addOnSuccessListener
            
            val name = empDoc.getString("name") ?: "求職者"
            val edu = (empDoc.getString("educationType") ?: "") + " " + (empDoc.getString("education") ?: "")
            val exp = empDoc.getString("experienceCategory") ?: "未填寫"
            val skills = (empDoc.get("skills") as? List<String>)?.joinToString(", ") ?: "未填寫"

            val localJob = rawJobs.find { it.id == jobId }
            if (localJob != null) {
                val message = buildResumeMessage(name, localJob.title, edu, exp, skills)
                postAutoMessage(roomId, employeeUid, employerUid, message)
            } else if (jobId != null) {
                db.collection("users").document(employerUid).collection("jobs").document(jobId).get()
                    .addOnSuccessListener { jobDoc ->
                        val jobTitle = jobDoc.getString("title") ?: "相關職缺"
                        val message = buildResumeMessage(name, jobTitle, edu, exp, skills)
                        postAutoMessage(roomId, employeeUid, employerUid, message)
                    }
                    .addOnFailureListener {
                        val message = buildResumeMessage(name, "相關職缺", edu, exp, skills)
                        postAutoMessage(roomId, employeeUid, employerUid, message)
                    }
            } else {
                val message = buildResumeMessage(name, "貴公司的職缺", edu, exp, skills)
                postAutoMessage(roomId, employeeUid, employerUid, message)
            }
        }
    }

    private fun buildResumeMessage(name: String, jobTitle: String, edu: String, exp: String, skills: String): String {
        return "【系統自動發送 - 簡歷摘要】\n您好！我對貴公司的「$jobTitle」職缺很感興趣，這是我的簡單介紹：\n\n" +
                "👤 姓名：$name\n" +
                "🎓 學歷：$edu\n" +
                "💼 經驗：$exp\n" +
                "🛠 專長：$skills\n\n" +
                "期待能有進一步面談的機會，謝謝！"
    }

    private fun postAutoMessage(roomId: String, employeeUid: String, employerUid: String, message: String) {
        val messageData = mapOf(
            "senderId" to employeeUid,
            "text" to message,
            "timestamp" to System.currentTimeMillis()
        )
        
        db.collection("chats").document(roomId).collection("messages").add(messageData)
        db.collection("chats").document(roomId).update(
            "lastMessage", "已送出簡歷摘要",
            "lastSenderId", employeeUid,
            "timestamp", System.currentTimeMillis()
        )
        db.collection("users").document(employerUid).update("hasNewMessage", true)
    }

    private fun recordSwipe(myUid: String, targetId: String) {
        db.collection("users").document(myUid).collection("swipes").document(targetId).set(mapOf("swiped" to true), SetOptions.merge())
        swipedIds.add(targetId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        swipesListener?.remove()
        cardsListener?.remove()
        filterButton?.visibility = View.INVISIBLE
    }

    private fun setupCardStackView() {
        manager = CardStackLayoutManager(requireContext(), this)
        manager.setStackFrom(StackFrom.None)
        manager.setDirections(Direction.HORIZONTAL)
        manager.setCanScrollVertical(false)
        manager.setSwipeableMethod(SwipeableMethod.AutomaticAndManual)
        manager.setOverlayInterpolator(LinearInterpolator())
        adapter = CardStackAdapter(cardItems) { user -> showDetailDialog(user) }
        cardStackView.layoutManager = manager
        cardStackView.adapter = adapter
    }

    override fun onCardDragging(direction: Direction?, ratio: Float) {}
    override fun onCardRewound() {}
    override fun onCardCanceled() {}
    override fun onCardAppeared(view: View?, position: Int) {}
    override fun onCardDisappeared(view: View?, position: Int) {}
}
