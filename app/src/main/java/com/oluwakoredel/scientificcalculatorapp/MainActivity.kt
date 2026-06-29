package com.oluwakoredel.scientificcalculatorapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    // Display
    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView

    // Panels
    private lateinit var panelScientific: LinearLayout
    private lateinit var panelHyperbolic: LinearLayout
    private lateinit var panelMatrix: LinearLayout
    private lateinit var panelStats: LinearLayout

    // State Variables
    private var isRadians = false
    private var lastNumeric = false
    private var stateError = false
    private var lastDot = false
    private var lastAnswer = "0"

    // Matrix State
    private var currentMatrixSize = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Initialize Views
        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        panelScientific = findViewById(R.id.panelScientific)
        panelHyperbolic = findViewById(R.id.panelHyperbolic)
        panelMatrix = findViewById(R.id.panelMatrix)
        panelStats = findViewById(R.id.panelStats)

        // 2. Setup Tab Listeners
        setupTabs()

        // 3. Setup Modules
        setupBasicKeypad()
        setupScientificKeypad()
        setupHyperbolicKeypad()
        setupStatistics()
        setupMatrix()
    }

    // --- UI NAVIGATION ---

    private fun setupTabs() {
        findViewById<Button>(R.id.tabBasic).setOnClickListener { switchMode("BASIC") }
        findViewById<Button>(R.id.tabSci).setOnClickListener { switchMode("SCI") }
        findViewById<Button>(R.id.tabHyper).setOnClickListener { switchMode("HYPER") }
        findViewById<Button>(R.id.tabMatrix).setOnClickListener { switchMode("MATRIX") }
        findViewById<Button>(R.id.tabStat).setOnClickListener { switchMode("STAT") }
    }

    private fun switchMode(mode: String) {
        panelScientific.visibility = View.GONE
        panelHyperbolic.visibility = View.GONE
        panelMatrix.visibility = View.GONE
        panelStats.visibility = View.GONE

        when (mode) {
            "SCI" -> panelScientific.visibility = View.VISIBLE
            "HYPER" -> panelHyperbolic.visibility = View.VISIBLE
            "MATRIX" -> panelMatrix.visibility = View.VISIBLE
            "STAT" -> panelStats.visibility = View.VISIBLE
        }
    }

    // --- BASIC KEYPAD ---

    private fun setupBasicKeypad() {
        val numericButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        for (id in numericButtons) {
            findViewById<Button>(id).setOnClickListener { onNumericClick((it as Button).text.toString()) }
        }

        val operatorButtons = listOf(R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide)
        for (id in operatorButtons) {
            findViewById<Button>(id).setOnClickListener { onOperatorClick((it as Button).text.toString()) }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener { onDotClick() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClearClick() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { onBackspaceClick() }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualClick() }

        findViewById<Button>(R.id.btnPercent).setOnClickListener {
            if (lastNumeric && !stateError) {
                try {
                    val value = evaluateExpression(tvExpression.text.toString())
                    val percentValue = value / 100.0
                    val formatted = formatDouble(percentValue)
                    tvExpression.text = formatted
                    tvResult.text = formatted
                    lastAnswer = formatted
                } catch (_: Exception) {
                    tvResult.text = "Error"
                    stateError = true
                    lastNumeric = false
                }
            }
        }
    }

    private fun setupScientificKeypad() {
        val funcButtons = mapOf(
            R.id.btnSin to "sin(", R.id.btnCos to "cos(", R.id.btnTan to "tan(",
            R.id.btnAsin to "asin(", R.id.btnAcos to "acos(", R.id.btnAtan to "atan(",
            R.id.btnLog to "log(", R.id.btnLn to "ln(", R.id.btnSqrt to "√(",
            R.id.btnCbrt to "cbrt(", R.id.btnAbs to "abs("
        )
        for ((id, func) in funcButtons) {
            findViewById<Button>(id)?.setOnClickListener { appendText(func) }
        }

        findViewById<Button>(R.id.btnPi)?.setOnClickListener { appendText("π") }
        findViewById<Button>(R.id.btnE)?.setOnClickListener { appendText("e") }
        findViewById<Button>(R.id.btnOpenParen)?.setOnClickListener { appendText("(") }
        findViewById<Button>(R.id.btnCloseParen)?.setOnClickListener { appendText(")") }
        findViewById<Button>(R.id.btnPower)?.setOnClickListener { onOperatorClick("^") }

        // 🔥 FIXED: Factorial Button
        findViewById<Button>(R.id.btnFactorial)?.setOnClickListener { appendText("!") }

        // 🔥 FIXED: Inverse (1/x) Button added here with smart insertion logic
        findViewById<Button>(R.id.btnInverse)?.setOnClickListener {
            if (lastNumeric && !stateError) {
                appendText("^(-1)")
            } else {
                appendText("1/(")
            }
        }

        findViewById<Button>(R.id.btnSquare)?.setOnClickListener { appendText("^2") }
        findViewById<Button>(R.id.btnNPR)?.setOnClickListener { onOperatorClick("P") }
        findViewById<Button>(R.id.btnNCR)?.setOnClickListener { onOperatorClick("C") }
        findViewById<Button>(R.id.btnAns)?.setOnClickListener { appendText(lastAnswer) }

        val btnDegRad = findViewById<Button>(R.id.btnDegRad)
        btnDegRad?.text = if (isRadians) "RAD" else "DEG"

        btnDegRad?.setOnClickListener {
            isRadians = !isRadians
            btnDegRad.text = if (isRadians) "RAD" else "DEG"
        }
    }

    private fun setupHyperbolicKeypad() {
        val hyperButtons = mapOf(
            R.id.btnSinh to "sinh(", R.id.btnCosh to "cosh(", R.id.btnTanh to "tanh(",
            R.id.btnAsinh to "asinh(", R.id.btnAcosh to "acosh(", R.id.btnAtanh to "atanh("
        )
        for ((id, func) in hyperButtons) {
            findViewById<Button>(id)?.setOnClickListener { appendText(func) }
        }
    }

    // --- STRING BUILDING ---

    private fun appendText(str: String) {
        if (stateError) {
            tvExpression.text = str
            stateError = false
        } else {
            tvExpression.append(str)
        }
        // 🔥 FIXED: Now checks the entire string and recognizes "!" as a valid number ending
        val currentText = tvExpression.text.toString()
        lastNumeric = currentText.matches(Regex(".*[0-9πe)!]$"))
    }

    private fun onNumericClick(num: String) {
        if (stateError) {
            tvExpression.text = num
            stateError = false
        } else {
            tvExpression.append(num)
        }
        lastNumeric = true
    }

    private fun onOperatorClick(op: String) {
        if (lastNumeric && !stateError) {
            tvExpression.append(op)
            lastNumeric = false
            lastDot = false
        }
    }

    private fun onDotClick() {
        if (lastNumeric && !stateError && !lastDot) {
            tvExpression.append(".")
            lastNumeric = false
            lastDot = true
        }
    }

    private fun onClearClick() {
        tvExpression.text = ""
        tvResult.text = "0"
        lastNumeric = false
        stateError = false
        lastDot = false
    }

    private fun onBackspaceClick() {
        val text = tvExpression.text.toString()
        if (text.isNotEmpty()) {
            tvExpression.text = text.dropLast(1)
        }
        // Update lastNumeric state in case we deleted an operator
        val currentText = tvExpression.text.toString()
        lastNumeric = currentText.matches(Regex(".*[0-9πe)!]$"))
    }

    private fun onEqualClick() {
        if (lastNumeric && !stateError) {
            val expression = tvExpression.text.toString()
            try {
                val result = evaluateExpression(expression)
                val formattedResult = formatDouble(result)

                tvResult.text = formattedResult
                tvExpression.text = formattedResult
                lastDot = formattedResult.contains(".")
                lastAnswer = formattedResult
            } catch (_: Exception) {
                tvResult.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }

    // --- RECURSIVE DESCENT PARSER (MATH ENGINE) ---

    private fun evaluateExpression(str: String): Double {
        val parsedStr = str.replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", Math.PI.toString())
            .replace("e", Math.E.toString())
            .replace("√", "sqrt")

        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() { ch = if (++pos < parsedStr.length) parsedStr[pos].code else -1 }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < parsedStr.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm()
                    else if (eat('-'.code)) x -= parseTerm()
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor()
                    else if (eat('/'.code)) x /= parseFactor()
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                    while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                    x = parsedStr.substring(startPos, pos).toDouble()
                } else if (ch in 'a'.code..'z'.code) {
                    while (ch in 'a'.code..'z'.code) nextChar()
                    val func = parsedStr.substring(startPos, pos)
                    x = parseFactor()

                    val radX = if (isRadians) x else Math.toRadians(x)

                    fun cleanTrig(v: Double): Double = Math.round(v * 1e10) / 1e10

                    x = when (func) {
                        "sqrt" -> sqrt(x)
                        "cbrt" -> Math.cbrt(x)
                        "abs" -> abs(x)
                        "sin" -> cleanTrig(sin(radX))
                        "cos" -> cleanTrig(cos(radX))
                        "tan" -> {
                            if (!isRadians && x % 90 == 0.0 && x % 180 != 0.0) throw RuntimeException("Math Error")
                            cleanTrig(tan(radX))
                        }
                        "asin" -> if (isRadians) asin(x) else Math.toDegrees(asin(x))
                        "acos" -> if (isRadians) acos(x) else Math.toDegrees(acos(x))
                        "atan" -> if (isRadians) atan(x) else Math.toDegrees(atan(x))
                        "sinh" -> sinh(x)
                        "cosh" -> cosh(x)
                        "tanh" -> tanh(x)
                        "log" -> log10(x)
                        "ln" -> ln(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('!'.code)) x = factorial(x)
                if (eat('^'.code)) x = x.pow(parseFactor())
                if (eat('P'.code)) x = permutation(x, parseFactor())
                if (eat('C'.code)) x = combination(x, parseFactor())

                return x
            }
        }.parse()
    }

    private fun factorial(n: Double): Double {
        if (n < 0 || n % 1 != 0.0) throw IllegalArgumentException("Error")
        var res = 1.0
        for (i in 2..n.toInt()) res *= i
        return res
    }

    private fun permutation(n: Double, r: Double): Double {
        if (n < 0 || r < 0 || n < r || n % 1 != 0.0 || r % 1 != 0.0) throw IllegalArgumentException("Error")
        return factorial(n) / factorial(n - r)
    }

    private fun combination(n: Double, r: Double): Double {
        if (n < 0 || r < 0 || n < r || n % 1 != 0.0 || r % 1 != 0.0) throw IllegalArgumentException("Error")
        return factorial(n) / (factorial(r) * factorial(n - r))
    }

    // --- STATISTICS MODULE ---

    private fun setupStatistics() {
        val etInput = findViewById<EditText>(R.id.etStatInput)
        val tvStatResult = findViewById<TextView>(R.id.tvStatResult)

        fun getNumbers(): List<Double>? {
            val text = etInput.text.toString()
            if (text.isBlank()) {
                tvStatResult.text = "Please enter numbers"
                return null
            }
            return try {
                text.split(",").map { it.trim().toDouble() }
            } catch (_: Exception) {
                tvStatResult.text = "Invalid input. Use commas (e.g., 4, 7, 2)"
                null
            }
        }

        fun displayResult(label: String, value: Double) {
            tvStatResult.text = "$label: ${formatDouble(value)}"
        }

        findViewById<Button>(R.id.btnStatMean).setOnClickListener {
            getNumbers()?.let { nums -> displayResult("Mean", nums.average()) }
        }

        findViewById<Button>(R.id.btnStatSum).setOnClickListener {
            getNumbers()?.let { nums -> displayResult("Sum", nums.sum()) }
        }

        findViewById<Button>(R.id.btnStatMin).setOnClickListener {
            getNumbers()?.let { nums -> displayResult("Min", nums.minOrNull() ?: 0.0) }
        }

        findViewById<Button>(R.id.btnStatMax).setOnClickListener {
            getNumbers()?.let { nums -> displayResult("Max", nums.maxOrNull() ?: 0.0) }
        }

        findViewById<Button>(R.id.btnStatMedian).setOnClickListener {
            getNumbers()?.let { nums ->
                val sorted = nums.sorted()
                val mid = sorted.size / 2
                val median = if (sorted.size % 2 == 0) (sorted[mid - 1] + sorted[mid]) / 2.0 else sorted[mid]
                displayResult("Median", median)
            }
        }

        findViewById<Button>(R.id.btnStatMode).setOnClickListener {
            getNumbers()?.let { nums ->
                val frequencies = nums.groupingBy { it }.eachCount()
                val maxFreq = frequencies.values.maxOrNull() ?: 0
                val modes = frequencies.filter { it.value == maxFreq }.keys
                tvStatResult.text = "Mode: ${modes.joinToString(", ")}"
            }
        }

        findViewById<Button>(R.id.btnStatVar).setOnClickListener {
            getNumbers()?.let { nums ->
                if (nums.size < 2) tvStatResult.text = "Need at least 2 numbers"
                else {
                    val mean = nums.average()
                    val variance = nums.map { (it - mean).pow(2) }.sum() / (nums.size - 1)
                    displayResult("Variance", variance)
                }
            }
        }

        findViewById<Button>(R.id.btnStatStdDev).setOnClickListener {
            getNumbers()?.let { nums ->
                if (nums.size < 2) tvStatResult.text = "Need at least 2 numbers"
                else {
                    val mean = nums.average()
                    val variance = nums.map { (it - mean).pow(2) }.sum() / (nums.size - 1)
                    displayResult("Standard Deviation", sqrt(variance))
                }
            }
        }
    }

    // --- MATRIX MODULE (THE FINAL BOSS) ---

    private fun setupMatrix() {
        findViewById<Button>(R.id.btnSize2).setOnClickListener { setMatrixSize(2) }
        findViewById<Button>(R.id.btnSize3).setOnClickListener { setMatrixSize(3) }
        findViewById<Button>(R.id.btnSize4).setOnClickListener { setMatrixSize(4) }

        setMatrixSize(2)

        val tvMatResult = findViewById<TextView>(R.id.tvMatrixResult)

        findViewById<Button>(R.id.btnMatAdd).setOnClickListener {
            val matrixA = readMatrix(R.id.matrixAGrid) ?: return@setOnClickListener
            val matrixB = readMatrix(R.id.matrixBGrid) ?: return@setOnClickListener
            val res = Array(currentMatrixSize) { i -> DoubleArray(currentMatrixSize) { j -> matrixA[i][j] + matrixB[i][j] } }
            displayMatrixResult(res)
        }

        findViewById<Button>(R.id.btnMatSub).setOnClickListener {
            val matrixA = readMatrix(R.id.matrixAGrid) ?: return@setOnClickListener
            val matrixB = readMatrix(R.id.matrixBGrid) ?: return@setOnClickListener
            val res = Array(currentMatrixSize) { i -> DoubleArray(currentMatrixSize) { j -> matrixA[i][j] - matrixB[i][j] } }
            displayMatrixResult(res)
        }

        findViewById<Button>(R.id.btnMatMul).setOnClickListener {
            val matrixA = readMatrix(R.id.matrixAGrid) ?: return@setOnClickListener
            val matrixB = readMatrix(R.id.matrixBGrid) ?: return@setOnClickListener
            val res = Array(currentMatrixSize) { DoubleArray(currentMatrixSize) }
            for (i in 0 until currentMatrixSize) {
                for (j in 0 until currentMatrixSize) {
                    for (k in 0 until currentMatrixSize) {
                        res[i][j] += matrixA[i][k] * matrixB[k][j]
                    }
                }
            }
            displayMatrixResult(res)
        }

        findViewById<Button>(R.id.btnMatTransA).setOnClickListener {
            val matrixA = readMatrix(R.id.matrixAGrid) ?: return@setOnClickListener
            val res = Array(currentMatrixSize) { i -> DoubleArray(currentMatrixSize) { j -> matrixA[j][i] } }
            displayMatrixResult(res)
        }

        findViewById<Button>(R.id.btnMatDetA).setOnClickListener {
            val matrixA = readMatrix(R.id.matrixAGrid) ?: return@setOnClickListener
            val det = calculateDeterminant(matrixA)
            tvMatResult.text = "Det(A) = ${formatDouble(det)}"
        }

        findViewById<Button>(R.id.btnMatInvA).setOnClickListener {
            val matrixA = readMatrix(R.id.matrixAGrid) ?: return@setOnClickListener
            val det = calculateDeterminant(matrixA)
            if (abs(det) < 1e-9) {
                tvMatResult.text = "Matrix A is singular (Det = 0).\nInverse does not exist."
            } else {
                val inv = invertMatrix(matrixA, det)
                displayMatrixResult(inv)
            }
        }
    }

    private fun setMatrixSize(size: Int) {
        currentMatrixSize = size
        val gridA = findViewById<LinearLayout>(R.id.matrixAGrid)
        val gridB = findViewById<LinearLayout>(R.id.matrixBGrid)
        gridA.removeAllViews()
        gridB.removeAllViews()

        fun build(parent: LinearLayout) {
            for (i in 0 until size) {
                val row = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                for (j in 0 until size) {
                    val et = EditText(this@MainActivity).apply {
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
                        hint = "0"
                        textSize = 16f
                        setTextColor(android.graphics.Color.WHITE)
                        setHintTextColor(android.graphics.Color.DKGRAY)
                        gravity = android.view.Gravity.CENTER
                        setPadding(4, 16, 4, 16)
                    }
                    row.addView(et)
                }
                parent.addView(row)
            }
        }
        build(gridA)
        build(gridB)
    }

    private fun readMatrix(gridId: Int): Array<DoubleArray>? {
        val parent = findViewById<LinearLayout>(gridId)
        val matrix = Array(currentMatrixSize) { DoubleArray(currentMatrixSize) }
        try {
            for (i in 0 until currentMatrixSize) {
                val row = parent.getChildAt(i) as LinearLayout
                for (j in 0 until currentMatrixSize) {
                    val et = row.getChildAt(j) as EditText
                    val text = et.text.toString()
                    matrix[i][j] = if (text.isBlank()) 0.0 else text.toDouble()
                }
            }
            return matrix
        } catch (_: Exception) {
            findViewById<TextView>(R.id.tvMatrixResult).text = "Invalid input. Please enter numbers."
            return null
        }
    }

    private fun calculateDeterminant(matrix: Array<DoubleArray>): Double {
        val n = matrix.size
        if (n == 1) return matrix[0][0]
        if (n == 2) return matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0]
        var det = 0.0
        for (j in 0 until n) {
            val subMatrix = Array(n - 1) { DoubleArray(n - 1) }
            for (r in 1 until n) {
                var c = 0
                for (col in 0 until n) {
                    if (col == j) continue
                    subMatrix[r - 1][c] = matrix[r][col]
                    c++
                }
            }
            val sign = if (j % 2 == 0) 1 else -1
            det += sign * matrix[0][j] * calculateDeterminant(subMatrix)
        }
        return det
    }

    private fun invertMatrix(matrix: Array<DoubleArray>, det: Double): Array<DoubleArray> {
        val n = matrix.size
        val res = Array(n) { DoubleArray(n) }
        if (n == 1) {
            res[0][0] = 1.0 / matrix[0][0]
            return res
        }
        for (i in 0 until n) {
            for (j in 0 until n) {
                val subMatrix = Array(n - 1) { DoubleArray(n - 1) }
                var r = 0
                for (x in 0 until n) {
                    if (x == i) continue
                    var c = 0
                    for (y in 0 until n) {
                        if (y == j) continue
                        subMatrix[r][c] = matrix[x][y]
                        c++
                    }
                    r++
                }
                val sign = if ((i + j) % 2 == 0) 1 else -1
                res[j][i] = (sign * calculateDeterminant(subMatrix)) / det
            }
        }
        return res
    }

    private fun formatDouble(d: Double): String {
        return if (abs(d - d.toLong().toDouble()) < 1e-9) d.toLong().toString()
        else String.format(java.util.Locale.US, "%.3f", d).trimEnd('0').trimEnd('.')
    }

    private fun displayMatrixResult(matrix: Array<DoubleArray>) {
        val tvMatResult = findViewById<TextView>(R.id.tvMatrixResult)
        val sb = StringBuilder()
        for (row in matrix) {
            sb.append("[ ")
            for (v in row) {
                sb.append(formatDouble(v)).append("   ")
            }
            sb.append("]\n")
        }
        tvMatResult.text = sb.toString().trimEnd()
    }
}