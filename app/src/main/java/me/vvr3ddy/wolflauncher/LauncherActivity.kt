package me.vvr3ddy.wolflauncher

import android.app.role.RoleManager
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.provider.Settings
import android.appwidget.AppWidgetManager
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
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
import me.vvr3ddy.wolflauncher.data.AndroidWidgetRepository
import me.vvr3ddy.wolflauncher.data.WidgetDatabase
import me.vvr3ddy.wolflauncher.data.WidgetHostManager
import me.vvr3ddy.wolflauncher.data.WidgetRepository
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherScreen
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherUiEvent
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherViewModel
import me.vvr3ddy.wolflauncher.ui.launcher.LauncherViewModelFactory
import me.vvr3ddy.wolflauncher.ui.theme.WolfLauncherTheme
import kotlinx.coroutines.launch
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

    private val widgetRepository by lazy {
        AndroidWidgetRepository(
            WidgetDatabase.getDatabase(applicationContext).widgetDao()
        )
    }

    private val widgetHostManager by lazy {
        WidgetHostManager(applicationContext)
    }

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModelFactory(
            appRepository = appRepository,
            categoryClassifier = categoryClassifier,
            usageRepository = usageRepository,
            settingsRepository = settingsRepository,
            widgetRepository = widgetRepository,
            widgetHostManager = widgetHostManager
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        requestHomeRoleIfNeeded()

        lifecycleScope.launch {
            viewModel.uiEvents.collect { event ->
                when (event) {
                    is LauncherUiEvent.ShowToast -> {
                        Toast.makeText(applicationContext, event.message, Toast.LENGTH_SHORT).show()
                    }
                    is LauncherUiEvent.ScrollToHome -> {
                        // Handled in Compose via Screen
                    }
                }
            }
        }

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
                        },
                        onPickWidget = { x, y ->
                            pickWidget(x, y)
                        },
                        onConfigureWidget = { id ->
                            startWidgetConfig(id)
                        }
                    )
                }
            }
        }

        registerScreenOffReceiver()
    }

    private fun registerScreenOffReceiver() {
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        registerReceiver(screenOffReceiver, filter)
    }

    private val screenOffReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                viewModel.clearMinimizedApps()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(screenOffReceiver)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadApps()
        viewModel.onReturnedHome()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.requestScrollToHome()
        }
    }

    override fun onStart() {
        super.onStart()
        widgetHostManager.startListening()
    }

    override fun onStop() {
        super.onStop()
        widgetHostManager.stopListening()
    }

    private fun startWidgetConfig(appWidgetId: Int) {
        val info = widgetHostManager.getAppWidgetManager().getAppWidgetInfo(appWidgetId)
        val configureActivity = info?.configure
        if (configureActivity != null) {
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = configureActivity
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            try {
                widgetConfigLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to launch configuration", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val widgetConfigLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Configuration finished
    }

    private fun pickWidget(x: Int, y: Int) {
        val appWidgetId = widgetHostManager.allocateWidgetId()
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        // Simplified: just adding a 2x2 widget at tap location for now to prove concept
        // In a real launcher, we'd start an activity for result and handle BIND permissions.
        // For this sprint, let's just use the system picker.
        widgetPickerLauncher.launch(pickIntent)
        pendingWidgetPos = x to y
    }

    private var pendingWidgetPos: Pair<Int, Int>? = null

    private val widgetPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val appWidgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
            if (appWidgetId != -1) {
                val pos = pendingWidgetPos ?: (0 to 0)
                val info = widgetHostManager.getAppWidgetManager().getAppWidgetInfo(appWidgetId)
                
                // Calculate spans based on minWidth/minHeight
                // Standard formula: span = (size + 30) / 70
                val spanX = (((info?.minWidth ?: 70) + 30) / 70).coerceIn(1, 4)
                val spanY = (((info?.minHeight ?: 70) + 30) / 70).coerceIn(1, 4)

                // Center the widget on the tap if possible
                val startX = (pos.first - (spanX / 2)).coerceIn(0, 5 - spanX)
                val startY = (pos.second - (spanY / 2)).coerceIn(0, 6 - spanY)
                
                viewModel.addWidget(appWidgetId, startX, startY, spanX, spanY)
            }
        } else {
            val appWidgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
            if (appWidgetId != -1) {
                widgetHostManager.deleteWidgetId(appWidgetId)
            }
        }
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
