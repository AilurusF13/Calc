package fr.ailurus.calc

import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    val sharedPref: SharedPreferences by lazy { getPreferences(MODE_PRIVATE) }
    val calcViewModel: CalcViewModel by viewModels()
    lateinit var input: TextView
    lateinit var result: TextView
    lateinit var operation: TextView
    lateinit var lastInput: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var calcState = CalcState()

        sharedPref.edit().apply {
            Log.d("MainActivity", "onCreate: $calcState")
            calcState = calcState.copy(
                input = sharedPref.getString("input", "") ?: "",
                result = sharedPref.getString("result", "") ?: "",
                previousInput = sharedPref.getString("lastInput", "") ?: "",
                operator = sharedPref.getString("operation", null)?.let { name ->
                    try { Operator.valueOf(name) } catch (_: Exception) { null }
                }
            )
            apply()
        }

        calcViewModel.setState(calcState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        input = findViewById(R.id.input)
        result = findViewById(R.id.result)
        operation = findViewById(R.id.operation)
        lastInput = findViewById(R.id.lastInput)

        calcViewModel.input.observe(this){ data ->
            input.text = data ?: ""
        }
        calcViewModel.result.observe(this){ data ->
            result.text = data ?: ""
        }
        calcViewModel.operator.observe(this){ data ->
            operation.text = when (data) {
                Operator.PLUS -> "+"
                Operator.MINUS -> "-"
                Operator.MULTIPLY -> "*"
                Operator.DIVIDE -> "/"
                else -> ""
            }
        }
        calcViewModel.previousInput.observe(this){ data ->
            lastInput.text = data ?: ""
        }

        // Set on click for each model function
        findViewById<Button>(R.id.button_CE).setOnClickListener { calcViewModel.actionCE() }
        findViewById<Button>(R.id.button_C).setOnClickListener { calcViewModel.actionC() }
        findViewById<Button>(R.id.button_0).setOnClickListener { calcViewModel.addDigit("0") }
        findViewById<Button>(R.id.button_1).setOnClickListener { calcViewModel.addDigit("1") }
        findViewById<Button>(R.id.button_2).setOnClickListener { calcViewModel.addDigit("2") }
        findViewById<Button>(R.id.button_3).setOnClickListener { calcViewModel.addDigit("3") }
        findViewById<Button>(R.id.button_4).setOnClickListener { calcViewModel.addDigit("4") }
        findViewById<Button>(R.id.button_5).setOnClickListener { calcViewModel.addDigit("5") }
        findViewById<Button>(R.id.button_6).setOnClickListener { calcViewModel.addDigit("6") }
        findViewById<Button>(R.id.button_7).setOnClickListener { calcViewModel.addDigit("7") }
        findViewById<Button>(R.id.button_8).setOnClickListener { calcViewModel.addDigit("8") }
        findViewById<Button>(R.id.button_9).setOnClickListener { calcViewModel.addDigit("9") }
        findViewById<Button>(R.id.button_dot).setOnClickListener { calcViewModel.addDigit(".") }
        findViewById<Button>(R.id.button_plus).setOnClickListener { calcViewModel.plus() }
        findViewById<Button>(R.id.button_minus).setOnClickListener { calcViewModel.minus() }
        findViewById<Button>(R.id.button_multiply).setOnClickListener { calcViewModel.multiply() }
        findViewById<Button>(R.id.button_divide).setOnClickListener { calcViewModel.divide() }
        findViewById<Button>(R.id.button_equals).setOnClickListener { calcViewModel.actionEquals() }
    }

    override fun onPause() {
        super.onPause()
        Log.d("MainActivity", "TEST")
        sharedPref.edit().apply {
            Log.d("MainActivity", "onDestroy: $calcViewModel")
            putString("input", calcViewModel.input.value)
            putString("result", calcViewModel.result.value)
            putString("lastInput", calcViewModel.previousInput.value)
            putString("operation", calcViewModel.operator.value?.name)
            apply()
        }
    }
}