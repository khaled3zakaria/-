package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.TeacherMainScreen
import com.example.ui.screens.TeacherSetupWizardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TeacherViewModel
import com.example.util.configureAppCheck
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun attachBaseContext(newBase: Context) {
    val arabicLocale = Locale("ar")
    Locale.setDefault(arabicLocale)
    val config = Configuration(newBase.resources.configuration)
    config.setLocale(arabicLocale)
    config.setLayoutDirection(arabicLocale)
    super.attachBaseContext(newBase.createConfigurationContext(config))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          val teacherViewModel: TeacherViewModel = viewModel(
            factory = TeacherViewModel.Factory(application)
          )
          val settings by teacherViewModel.settings.collectAsStateWithLifecycle()
          var showWizardOverride by remember { mutableStateOf(false) }

          if (!settings.isSetupCompleted || showWizardOverride) {
            TeacherSetupWizardScreen(
              viewModel = teacherViewModel,
              onFinish = { showWizardOverride = false }
            )
          } else {
            TeacherMainScreen(
              viewModel = teacherViewModel,
              onOpenSetupWizard = { showWizardOverride = true },
              modifier = Modifier.fillMaxSize()
            )
          }
        }
      }
    }
  }
}
