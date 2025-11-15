package com.example.s70747_lab2_task4

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import com.example.s70747_lab2_task4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Disable button until form valid
        binding.btnCreate.isEnabled = false

        // Exposed dropdown (AutoCompleteTextView)
        val interests = resources.getStringArray(R.array.interests)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, interests)
        binding.actInterest.setAdapter(adapter)

        // Email validation (inline TextWatcher)
        binding.edtEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val email = s.toString().trim()
                binding.tilEmail.error = if (email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) null else "Invalid email format"
                checkFormValidity() // Call check on change
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Password validation and strength (inline TextWatcher)
        binding.edtPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val pass = s.toString().trim()
                binding.tilPassword.error = if (pass.length >= 6) null else "Password too short"

                // Password strength
                val strength = when {
                    pass.length < 3 -> "Weak"
                    pass.length < 6 -> "OK"
                    else -> "Strong"
                }
                binding.tvPasswordStrength.text = "Strength: $strength" // Update new TextView

                checkFormValidity() // Call check on change
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 3. Dynamic hint (Newsletter switch)
        binding.switchNewsletter.setOnCheckedChangeListener { _, isChecked ->
            binding.tilEmail.hint = if (isChecked) {
                "Email for newsletter"
            } else {
                getString(R.string.label_email)
            }
        }

        // SeekBar changes preview text size (inline listener)
        binding.seekTextSize.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                val size = if (value < 10) 10 else value
                binding.tvPreview.textSize = size.toFloat()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // Button click (inline lambda) with interest validation
        binding.btnCreate.setOnClickListener {
            val email = binding.edtEmail.text?.toString()?.trim().orEmpty()
            val pass = binding.edtPassword.text?.toString()?.trim().orEmpty()
            val interest = binding.actInterest.text?.toString()?.trim().orEmpty()
            val newsletter = if (binding.switchNewsletter.isChecked) "Yes" else "No"

            // Re-validate all fields on click
            val emailOk = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
            val passOk = pass.length >= 6
            val interestOk = interest.isNotEmpty() // Check for interest

            binding.tilEmail.error = if (emailOk) null else "Invalid email format"
            binding.tilPassword.error = if (passOk) null else "Password too short"
            // Interest required error
            binding.tilInterest.error = if (interestOk) null else "Please select an interest"

            if (emailOk && passOk && interestOk) {
                binding.tvResult.text = """
                    ✅ Account Created
                    
                    Email: $email
                    Interest: $interest
                    Newsletter: $newsletter
                """.trimIndent()
                Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Helper function to check form validity and update the button state.
     */
    private fun checkFormValidity() {
        // Validation check for button state
        val email = binding.edtEmail.text.toString().trim()
        val pass = binding.edtPassword.text.toString().trim()

        val emailValid = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val passValid = pass.length >= 6

        // 2. Enable button when both email and password pass validation
        binding.btnCreate.isEnabled = emailValid && passValid
    }
}