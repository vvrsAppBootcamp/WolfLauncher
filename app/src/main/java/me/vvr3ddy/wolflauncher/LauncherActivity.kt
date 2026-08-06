package me.vvr3ddy.wolflauncher

import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import me.vvr3ddy.wolflauncher.data.AndroidAppIconProvider
import me.vvr3ddy.wolflauncher.data.AndroidAppLauncher
import me.vvr3ddy.wolflauncher.data.AndroidAppRepository
import me.vvr3ddy.wolflauncher.data.AndroidSettingsRepository
import me.vvr3ddy.wolflauncher.data.AndroidUsageRepository
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherScreen
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherViewModel
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherViewModelFactory
import me.vvr3ddy.wolflauncher.ui.theme.WolfLauncherTheme
import kotlin.jvm.java

class LauncherActivity : ComponentActivity() {

    private val homeRoleLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            // We'll inspect the role after returning.
        }

    private val appRepository by lazy {
        AndroidAppRepository(
            applicationContext
        )
    }

    private val appIconProvider by lazy {
        AndroidAppIconProvider(
            applicationContext
        )
    }

    private val appLauncher by lazy {
        AndroidAppLauncher(
            applicationContext
        )
    }

    private val categoryClassifier by lazy {
        AppCategoryClassifier()
    }

    private val usageRepository by lazy {
        AndroidUsageRepository(
            applicationContext
        )
    }

    private val settingsRepository by lazy {
        AndroidSettingsRepository(
            applicationContext
        )
    }

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModelFactory(
            appRepository = appRepository,
            categoryClassifier = categoryClassifier,
            usageRepository = usageRepository,
            settingsRepository = settingsRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        requestHomeRoleIfNeeded()
        setContent {
            WolfLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    LauncherScreen(
                        viewModel = viewModel,
                        iconProvider = appIconProvider,
                        appLauncher = appLauncher,
                        onEnableUsageAccess = {
                            openUsageAccessSettings()
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadApps()
    }

    private fun openUsageAccessSettings() {
        startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        )
    }

    private fun requestHomeRoleIfNeeded() {
        val roleManager =
            getSystemService(RoleManager::class.java)

        if (
            roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        ) {
            homeRoleLauncher.launch(
                roleManager.createRequestRoleIntent(
                    RoleManager.ROLE_HOME
                )
            )
        }
    }
}
