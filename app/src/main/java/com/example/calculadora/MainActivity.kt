package com.example.calculadora

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var operand1: EditText
    private lateinit var operand2: EditText
    private lateinit var resultText: TextView

    private lateinit var addButton: Button
    private lateinit var subtractButton: Button
    private lateinit var multiplyButton: Button
    private lateinit var divideButton: Button
    private lateinit var saveButton: Button

    private lateinit var memoryContainer: LinearLayout
    private lateinit var emptyMemoryText: TextView

    private var operation = "+"

    private val memory = mutableListOf<Calculation>()

    data class Calculation(
        val first: String,
        val second: String,
        val operation: String,
        val result: Double
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupListeners()
        updateOperationButtons()
        calculate()
    }

    private fun initializeViews() {
        operand1 = findViewById(R.id.etOperand1)
        operand2 = findViewById(R.id.etOperand2)
        resultText = findViewById(R.id.tvResult)

        addButton = findViewById(R.id.btnAdd)
        subtractButton = findViewById(R.id.btnSubtract)
        multiplyButton = findViewById(R.id.btnMultiply)
        divideButton = findViewById(R.id.btnDivide)
        saveButton = findViewById(R.id.btnSave)

        memoryContainer = findViewById(R.id.memoryContainer)
        emptyMemoryText = findViewById(R.id.tvEmptyMemory)
    }

    private fun setupListeners() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                calculate()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        operand1.addTextChangedListener(watcher)
        operand2.addTextChangedListener(watcher)

        addButton.setOnClickListener { selectOperation("+") }
        subtractButton.setOnClickListener { selectOperation("-") }
        multiplyButton.setOnClickListener { selectOperation("*") }
        divideButton.setOnClickListener { selectOperation("/") }

        saveButton.setOnClickListener { saveCalculation() }
    }

    private fun selectOperation(op: String) {
        operation = op
        updateOperationButtons()
        calculate()
    }

    private fun updateOperationButtons() {
        addButton.isEnabled = operation != "+"
        subtractButton.isEnabled = operation != "-"
        multiplyButton.isEnabled = operation != "*"
        divideButton.isEnabled = operation != "/"
    }

    private fun calculate(): Double? {
        val a = operand1.text.toString().toDoubleOrNull() ?: 0.0
        val b = operand2.text.toString().toDoubleOrNull() ?: 0.0

        val value = when (operation) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> {
                if (b == 0.0) {
                    resultText.text = "Resultado: divisão por zero"
                    return null
                }
                a / b
            }
            else -> 0.0
        }

        resultText.text = "Resultado: ${formatNumber(value)}"
        return value
    }

    private fun saveCalculation() {
        val aText = operand1.text.toString().ifBlank { "0" }
        val bText = operand2.text.toString().ifBlank { "0" }

        val value = calculate()
        if (value == null) {
            Toast.makeText(this, "Divisão por zero não pode ser salva.", Toast.LENGTH_SHORT).show()
            return
        }

        memory.add(
            Calculation(
                first = aText,
                second = bText,
                operation = operation,
                result = value
            )
        )

        renderMemory()
        Toast.makeText(this, "Calculo salvo na memoria!", Toast.LENGTH_SHORT).show()
    }

    private fun renderMemory() {
        memoryContainer.removeAllViews()
        emptyMemoryText.visibility = if (memory.isEmpty()) android.view.View.VISIBLE
            else android.view.View.GONE

        memory.forEachIndexed { index, calculation ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 8, 8, 8)
                setBackgroundColor(0xFFFFFFFF.toInt())

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 8)
                layoutParams = params
            }

            val calculationText = TextView(this).apply {
                text = "${calculation.first} ${displayOperation(calculation.operation)} " +
                    "${calculation.second} = ${formatNumber(calculation.result)}"
                textSize = 16f
                setTextColor(0xFF1C2430.toInt())
                setPadding(8, 12, 8, 12)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )

                setOnClickListener {
                    restoreCalculation(calculation)
                }
            }

            val deleteButton = Button(this).apply {
                text = "Excluir"
                setOnClickListener {
                    memory.removeAt(index)
                    renderMemory()
                }
            }

            row.addView(calculationText)
            row.addView(deleteButton)
            memoryContainer.addView(row)
        }
    }

    private fun restoreCalculation(calculation: Calculation) {
        operand1.setText(calculation.first)
        operand2.setText(calculation.second)

        operation = calculation.operation
        updateOperationButtons()
        calculate()

        Toast.makeText(this, "Calculo restaurado.", Toast.LENGTH_SHORT).show()
    }

    private fun displayOperation(op: String): String {
        return when (op) {
            "*" -> "*"
            "/" -> "/"
            else -> op
        }
    }

    private fun formatNumber(number: Double): String {
        if (number.isNaN() || number.isInfinite()) return number.toString()

        return if (number % 1.0 == 0.0 &&
            number <= Long.MAX_VALUE.toDouble() &&
            number >= Long.MIN_VALUE.toDouble()
        ) {
            number.toLong().toString()
        } else {
            number.toString()
        }
    }
}
