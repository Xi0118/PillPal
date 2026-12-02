package com.pillpal

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.pillpal.biometric.BiometricAuthenticator
import com.pillpal.data.repository.SettingsRepository
import com.pillpal.ui.PillPalApp
import com.pillpal.ui.lock.BiometricLockScreen
import com.pillpal.ui.theme.PillPalTheme
import com.pillpal.worker.ReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var biometricAuthenticator: BiometricAuthenticator

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* 结果无需额外处理 */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PillPalTheme {
                AppGate()
            }
        }

        // 启动时恢复所有有效提醒计划（Part 6）
        lifecycleScope.launch {
            reminderScheduler.rescheduleAll()
        }

        // Android 13+ 通知运行时权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /**
     * 应用门禁：开启生物识别解锁时，先验证再进入（FR14）。
     */
    @Composable
    private fun AppGate() {
        val biometricEnabled by settingsRepository.biometricEnabled.collectAsStateWithLifecycle()
        var unlocked by rememberSaveable { mutableStateOf(false) }

        // 关闭生物识别时，视为已解锁，避免误锁
        LaunchedEffect(biometricEnabled) {
            if (!biometricEnabled) unlocked = true
        }

        val shouldLock = biometricEnabled && !unlocked && biometricAuthenticator.canAuthenticate()

        if (shouldLock) {
            BiometricLockScreen(
                authenticator = biometricAuthenticator,
                activity = this@MainActivity,
                onUnlock = { unlocked = true }
            )
        } else {
            PillPalApp()
        }
    }
}
