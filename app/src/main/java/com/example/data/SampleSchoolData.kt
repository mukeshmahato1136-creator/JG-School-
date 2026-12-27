package com.example.data

object SampleSchoolData {
    val students = listOf(
        ClassStudent(name = "Aarav Sharma", rollNumber = "01", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11221"),
        ClassStudent(name = "Ananya Verma", rollNumber = "02", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11222"),
        ClassStudent(name = "Kabir Patel", rollNumber = "03", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11223"),
        ClassStudent(name = "Diya Singh", rollNumber = "04", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11224"),
        ClassStudent(name = "Rohan Gupta", rollNumber = "05", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11225"),
        ClassStudent(name = "Meera Nair", rollNumber = "06", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11226"),
        ClassStudent(name = "Vihaan Joshi", rollNumber = "07", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11227"),
        ClassStudent(name = "Priya Kumari", rollNumber = "08", studentClass = "Class 10", section = "A", guardianPhone = "+91 98100 11228")
    )

    fun attendance(studentName: String): List<AttendanceRecord> = listOf(
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.todayKey(), subject = "All Day", status = "PRESENT", note = "Present on morning roll call"),
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.offsetDaysKey(-1), subject = "All Day", status = "PRESENT", note = "Full attendance"),
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.offsetDaysKey(-2), subject = "Mathematics", status = "LATE", note = "Arrived 10 minutes late due to traffic"),
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.offsetDaysKey(-3), subject = "All Day", status = "PRESENT", note = ""),
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.offsetDaysKey(-4), subject = "All Day", status = "ABSENT", note = "Viral fever — leave note submitted"),
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.offsetDaysKey(-5), subject = "All Day", status = "PRESENT", note = ""),
        AttendanceRecord(studentName = studentName, rollNumber = "14", dateKey = SchoolDateUtils.offsetDaysKey(-6), subject = "Science Lab", status = "EXCUSED", note = "Inter-school quiz representation")
    )

    fun homework(): List<HomeworkItem> = listOf(
        HomeworkItem(
            title = "Quadratic Equations — Exercise 4.2",
            subject = "Mathematics",
            description = "Solve questions 1 to 10 in your fair register and underline final roots.",
            dueDateKey = SchoolDateUtils.offsetDaysKey(1),
            priority = "HIGH",
            completed = false
        ),
        HomeworkItem(
            title = "Light Reflection Ray Diagrams",
            subject = "Science",
            description = "Draw neat labeled ray diagrams for concave mirror cases in your lab manual.",
            dueDateKey = SchoolDateUtils.offsetDaysKey(2),
            priority = "MEDIUM",
            completed = false
        ),
        HomeworkItem(
            title = "Formal Letter to the Principal",
            subject = "English",
            description = "Write a 150-word formal application requesting library membership extension.",
            dueDateKey = SchoolDateUtils.todayKey(),
            priority = "HIGH",
            completed = true
        ),
        HomeworkItem(
            title = "Kabeer ke Dohe — Summary",
            subject = "Hindi",
            description = "Read chapter 7 and write meaning of any 5 dohe in simple Hindi.",
            dueDateKey = SchoolDateUtils.offsetDaysKey(3),
            priority = "LOW",
            completed = false
        ),
        HomeworkItem(
            title = "HTML Portfolio Webpage Draft",
            subject = "Computer Science",
            description = "Create a simple school profile page using headings, lists, and tables.",
            dueDateKey = SchoolDateUtils.offsetDaysKey(4),
            priority = "MEDIUM",
            completed = false
        )
    )

    fun notices(): List<NoticeItem> = listOf(
        NoticeItem(
            title = "Parent-Teacher Meeting (PTM) Schedule",
            body = "The Term 2 Parent-Teacher Meeting for Classes 6 to 12 will be held this Saturday from 09:00 AM to 01:00 PM in the main academic block. Parents are requested to bring the student diary and wear the visitor pass issued at Gate 1.",
            category = "EVENT",
            author = "Principal Office",
            dateKey = SchoolDateUtils.todayKey(),
            pinned = true,
            read = false
        ),
        NoticeItem(
            title = "Pre-Board Examination Date Sheet",
            body = "Pre-Board examinations commence next month. Morning reporting time is 08:15 AM sharp. Admit cards and complete school uniform are mandatory for all examination days.",
            category = "EXAM",
            author = "Examination Cell",
            dateKey = SchoolDateUtils.offsetDaysKey(-1),
            pinned = true,
            read = false
        ),
        NoticeItem(
            title = "Winter Vacation Holiday Circular",
            body = "JG School will remain closed for winter break from 1st January to 10th January. Classes resume on 11th January at regular winter timings (08:30 AM – 02:30 PM).",
            category = "HOLIDAY",
            author = "Administration",
            dateKey = SchoolDateUtils.offsetDaysKey(-2),
            pinned = false,
            read = true
        ),
        NoticeItem(
            title = "Annual Science Exhibition Registration",
            body = "Interested students from Classes 8–12 may submit working model proposals to their Science teacher before Friday. Top three teams will represent JG School at the district level.",
            category = "ACADEMIC",
            author = "Science Department",
            dateKey = SchoolDateUtils.offsetDaysKey(-3),
            pinned = false,
            read = true
        )
    )

    fun timetable(): List<TimetableSlot> = listOf(
        // Monday
        TimetableSlot(dayOfWeek = "MON", periodNumber = 1, subject = "Mathematics", teacherName = "Mr. R. K. Verma", startTime = "08:00 AM", endTime = "08:45 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "MON", periodNumber = 2, subject = "Science", teacherName = "Dr. Meenakshi Rao", startTime = "08:45 AM", endTime = "09:30 AM", room = "Bio Lab"),
        TimetableSlot(dayOfWeek = "MON", periodNumber = 3, subject = "English", teacherName = "Mrs. Sunita Nair", startTime = "09:45 AM", endTime = "10:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "MON", periodNumber = 4, subject = "Social Studies", teacherName = "Mr. Alok Mishra", startTime = "10:30 AM", endTime = "11:15 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "MON", periodNumber = 5, subject = "Hindi", teacherName = "Mrs. Kavita Joshi", startTime = "11:30 AM", endTime = "12:15 PM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "MON", periodNumber = 6, subject = "Computer Science", teacherName = "Mr. Arjun Menon", startTime = "12:15 PM", endTime = "01:00 PM", room = "Comp Lab 2"),
        // Tuesday
        TimetableSlot(dayOfWeek = "TUE", periodNumber = 1, subject = "Science", teacherName = "Dr. Meenakshi Rao", startTime = "08:00 AM", endTime = "08:45 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "TUE", periodNumber = 2, subject = "Mathematics", teacherName = "Mr. R. K. Verma", startTime = "08:45 AM", endTime = "09:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "TUE", periodNumber = 3, subject = "Hindi", teacherName = "Mrs. Kavita Joshi", startTime = "09:45 AM", endTime = "10:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "TUE", periodNumber = 4, subject = "English", teacherName = "Mrs. Sunita Nair", startTime = "10:30 AM", endTime = "11:15 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "TUE", periodNumber = 5, subject = "Physical Education", teacherName = "Coach Vikram Dev", startTime = "11:30 AM", endTime = "12:15 PM", room = "Ground"),
        // Wednesday
        TimetableSlot(dayOfWeek = "WED", periodNumber = 1, subject = "English", teacherName = "Mrs. Sunita Nair", startTime = "08:00 AM", endTime = "08:45 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "WED", periodNumber = 2, subject = "Social Studies", teacherName = "Mr. Alok Mishra", startTime = "08:45 AM", endTime = "09:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "WED", periodNumber = 3, subject = "Mathematics", teacherName = "Mr. R. K. Verma", startTime = "09:45 AM", endTime = "10:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "WED", periodNumber = 4, subject = "Computer Science", teacherName = "Mr. Arjun Menon", startTime = "10:30 AM", endTime = "11:15 AM", room = "Comp Lab 2"),
        // Thursday
        TimetableSlot(dayOfWeek = "THU", periodNumber = 1, subject = "Mathematics", teacherName = "Mr. R. K. Verma", startTime = "08:00 AM", endTime = "08:45 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "THU", periodNumber = 2, subject = "Science", teacherName = "Dr. Meenakshi Rao", startTime = "08:45 AM", endTime = "09:30 AM", room = "Chem Lab"),
        TimetableSlot(dayOfWeek = "THU", periodNumber = 3, subject = "Hindi", teacherName = "Mrs. Kavita Joshi", startTime = "09:45 AM", endTime = "10:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "THU", periodNumber = 4, subject = "English", teacherName = "Mrs. Sunita Nair", startTime = "10:30 AM", endTime = "11:15 AM", room = "Room 204"),
        // Friday
        TimetableSlot(dayOfWeek = "FRI", periodNumber = 1, subject = "Social Studies", teacherName = "Mr. Alok Mishra", startTime = "08:00 AM", endTime = "08:45 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "FRI", periodNumber = 2, subject = "Mathematics", teacherName = "Mr. R. K. Verma", startTime = "08:45 AM", endTime = "09:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "FRI", periodNumber = 3, subject = "Science", teacherName = "Dr. Meenakshi Rao", startTime = "09:45 AM", endTime = "10:30 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "FRI", periodNumber = 4, subject = "Computer Science", teacherName = "Mr. Arjun Menon", startTime = "10:30 AM", endTime = "11:15 AM", room = "Comp Lab 2"),
        // Saturday
        TimetableSlot(dayOfWeek = "SAT", periodNumber = 1, subject = "English", teacherName = "Mrs. Sunita Nair", startTime = "08:30 AM", endTime = "09:15 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "SAT", periodNumber = 2, subject = "Mathematics", teacherName = "Mr. R. K. Verma", startTime = "09:15 AM", endTime = "10:00 AM", room = "Room 204"),
        TimetableSlot(dayOfWeek = "SAT", periodNumber = 3, subject = "Physical Education", teacherName = "Coach Vikram Dev", startTime = "10:15 AM", endTime = "11:00 AM", room = "Ground")
    )

    fun exams(): List<ExamResult> = listOf(
        ExamResult(term = "Mid Term", subject = "Mathematics", marksObtained = 94, maxMarks = 100, grade = "A+", remark = "Outstanding problem solving"),
        ExamResult(term = "Mid Term", subject = "Science", marksObtained = 89, maxMarks = 100, grade = "A", remark = "Strong conceptual clarity"),
        ExamResult(term = "Mid Term", subject = "English", marksObtained = 86, maxMarks = 100, grade = "A", remark = "Fluent essay writing"),
        ExamResult(term = "Mid Term", subject = "Hindi", marksObtained = 82, maxMarks = 100, grade = "A", remark = "Good grammar accuracy"),
        ExamResult(term = "Mid Term", subject = "Social Studies", marksObtained = 79, maxMarks = 100, grade = "B+", remark = "Improve map labeling"),
        ExamResult(term = "Mid Term", subject = "Computer Science", marksObtained = 96, maxMarks = 100, grade = "A+", remark = "Top scorer in class"),
        ExamResult(term = "Unit Test 1", subject = "Mathematics", marksObtained = 23, maxMarks = 25, grade = "A+", remark = "Very neat work"),
        ExamResult(term = "Unit Test 1", subject = "Science", marksObtained = 21, maxMarks = 25, grade = "A", remark = "Well prepared"),
        ExamResult(term = "Unit Test 1", subject = "English", marksObtained = 22, maxMarks = 25, grade = "A", remark = "Keep it up")
    )

    fun fees(): List<FeeRecord> = listOf(
        FeeRecord(title = "Quarter 1 Tuition Fee", term = "Apr – Jun 2026", amountInr = 8500, dueDateKey = "2026-04-15", status = "PAID", receiptNo = "JG-REC-1041", paidDateKey = "2026-04-10"),
        FeeRecord(title = "Quarter 2 Tuition Fee", term = "Jul – Sep 2026", amountInr = 8500, dueDateKey = "2026-07-15", status = "PAID", receiptNo = "JG-REC-2189", paidDateKey = "2026-07-12"),
        FeeRecord(title = "Quarter 3 Tuition Fee", term = "Oct – Dec 2026", amountInr = 8500, dueDateKey = SchoolDateUtils.offsetDaysKey(5), status = "PENDING", receiptNo = "", paidDateKey = null),
        FeeRecord(title = "Annual Lab & Sports Fee", term = "Session 2026–27", amountInr = 3200, dueDateKey = SchoolDateUtils.offsetDaysKey(-3), status = "OVERDUE", receiptNo = "", paidDateKey = null)
    )

    fun leaves(): List<LeaveRequest> = listOf(
        LeaveRequest(leaveType = "SICK", fromDateKey = SchoolDateUtils.offsetDaysKey(-4), toDateKey = SchoolDateUtils.offsetDaysKey(-4), reason = "Mild viral fever and headache, advised rest by doctor.", status = "APPROVED"),
        LeaveRequest(leaveType = "FAMILY", fromDateKey = SchoolDateUtils.offsetDaysKey(6), toDateKey = SchoolDateUtils.offsetDaysKey(7), reason = "Attending cousin's wedding out of station.", status = "PENDING")
    )

    fun teachers(): List<TeacherContact> = listOf(
        TeacherContact(name = "Dr. Arvind Kulkarni", role = "Principal", subject = "Administration", department = "Leadership", phone = "+91 98200 10001", room = "Principal Office"),
        TeacherContact(name = "Mrs. Sunita Nair", role = "Class Teacher (10-A)", subject = "English", department = "Languages", phone = "+91 98200 10002", room = "Staff Room A"),
        TeacherContact(name = "Mr. R. K. Verma", role = "Senior Teacher", subject = "Mathematics", department = "Mathematics", phone = "+91 98200 10003", room = "Staff Room B"),
        TeacherContact(name = "Dr. Meenakshi Rao", role = "HOD Science", subject = "Science", department = "Science", phone = "+91 98200 10004", room = "Physics Lab"),
        TeacherContact(name = "Mr. Arjun Menon", role = "IT Coordinator", subject = "Computer Science", department = "Technology", phone = "+91 98200 10005", room = "Comp Lab 2"),
        TeacherContact(name = "Accounts & Transport Desk", role = "Helpdesk", subject = "Fees & Bus Routes", department = "Admin", phone = "+91 98200 10099", room = "Ground Floor")
    )
}
