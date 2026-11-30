package com.example.maeh1

import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.maeh1.ui.*


object Routes {
    const val HOME = "home"
    const val RECORD_PAYMENT = "record_payment"
}
@Composable
fun MidlandsApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        composable(Screen.Login.route) {
            LoginScreen(navController)
        }

        composable(Screen.Signup.route) {
            SignupScreen(navController)
        }


        composable(Screen.Bursary.route) {
            BursaryScreen(navController)
        }

        composable(Screen.FeeStructure.route) {
            FeeStructureScreen(navController)
        }

        composable(Screen.Results.route) {
            ResultsScreen(navController)
        }

        composable(Screen.Admission.route) {
            AdmissionScreen(navController)
        }
        composable(Screen.Profile.route) {
            StudentProfileScreen(navController)
        }
        composable(Screen.Announcements.route) {
            AnnouncementsScreen(navController)
        }

        composable(Screen.Assignments.route) {
            AssignmentsScreen(navController)
        }

        composable(Screen.Timetable.route) {
            TimetableScreen(navController)
        }
        composable(Screen.StudentDashboard.route) {
            StudentDashboardScreen(navController)
        }

        composable(Screen.TeacherDashboard.route) {
            TeacherDashboardScreen(navController)
        }
        composable(Screen.TeacherStudents.route) {
            TeacherStudentsScreen(navController)
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(navController)
        }
        composable(Screen.AssignTeacher.route) {
            AssignTeacherScreen(navController)
        }

        composable(Screen.ManageStudents.route) {
            ManageStudentsScreen(navController)
        }

        composable(Screen.ManageTeachers.route) {
            ManageTeachersScreen(navController)
        }

        composable(Screen.ManageParents.route) {
            ManageParentsScreen(navController)
        }

        composable(Screen.ManageAnnouncements.route) {
            ManageAnnouncementsScreen(navController)
        }

        composable(Screen.ManageAssignments.route) {
            ManageAssignmentsScreen(navController)
        }

        composable(Screen.ManageTimetable.route) {
            ManageTimetableScreen(navController)
        }

        composable(Screen.ManageResults.route) {
            ManageResultsScreen(navController)
        }

        composable(Screen.ManageFees.route) {
            ManageFeesScreen(navController)
        }

        composable(Screen.ManageAdmission.route) {
            ManageAdmissionScreen(navController)
        }

        composable(Screen.ManageBursary.route) {
            ManageBursaryScreen(navController)
        }

        composable(Screen.SchoolProfile.route) {
            SchoolProfileScreen(navController)
        }
        composable(
            route = Screen.EditStudent.route,
            arguments = listOf(
                navArgument("studentId") {
                    type = NavType.StringType
                }
            )
        ) {

            val studentId = it.arguments?.getString("studentId") ?: ""

            EditStudentScreen(
                navController = navController,
                studentId = studentId
            )

        }
        composable(Screen.AddStudent.route) {
            AddStudentScreen(navController)
        }
        composable(Screen.ManageResults.route) {
            ManageResultsScreen(navController)
        }
        composable(
            route = Screen.AddResult.route
        ) { backStackEntry ->

            val studentId =
                backStackEntry.arguments?.getString("studentId")

            if (studentId != null) {

                AddResultScreen(
                    navController = navController,
                    studentId = studentId
                )

            }

        }
        composable(Screen.StudentResults.route) {
            StudentResultsScreen(navController)
        }
        composable(Screen.Results.route) {
            ResultsScreen(navController)
        }
        composable(Screen.EditResult.route) { backStackEntry ->

            val resultId =
                backStackEntry.arguments?.getString("resultId")

            if (resultId != null) {
                EditResultScreen(
                    navController = navController,
                    resultId = resultId
                )
            }
        }
        composable(Screen.AddTeacher.route) {
            AddTeacherScreen(navController)
        }
        composable(Screen.EditTeacher.route) { backStackEntry ->

            val teacherId =
                backStackEntry.arguments?.getString("teacherId")

            if (teacherId != null) {

                EditTeacherScreen(
                    navController = navController,
                    teacherId = teacherId
                )
            }
        }
        composable(Screen.EnterResult.route) { backStackEntry ->

            val studentId =
                backStackEntry.arguments?.getString("studentId")

            if (studentId != null) {

                EnterResultScreen(
                    navController = navController,
                    studentId = studentId
                )
            }
        }
        composable(Screen.AssignTeacher.route) {
            AssignTeacherScreen(navController)
        }
        composable(
            route = Screen.TeacherManageResults.route
        ) { backStackEntry ->

            val studentId =
                backStackEntry.arguments
                    ?.getString("studentId")

            val studentName =
                backStackEntry.arguments
                    ?.getString("studentName")

            if (
                studentId != null &&
                studentName != null
            ) {

                TeacherManageResultsScreen(
                    navController = navController,
                    studentId = studentId,
                    studentName = studentName
                )
            }
        }
        composable(
            route = Screen.TeacherAttendance.route
        ) {

            TeacherAttendanceScreen(
                navController = navController
            )
        }
        composable(
            route = Screen.ParentDashboard.route
        ) {

            ParentDashboardScreen(
                navController = navController
            )
        }
        composable(
            route = Screen.ParentChild.route
        ) {

            ParentChildScreen(
                navController = navController
            )
        }
        composable(
            route = Screen.ParentResults.route
        ) {

            ParentResultsScreen(
                navController = navController
            )
        }
        composable(
            route = Screen.ParentAttendance.route
        ) {

            ParentAttendanceScreen(
                navController = navController
            )
        }
        composable(Screen.ParentAssignments.route) {

            ParentAssignmentsScreen(
                navController = navController
            )
        }
        composable(
            route = Screen.ParentAnnouncements.route
        ) {
            ParentAnnouncementsScreen(
                navController = navController
            )
        }
        composable(
            route = Screen.ManageParents.route
        ) {
            ManageParentsScreen(
                navController = navController
            )
        }
        composable(Screen.SchoolProfile.route) {
            SchoolProfileScreen(navController)
        }
            composable(Routes.RECORD_PAYMENT) {
                RecordPaymentScreen(navController)
            }
            composable(Screen.StudentFees.route) {
                StudentFeesScreen(navController)
            }
            composable(Screen.ParentFees.route) {
                ParentFeesScreen(
                    navController = navController
                )
            }
            composable(Screen.ManageAccountants.route) {
                ManageAccountantsScreen(navController)
            }
            composable(Screen.AddAccountant.route) {
                AddAccountantScreen(navController)
            }
            composable(Screen.AccountantDashboard.route) {
                AccountantDashboardScreen(navController)
            }
            composable(Screen.AccountantPayments.route) {
                AccountantPaymentsScreen(navController)
            }

            composable(Screen.AccountantFeeBalances.route) {
                AccountantFeeBalancesScreen(navController)
            }
            composable(Screen.RecordPayment.route) {
                RecordPaymentScreen(navController)
            }
        composable(Screen.ParentAttendanceNotifications.route) {
            ParentAttendanceNotificationsScreen(
                navController = navController
            )
        }
        }

    }





