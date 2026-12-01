package com.osthar.keyboard.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.osthar.keyboard.databinding.ActivityOnboardingBinding
import com.osthar.keyboard.prefs.OstharPrefs

/**
 * 4-Step Onboarding Wizard:
 * 1. Welcome Osthar Keyboard
 * 2. Enable Keyboard in System Settings
 * 3. Select Osthar Keyboard as Active Input Method
 * 4. Done (with Lottie success tick)
 */
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private var step = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (OstharPrefs.onboardingDone && isKeyboardEnabled() && isKeyboardSelected()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSkip.setOnClickListener {
            OstharPrefs.setOnboardingDone(true)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnPrimaryAction.setOnClickListener {
            when (step) {
                1 -> {
                    step = 2
                    renderStep()
                }
                2 -> {
                    startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                }
                3 -> {
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                }
                4 -> {
                    OstharPrefs.setOnboardingDone(true)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
        }

        renderStep()
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) {
            if (step == 2 && isKeyboardEnabled()) {
                step = 3
            }
            if (step == 3 && isKeyboardSelected()) {
                step = 4
            }
            renderStep()
        }
    }

    private fun renderStep() {
        binding.tvStepCounter.text = "Step $step of 4"
        binding.lottieSuccess.isVisible = (step == 4)
        when (step) {
            1 -> {
                binding.tvTitle.text = "Welcome to Osthar Keyboard"
                binding.tvSubtitle.text = "Ultra-fast Sinhala (Singlish & Wijesekara), English, and 3,000+ Unicode 15.1 Emojis with zero lag."
                binding.btnPrimaryAction.text = "Get Started"
            }
            2 -> {
                binding.tvTitle.text = "Enable Osthar Keyboard"
                binding.tvSubtitle.text = "Toggle Osthar Keyboard ON in Android Language & Input Settings."
                binding.btnPrimaryAction.text = "Open Keyboard Settings"
            }
            3 -> {
                binding.tvTitle.text = "Select Osthar Keyboard"
                binding.tvSubtitle.text = "Choose Osthar Keyboard as your default input method to start typing."
                binding.btnPrimaryAction.text = "Select Keyboard"
            }
            4 -> {
                binding.tvTitle.text = "You're All Set!"
                binding.tvSubtitle.text = "Osthar Keyboard is active and ready. Customize themes, layouts, and stickers anytime."
                binding.btnPrimaryAction.text = "Open Osthar Home"
                binding.lottieSuccess.playAnimation()
            }
        }
    }

    private fun isKeyboardEnabled(): Boolean {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.enabledInputMethodList.any { it.packageName == packageName }
    }

    private fun isKeyboardSelected(): Boolean {
        val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        return current?.startsWith(packageName) == true
    }
}
