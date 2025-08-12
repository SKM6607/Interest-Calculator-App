package com.example.tp
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
class MainActivity : ComponentActivity(){
    private lateinit var principalAmount: EditText
    private lateinit var interestRate: EditText
    private lateinit var dropdownTimePeriod: Spinner
    private lateinit var radioGroupInterests: RadioGroup
    private lateinit var calculateInterestButton: Button
    private lateinit var interestAmount: TextView
    private lateinit var finalAmount: TextView
    private lateinit var rateOfInterest: TextView
    private lateinit var durationOfInterest: TextView
    private lateinit var RadioSimpleInterest: RadioButton
    private lateinit var RadioCompoundInterest: RadioButton
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        principalAmount=findViewById(R.id.PrincipalAmount)
        interestRate=findViewById(R.id.InterestRate)
        dropdownTimePeriod=findViewById(R.id.DropDownMenuMyActivity)
        radioGroupInterests=findViewById(R.id.Interests)
        calculateInterestButton=findViewById(R.id.CalculateInterest)
        interestAmount=findViewById(R.id.InterestAmountTextDisplay)
        finalAmount=findViewById(R.id.FinalAmountText)
        rateOfInterest=findViewById(R.id.RateText)
        durationOfInterest=findViewById(R.id.DurationText)
        RadioSimpleInterest=findViewById(R.id.SimpleInterest)
        RadioCompoundInterest=findViewById(R.id.CompoundInterest)
        SetupDropDownMenu()
        calculateInterestButton.setOnClickListener {
            try {
                // Get and validate input values
                val principalString = principalAmount.text.toString().trim()
                val interestRateString = interestRate.text.toString().trim()
                val principal = principalString.toDoubleOrNull()
                val rate = interestRateString.toDoubleOrNull()
                val selectedRadioButtonId = radioGroupInterests.checkedRadioButtonId
                val selectedPosition = dropdownTimePeriod.selectedItemPosition
                if (principal == null || rate == null || selectedRadioButtonId == -1 || selectedPosition == -1) {
                    when {
                        principal == null -> ShowToast("Enter valid principal amount")
                        rate == null -> ShowToast("Enter valid interest rate")
                        selectedRadioButtonId == -1 -> ShowToast("Select interest type")
                        selectedPosition == -1 -> ShowToast("Select a time period")
                    }
                    return@setOnClickListener
                }
                // Parse months from Spinner
                val monthString = dropdownTimePeriod.selectedItem.toString().trim()
                val months = Regex("""\d+""").find(monthString)?.value?.toDoubleOrNull()
                if (months == null) {
                    ShowToast("Error: Invalid month format")
                    return@setOnClickListener
                }
                // Show selected month for debugging
                ShowToast("Month Selected: $months")
                // Calculate Interest
                var interest = 0.0
                var totalAmount = 0.0

                if (selectedRadioButtonId == RadioSimpleInterest.id) {
                    interest = principal * rate * months / 1200
                    totalAmount = principal + interest
                } else if (selectedRadioButtonId == RadioCompoundInterest.id) {
                    totalAmount = principal * Math.pow(1 + rate / 100, months / 12)
                    interest = totalAmount - principal
                }

                // Update UI
                updateInterestAmount(interest)
                updateTotAmount(totalAmount)
                updateROI(rate)
                updateMonthsDuration(months.toInt())

            } catch (e: Exception) {
                e.printStackTrace()
                ShowToast("Unexpected error: ${e.localizedMessage}")
            }
        }
    }
    private fun updateInterestAmount(Interest: Double){
        interestAmount.text="The Interest Amount💰: %.3f$".format(Interest)
    }
    private fun updateTotAmount(Money: Double){
        finalAmount.text="The Final Amount💰: %.3f$".format(Money)
    }
    private fun updateROI(Rate: Double){
        rateOfInterest.text="The Rate of Interest️📝: %.2f%%".format(Rate)
    }
    private fun updateMonthsDuration(Months:Int){
        durationOfInterest.text="The Duration📆: ${Months} months"
    }
    private fun SetupDropDownMenu(){
        val SpinnerTupleOptions=listOf("3 Months","6 Months","9 Months","12 Months","18 Months","24 Months","36 Months")
        val AdapterMyDropDown= ArrayAdapter(this,android.R.layout.simple_spinner_item,SpinnerTupleOptions)
        AdapterMyDropDown.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dropdownTimePeriod.adapter=AdapterMyDropDown
    }
    private fun ShowToast(Message:String){
        Toast.makeText(this,Message,Toast.LENGTH_SHORT).show()
    }
}