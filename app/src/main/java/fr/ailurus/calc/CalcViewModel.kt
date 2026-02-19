package fr.ailurus.calc

import android.icu.text.DecimalFormat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

enum class Operator {
    PLUS,
    MINUS,
    MULTIPLY,
    DIVIDE
}


data class CalcState(
    val input: String = "",
    val result: String = "",
    val previousInput: String = "",
    val operator: Operator? = null,
)

class CalcViewModel : ViewModel() {
    val input: MutableLiveData<String> by lazy {
        MutableLiveData<String>("")
    }
    val result: MutableLiveData<String> by lazy {
        MutableLiveData<String>("")
    }
    val previousInput: MutableLiveData<String> by lazy {
        MutableLiveData<String>("")
    }
    val operator: MutableLiveData<Operator> by lazy {
        MutableLiveData<Operator>()
    }

    fun setState(calcState: CalcState){
        input.value = calcState.input
        result.value = calcState.result
        previousInput.value = calcState.previousInput
        operator.value = calcState.operator
    }

    fun actionCE(){
        input.value = ""
        result.value = ""
        previousInput.value = ""
        operator.value = null
    }

    fun actionC(){
        input.value = ""
    }

    fun addDigit(digit: String) {
        input.value += digit
    }

    fun plus() {
        previousInput.value = input.value
        input.value = ""
        operator.value = Operator.PLUS
    }

    fun minus() {
        previousInput.value = input.value
        input.value = ""
        operator.value = Operator.MINUS
    }

    fun multiply() {
        previousInput.value = input.value
        input.value = ""
        operator.value = Operator.MULTIPLY
    }

    fun divide() {
        previousInput.value = input.value
        input.value = ""
        operator.value = Operator.DIVIDE
    }

    fun actionEquals() {

        // whenever there is no previous operation
        if (previousInput.value == ""){
            result.value = input.value
            return
        }

        var previousInputLoc: Double
        var inputLoc: Double

        try {
            previousInputLoc = (previousInput.value?.toDouble() ?: "") as Double
            inputLoc = (input.value?.toDouble() ?: "") as Double

        }catch (_: NumberFormatException){
            result.value = "Error"
            input.value = ""
            return
        }

        when (operator.value) {
            Operator.PLUS     -> result.value = (previousInputLoc + inputLoc).toStringFormat()
            Operator.MINUS    -> result.value = (previousInputLoc - inputLoc).toStringFormat()
            Operator.MULTIPLY -> result.value = (previousInputLoc * inputLoc).toStringFormat()
            Operator.DIVIDE   -> result.value = (previousInputLoc / inputLoc).toStringFormat()
            else              -> {}
        }

        input.value = result.value
    }

    fun Double.toStringFormat(): String{
        val df = DecimalFormat("#.################") // TODO How many # ?
        return df.format(this)
    }
}