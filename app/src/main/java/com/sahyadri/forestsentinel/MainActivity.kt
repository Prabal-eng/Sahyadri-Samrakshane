package com.sahyadri.forestsentinel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.sahyadri.forestsentinel.di.AppContainer
import com.sahyadri.forestsentinel.ui.education.EducationScreen
import com.sahyadri.forestsentinel.ui.history.HistoryScreen
import com.sahyadri.forestsentinel.ui.history.HistoryViewModel
import com.sahyadri.forestsentinel.ui.home.HomeScreen
import com.sahyadri.forestsentinel.ui.home.HomeViewModel
import com.sahyadri.forestsentinel.ui.report.ReportScreen
import com.sahyadri.forestsentinel.ui.report.ReportViewModel
import com.sahyadri.forestsentinel.ui.status.AlertStatusScreen
import com.sahyadri.forestsentinel.ui.status.AlertStatusViewModel
import com.sahyadri.forestsentinel.ui.theme.AppTheme

class MainActivity : ComponentActivity() {

    private val container: AppContainer by lazy {
        (application as ForestSentinelApp).container
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Anonymous auth so Firebase security rules pass
        FirebaseAuth.getInstance().signInAnonymously()

        setContent {
            AppTheme {
                val nav = rememberNavController()

                NavHost(nav, startDestination = "home") {

                    composable("home") {
                        val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory(container.alertRepository))
                        HomeScreen(vm,
                            onReport = { nav.navigate("report") },
                            onHistory = { nav.navigate("history") },
                            onEducation = { nav.navigate("education") })
                    }

                    composable("report") {
                        val vm: ReportViewModel = viewModel(factory = ReportViewModel.Factory(
                            container.alertRepository, container.geminiService, container.locationRepository))
                        ReportScreen(vm,
                            onBack = { nav.popBackStack() },
                            onSubmitted = { id ->
                                nav.navigate("status/$id") { popUpTo("home") }
                            })
                    }

                    composable("history") {
                        val vm: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(container.alertRepository))
                        HistoryScreen(vm,
                            onBack = { nav.popBackStack() },
                            onAlert = { key -> nav.navigate("status/$key") })
                    }

                    composable(
                        "status/{key}",
                        arguments = listOf(navArgument("key") { type = NavType.StringType })
                    ) { back ->
                        val key = back.arguments?.getString("key") ?: ""
                        val vm: AlertStatusViewModel = viewModel(factory = AlertStatusViewModel.Factory(container.alertRepository))
                        AlertStatusScreen(vm, key, onBack = { nav.popBackStack() })
                    }

                    composable("education") {
                        EducationScreen(onBack = { nav.popBackStack() })
                    }
                }
            }
        }
    }
}
