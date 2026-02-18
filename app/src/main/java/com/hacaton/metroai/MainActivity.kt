package com.hacaton.metroai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hacaton.metroai.data.repository.DefectRepository
import com.hacaton.metroai.ui.main.MainScreen
import com.hacaton.metroai.ui.report.ReportScreen
import com.hacaton.metroai.ui.report.ReportViewModel
import com.hacaton.metroai.ui.theme.MetroAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DefectRepository(this).schedulePeriodicUpload()
        setContent {
            MetroAITheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "main",
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable("main") {
                            MainScreen(onReportDefect = {
                                navController.navigate("report")
                            })
                        }
                        composable("report") {
                            val viewModel: ReportViewModel = viewModel()
                            ReportScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
