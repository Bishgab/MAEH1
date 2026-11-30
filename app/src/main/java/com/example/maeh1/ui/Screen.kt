package com.example.maeh1.ui

sealed class Screen(val route: String) {
    object Login : Screen("login")

    object Signup : Screen("signup")

    object Dashboard : Screen("dashboard")

    object Bursary : Screen("bursary")

    object FeeStructure : Screen("fee_structure")

    object Results : Screen("results")

    object Admission : Screen("admission")

    object Profile : Screen("profile")

    object Announcements : Screen("announcements")

    object Assignments : Screen("assignments")

    object Timetable : Screen("timetable")

    object StudentDashboard : Screen("student_dashboard")

    object StudentResults : Screen("student_results")

    object TeacherDashboard : Screen("teacher_dashboard")

    object TeacherStudents : Screen("teacher_students")

    object ParentDashboard : Screen("parent_dashboard")

    object AdminDashboard : Screen("admin_dashboard")

    object AssignTeacher : Screen("assign_teacher")

    object ManageStudents : Screen("manage_students")

    object ManageTeachers : Screen("manage_teachers")

    object ManageParents : Screen("manage_parents")

    object ManageAnnouncements : Screen("manage_announcements")

    object ManageAssignments : Screen("manage_assignments")

    object ManageTimetable : Screen("manage_timetable")

    object ManageFees : Screen("manage_fees")

    object ManageAdmission : Screen("manage_admission")

    object ManageBursary : Screen("manage_bursary")

    object SchoolProfile : Screen("school_profile")

    object EditStudent : Screen("edit_student/{studentId}") {

        fun createRoute(studentId: String): String {
            return "edit_student/$studentId"
        }

    }

    object AddStudent : Screen("add_student")
    object ManageResults : Screen("manage_results")

    object EditResult : Screen("edit_result/{resultId}") {
        fun createRoute(resultId: String): String {
            return "edit_result/$resultId"
        }
    }

    object AddResult : Screen("add_result/{studentId}") {

        fun createRoute(studentId: String): String {
            return "add_result/$studentId"
        }
    }
    object AddTeacher : Screen("add_teacher")

    object EditTeacher : Screen("edit_teacher/{teacherId}") {

        fun createRoute(teacherId: String): String {
            return "edit_teacher/$teacherId"
        }
    }
    object EnterResult : Screen("enter_result/{studentId}") {

        fun createRoute(studentId: String): String {
            return "enter_result/$studentId"
        }
    }
    object TeacherManageResults :
        Screen("teacher_manage_results/{studentId}/{studentName}") {

        fun createRoute(
            studentId: String,
            studentName: String
        ): String {

            return "teacher_manage_results/$studentId/$studentName"
        }
    }
    object TeacherAttendance :
        Screen("teacher_attendance")

    object ParentChild :
        Screen("parent_child")

    object ParentResults :
        Screen("parent_results")

    object ParentAttendance :
        Screen("parent_attendance")

    object ParentAttendanceNotifications :
        Screen("parent_attendance_notifications")

    object ParentAssignments :
        Screen("parent_assignments")

    object ParentAnnouncements :
        Screen("parent_announcements")

    object StudentFees : Screen("student_fees")

    object ParentFees : Screen("parent_fees")

    object ManageAccountants : Screen("manage_accountants")

    object AddAccountant : Screen("add_accountant")

    object AccountantDashboard : Screen("accountant_dashboard")

    object RecordPayment : Screen("record_payment")

    object AccountantPayments : Screen("accountant_payments")

    object AccountantFeeBalances : Screen("accountant_fee_balances")
}