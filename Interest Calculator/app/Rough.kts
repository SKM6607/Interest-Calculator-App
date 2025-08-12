package com.example.tp
import android.os.Bundle
import android.text.*
import android.widget.*
import androidx.activity.ComponentActivity
class MainActivity : ComponentActivity() { // Or AppCompatActivity
    // View declarations
    private lateinit var billAmountEditText: EditText
    private lateinit var tipPercentEditText: EditText
    private lateinit var tipPercentSeekBarLabel: TextView
    private lateinit var tipPercentSeekBar: SeekBar
    private lateinit var tipOptionsRadioGroup: RadioGroup
    private lateinit var calculateButton: Button
    private lateinit var tipResultTextView: TextView
    private lateinit var totalResultTextView: TextView
    // To prevent infinite loops when updating UI elements from each other
    private var isUpdatingFromSeekBar = false
    private var isUpdatingFromEditText = false
    private var isUpdatingFromRadioGroup = false
    override fun onCreate(savedInstanceState: Bundle?) { // Corrected parameter name
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Make sure this matches your XML file name
        // Initialize Views
        billAmountEditText = findViewById(R.id.billAmount)
        tipPercentEditText = findViewById(R.id.tipPercent)
        tipPercentSeekBarLabel = findViewById(R.id.SeekBarText)
        tipPercentSeekBar = findViewById(R.id.TipSeekBar)
        tipOptionsRadioGroup = findViewById(R.id.tipOptions)
        calculateButton = findViewById(R.id.calculateBtn)
        tipResultTextView = findViewById(R.id.tipResult)
        totalResultTextView = findViewById(R.id.totalResult)
        setupTipPercentageControls()
        setupCalculateButton()
        // Set initial state for the tip percent display from SeekBar
        updateSeekBarLabel(tipPercentSeekBar.progress)
        // Optionally, set initial tip in EditText from SeekBar if it's empty
        if (tipPercentEditText.text.isEmpty()) {
            // tipPercentEditText.setText(tipPercentSeekBar.progress.toString()) // Keep this commented if you want EditText to be independent initially
        }
    }
    private fun updateSeekBarLabel(progress: Int) {
        tipPercentSeekBarLabel.text = "Tip Percentage (via Slider): $progress%"
    }
    private fun setupTipPercentageControls() {
        // SeekBar Listener
        tipPercentSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateSeekBarLabel(progress)
                if (fromUser && !isUpdatingFromEditText && !isUpdatingFromRadioGroup) {
                    isUpdatingFromSeekBar = true
                    tipPercentEditText.setText(progress.toString())
                    tipPercentEditText.setSelection(tipPercentEditText.text.length) // Move cursor to end
                    // Uncheck radio buttons if SeekBar is used
                    if (tipOptionsRadioGroup.checkedRadioButtonId != -1) {
                        tipOptionsRadioGroup.clearCheck()
                    }
                    isUpdatingFromSeekBar = false
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) { /* Not used for now */
            }
            override fun onStopTrackingTouch(seekBar: SeekBar?) { /* Not used for now */
            }
        })
        // EditText Listener for Tip Percentage
        tipPercentEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!isUpdatingFromSeekBar && !isUpdatingFromRadioGroup) {
                    isUpdatingFromEditText = true
                    val tipValue = s.toString().toIntOrNull()
                    if (tipValue != null) {
                        // Ensure tipValue is within SeekBar's range before setting progress
                        if (tipValue >= 0 && tipValue <= 100) {
                            tipPercentSeekBar.progress = tipValue
                        } else if (tipValue > tipPercentSeekBar.max) {
                            tipPercentSeekBar.progress =100// Cap at max
                        } else {
                            tipPercentSeekBar.progress = 0// Cap at min
                        }
                        // Uncheck radio buttons if EditText is used
                        if (tipOptionsRadioGroup.checkedRadioButtonId != -1) {
                            tipOptionsRadioGroup.clearCheck()
                        }
                    } else {
                        // Handle case where EditText is cleared or invalid - perhaps reset SeekBar?
                        // tipPercentSeekBar.progress = 0 // Or some default
                    }
                    isUpdatingFromEditText = false
                }
            }
        })
        // RadioGroup Listener
        tipOptionsRadioGroup.setOnCheckedChangeListener { group, checkedId ->
            if (!isUpdatingFromSeekBar && !isUpdatingFromEditText) {
                isUpdatingFromRadioGroup = true
                if (checkedId != -1) {
                    val selectedRadioButton = findViewById<RadioButton>(checkedId)
                    val tipFromRadioTag = selectedRadioButton?.tag?.toString()?.toDoubleOrNull()
                    if (tipFromRadioTag != null) {
                        val tipIntValue = tipFromRadioTag.toInt()
                        // Ensure tipIntValue is within SeekBar's range
                        if (tipIntValue >= 0 && tipIntValue <= 100) {
                            tipPercentSeekBar.progress = tipIntValue
                        } else if (tipIntValue > tipPercentSeekBar.max) {
                            tipPercentSeekBar.progress = 100
                        } else {
                            tipPercentSeekBar.progress = 0
                        }
                        tipPercentEditText.setText(tipIntValue.toString())
                        tipPercentEditText.setSelection(tipPercentEditText.text.length)
                    }
                }
                isUpdatingFromRadioGroup = false
            }
        }
    }
    private fun setupCalculateButton() {
        calculateButton.setOnClickListener {
            val billAmountString = billAmountEditText.text.toString()
            val billAmount = billAmountString.toDoubleOrNull()

            if (billAmount == null || billAmount <= 0) {
                showToast("Please enter a valid bill amount.")
                return@setOnClickListener
            }
            var finalTipPercentage: Double? = null
            // Determine finalTipPercentage based on current UI state
            // Priority: RadioGroup -> EditText -> SeekBar (if others are not explicitly set/valid)
            val checkedRadioButtonId = tipOptionsRadioGroup.checkedRadioButtonId
            if (checkedRadioButtonId != -1) {
                val selectedRadioButton = findViewById<RadioButton>(checkedRadioButtonId)
                finalTipPercentage = selectedRadioButton?.tag?.toString()?.toDoubleOrNull()
            }
            if (finalTipPercentage == null) { // If RadioButton not selected or tag invalid
                val tipFromEditTextString = tipPercentEditText.text.toString()
                finalTipPercentage = tipFromEditTextString.toDoubleOrNull()
            }
            if (finalTipPercentage == null) { // If EditText also not valid, fallback to SeekBar
                finalTipPercentage = tipPercentSeekBar.progress.toDouble()
            }
            if (finalTipPercentage == null || finalTipPercentage < 0) {
                // This condition should ideally not be met if above logic is sound and defaults to SeekBar
                showToast("Please enter or select a valid tip percentage.")
                return@setOnClickListener
            }
            val tipAmount = billAmount * finalTipPercentage / 100.0
            val totalAmount = billAmount + tipAmount
            // Using String.format for better localization and control over decimal places
            tipResultTextView.text = String.format("Tip: %.2f", tipAmount)
            totalResultTextView.text = String.format("Total: %.2f", totalAmount)
        }
    }
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}