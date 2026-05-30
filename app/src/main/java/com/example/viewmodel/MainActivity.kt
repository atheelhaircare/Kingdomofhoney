package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import com.example.ui.AuthNavigation
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class MainActivity : FragmentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize our central business state coordinator
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        
        // Connect the real device biometric trigger to the platform prompt
        viewModel.onTriggerBiometricPrompt = {
            showBiometricPrompt()
        }

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                // Enforce Right-to-Left (RTL) Arabic layout rendering natively on all systems
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AuthNavigation(viewModel = viewModel)
                    }
                }
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    viewModel.loginErrorMsg = "عذراً، تعذر التحقق من البصمة: $errString"
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    // Successfully authenticated via actual device biometrics
                    viewModel.resolveAndLoginBiometric()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    viewModel.loginErrorMsg = "فشلت مطابقة البصمة بالجهاز. يرجى إعادة المحاولة."
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("نظام دهانات المحيط الآمن")
            .setSubtitle("يرجى المصادقة ببصمة الإصبع أو الوجه المعتمدة")
            .setNegativeButtonText("تراجع")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}
