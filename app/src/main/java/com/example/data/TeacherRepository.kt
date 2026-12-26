package com.example.data

import com.example.model.ClassSession
import com.example.model.SchoolTask
import kotlinx.coroutines.flow.Flow

class TeacherRepository(
    private val classDao: ClassDao,
    private val schoolTaskDao: SchoolTaskDao
) {
    val allClasses: Flow<List<ClassSession>> = classDao.getAllClasses()
    val allTasks: Flow<List<SchoolTask>> = schoolTaskDao.getAllTasks()
    val pendingTasks: Flow<List<SchoolTask>> = schoolTaskDao.getPendingTasks()

    fun getClassesForDay(dayOfWeek: Int): Flow<List<ClassSession>> {
        return classDao.getClassesForDay(dayOfWeek)
    }

    suspend fun getClassesForDaySync(dayOfWeek: Int): List<ClassSession> {
        return classDao.getClassesForDaySync(dayOfWeek)
    }

    suspend fun getPendingTasksSync(): List<SchoolTask> {
        return schoolTaskDao.getPendingTasksSync()
    }

    suspend fun insertClass(classSession: ClassSession): Long {
        return classDao.insertClass(classSession)
    }

    suspend fun insertClasses(classes: List<ClassSession>) {
        classDao.insertClasses(classes)
    }

    suspend fun updateClass(classSession: ClassSession) {
        classDao.updateClass(classSession)
    }

    suspend fun deleteClass(classSession: ClassSession) {
        classDao.deleteClass(classSession)
    }

    suspend fun deleteClassById(id: Long) {
        classDao.deleteClassById(id)
    }

    suspend fun clearAllClasses() {
        classDao.deleteAllClasses()
    }

    suspend fun insertTask(task: SchoolTask): Long {
        return schoolTaskDao.insertTask(task)
    }

    suspend fun updateTask(task: SchoolTask) {
        schoolTaskDao.updateTask(task)
    }

    suspend fun setTaskCompleted(id: Long, isCompleted: Boolean) {
        schoolTaskDao.setTaskCompleted(id, isCompleted)
    }

    suspend fun deleteTask(task: SchoolTask) {
        schoolTaskDao.deleteTask(task)
    }

    suspend fun deleteTaskById(id: Long) {
        schoolTaskDao.deleteTaskById(id)
    }

    suspend fun clearAllTasks() {
        schoolTaskDao.deleteAllTasks()
    }

    suspend fun seedInitialDataIfEmpty() {
        val currentClasses = classDao.getClassesForDaySync(1)
        val currentTasks = schoolTaskDao.getPendingTasksSync()

        if (currentClasses.isEmpty()) {
            val sampleClasses = listOf(
                // الأحد (Sunday - Day 1)
                ClassSession(
                    dayOfWeek = 1,
                    periodNumber = 1,
                    periodTitle = "الحصة الأولى",
                    subjectName = "الرياضيات",
                    sectionName = "الصف الثاني / أ",
                    startTime = "07:30",
                    endTime = "08:15",
                    classroom = "قاعة 204",
                    notes = "شرح درس المصفوفات، إحضار الآلة الحاسبة والواجب المنزلي",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#1E88E5"
                ),
                ClassSession(
                    dayOfWeek = 1,
                    periodNumber = 2,
                    periodTitle = "الحصة الثانية",
                    subjectName = "الرياضيات",
                    sectionName = "الصف الثاني / ب",
                    startTime = "08:20",
                    endTime = "09:05",
                    classroom = "قاعة 205",
                    notes = "حل تمارين صفحة 45 ومتابعة أوراق عمل الطلاب",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#1E88E5"
                ),
                ClassSession(
                    dayOfWeek = 1,
                    periodNumber = 4,
                    periodTitle = "الحصة الرابعة",
                    subjectName = "الفيزياء والعلوم",
                    sectionName = "الصف الثالث / ج",
                    startTime = "10:20",
                    endTime = "11:05",
                    classroom = "معمل العلوم 1",
                    notes = "تجربة قانون أوم بالمعمل، التأكد من تجهيز أدوات السلامة",
                    customReminderOffsetMinutes = 10,
                    colorHex = "#43A047"
                ),

                // الإثنين (Monday - Day 2)
                ClassSession(
                    dayOfWeek = 2,
                    periodNumber = 1,
                    periodTitle = "الحصة الأولى",
                    subjectName = "الرياضيات",
                    sectionName = "الصف الثاني / ب",
                    startTime = "07:30",
                    endTime = "08:15",
                    classroom = "قاعة 205",
                    notes = "تطبيق اختبار قصير (Quiz 1)",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#1E88E5"
                ),
                ClassSession(
                    dayOfWeek = 2,
                    periodNumber = 3,
                    periodTitle = "الحصة الثالثة",
                    subjectName = "الرياضيات المتقدمة",
                    sectionName = "الصف الثالث / أ",
                    startTime = "09:10",
                    endTime = "09:55",
                    classroom = "قاعة 301",
                    notes = "التكامل وتطبيقاته الهندسية",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#8E24AA"
                ),
                ClassSession(
                    dayOfWeek = 2,
                    periodNumber = 5,
                    periodTitle = "الحصة الخامسة",
                    subjectName = "نشاط علمي وإثرائي",
                    sectionName = "نادي الموهوبين",
                    startTime = "11:10",
                    endTime = "11:55",
                    classroom = "المكتبة المدرسية",
                    notes = "مشروع المعرض السنوي للابتكارات",
                    customReminderOffsetMinutes = 15,
                    colorHex = "#FB8C00"
                ),

                // الثلاثاء (Tuesday - Day 3)
                ClassSession(
                    dayOfWeek = 3,
                    periodNumber = 2,
                    periodTitle = "الحصة الثانية",
                    subjectName = "الرياضيات",
                    sectionName = "الصف الثاني / أ",
                    startTime = "08:20",
                    endTime = "09:05",
                    classroom = "قاعة 204",
                    notes = "توزيع درجات الشهر الأول ومناقشة الأخطاء الشائعة",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#1E88E5"
                ),
                ClassSession(
                    dayOfWeek = 3,
                    periodNumber = 4,
                    periodTitle = "الحصة الرابعة",
                    subjectName = "الفيزياء والعلوم",
                    sectionName = "الصف الثالث / ج",
                    startTime = "10:20",
                    endTime = "11:05",
                    classroom = "معمل العلوم 1",
                    notes = "تطبيقات الدوائر الكهربائية",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#43A047"
                ),

                // الأربعاء (Wednesday - Day 4)
                ClassSession(
                    dayOfWeek = 4,
                    periodNumber = 1,
                    periodTitle = "الحصة الأولى",
                    subjectName = "الرياضيات",
                    sectionName = "الصف الثاني / أ",
                    startTime = "07:30",
                    endTime = "08:15",
                    classroom = "قاعة 204",
                    notes = "مراجعة شاملة للوحدة",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#1E88E5"
                ),
                ClassSession(
                    dayOfWeek = 4,
                    periodNumber = 3,
                    periodTitle = "الحصة الثالثة",
                    subjectName = "الرياضيات المتقدمة",
                    sectionName = "الصف الثالث / أ",
                    startTime = "09:10",
                    endTime = "09:55",
                    classroom = "قاعة 301",
                    notes = "استلام أبحاث الطلاب ومشاريع الفصل",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#8E24AA"
                ),
                ClassSession(
                    dayOfWeek = 4,
                    periodNumber = 6,
                    periodTitle = "الحصة السادسة",
                    subjectName = "الرياضيات",
                    sectionName = "الصف الثاني / ب",
                    startTime = "12:00",
                    endTime = "12:45",
                    classroom = "قاعة 205",
                    notes = "تدريبات ومسابقات تفاعلية بين المجموعات",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#1E88E5"
                ),

                // الخميس (Thursday - Day 5)
                ClassSession(
                    dayOfWeek = 5,
                    periodNumber = 2,
                    periodTitle = "الحصة الثانية",
                    subjectName = "الرياضيات المتقدمة",
                    sectionName = "الصف الثالث / أ",
                    startTime = "08:20",
                    endTime = "09:05",
                    classroom = "قاعة 301",
                    notes = "اختبار أسبوعي قصير + تكريم الطلاب المتميزين",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#8E24AA"
                ),
                ClassSession(
                    dayOfWeek = 5,
                    periodNumber = 5,
                    periodTitle = "الحصة الخامسة",
                    subjectName = "الفيزياء والعلوم",
                    sectionName = "الصف الثالث / ج",
                    startTime = "11:10",
                    endTime = "11:55",
                    classroom = "معمل العلوم 1",
                    notes = "كتابة تقرير التجربة المعملية الأسبوعية",
                    customReminderOffsetMinutes = 5,
                    colorHex = "#43A047"
                )
            )
            classDao.insertClasses(sampleClasses)
        }

        if (currentTasks.isEmpty()) {
            val sampleTasks = listOf(
                SchoolTask(
                    title = "مناوبة الفسحة المدرسية الأولى",
                    description = "الإشراف على فناء المدرسة وممرات الدور الثاني أثناء الفسحة",
                    category = "مناوبة",
                    priority = "HIGH",
                    isCompleted = false
                ),
                SchoolTask(
                    title = "تصحيح دفاتر واجبات الصف الثاني / أ",
                    description = "رصد الدرجات في كشف المتابعة اليومي",
                    category = "تصحيح",
                    priority = "MEDIUM",
                    isCompleted = false
                ),
                SchoolTask(
                    title = "اجتماع قسم الرياضيات والعلوم",
                    description = "مناقشة خطة الاختبارات النصفية وتوحيد نماذج الأسئلة",
                    category = "اجتماع",
                    priority = "HIGH",
                    isCompleted = false
                ),
                SchoolTask(
                    title = "تسليم خطة التحضير الأسبوعية للإدارة",
                    description = "رفع الخطة في نظام الإدارة المدرسية قبل نهاية دوام الخميس",
                    category = "تكليف إداري",
                    priority = "MEDIUM",
                    isCompleted = false
                )
            )
            schoolTaskDao.insertTasks(sampleTasks)
        }
    }
}
