package com.example.matrixcalculator

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etM1Rows: EditText
    private lateinit var etM1Cols: EditText
    private lateinit var etM2Rows: EditText
    private lateinit var etM2Cols: EditText
    private lateinit var rgOperations: RadioGroup
    private lateinit var btnSetDimensions: Button
    private lateinit var btnCalculate: Button
    private lateinit var llMatrix1: LinearLayout
    private lateinit var llMatrix2: LinearLayout
    private lateinit var llResult: LinearLayout

    private var m1Rows = 0
    private var m1Cols = 0
    private var m2Rows = 0
    private var m2Cols = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_main)

        // view binding
        etM1Rows        = findViewById(R.id.etM1Rows)
        etM1Cols        = findViewById(R.id.etM1Cols)
        etM2Rows        = findViewById(R.id.etM2Rows)
        etM2Cols        = findViewById(R.id.etM2Cols)
        rgOperations    = findViewById(R.id.rgOperations)
        btnSetDimensions= findViewById(R.id.btnSetDimensions)
        btnCalculate    = findViewById(R.id.btnCalculate)
        llMatrix1       = findViewById(R.id.llMatrix1)
        llMatrix2       = findViewById(R.id.llMatrix2)
        llResult        = findViewById(R.id.llResult)

        btnSetDimensions.setOnClickListener { onSetDimensions() }
        btnCalculate.setOnClickListener     { onCalculate()     }
    }

    /*──────────────────────── Dimension checks & field creation ───────────────*/
    private fun onSetDimensions() {
        llMatrix1.removeAllViews()
        llMatrix2.removeAllViews()
        llResult .removeAllViews()

        val r1 = etM1Rows.text.toString()
        val c1 = etM1Cols.text.toString()
        val r2 = etM2Rows.text.toString()
        val c2 = etM2Cols.text.toString()
        if (r1.isEmpty() || c1.isEmpty() || r2.isEmpty() || c2.isEmpty()) {
            toast("Please enter all dimensions"); return
        }

        m1Rows = r1.toInt(); m1Cols = c1.toInt()
        m2Rows = r2.toInt(); m2Cols = c2.toInt()

        when (rgOperations.checkedRadioButtonId) {
            R.id.rbAdd, R.id.rbSubtract -> {
                require(m1Rows == m2Rows && m1Cols == m2Cols) {
                    "For Add/Subtract, matrices must be the same size."
                }
            }
            R.id.rbMultiply -> {
                require(m1Cols == m2Rows) {
                    "For Multiply, Matrix‑1.cols must equal Matrix‑2.rows."
                }
            }
            R.id.rbDivide -> {
                require(m1Cols == m2Rows && m2Rows == m2Cols) {
                    "For Divide, Matrix‑2 must be square (n×n) and n = Matrix‑1.cols."
                }
            }
            else -> { toast("Please select an operation"); return }
        }

        createFields(llMatrix1, m1Rows, m1Cols, "M1")
        createFields(llMatrix2, m2Rows, m2Cols, "M2")
    }

    private fun createFields(parent: LinearLayout, rows: Int, cols: Int, label: String) {
        for (i in 0 until rows) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            repeat(cols) { j ->
                row.addView(EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    hint = "$label[$i][$j]"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                })
            }
            parent.addView(row)
        }
    }

    /*──────────────────────── Calculation & display ───────────────────────────*/
    private fun onCalculate() {
        if (rgOperations.checkedRadioButtonId == -1) { toast("No operation selected"); return }

        val mat1 = collectValues(llMatrix1, m1Rows, m1Cols)
        val mat2 = collectValues(llMatrix2, m2Rows, m2Cols)

        val result = when (rgOperations.checkedRadioButtonId) {
            R.id.rbAdd      -> MatrixCalculator.addMatrices    (mat1, mat2, m1Rows, m1Cols)
            R.id.rbSubtract -> MatrixCalculator.subtractMatrices(mat1, mat2, m1Rows, m1Cols)
            R.id.rbMultiply -> MatrixCalculator.multiplyMatrices(mat1, mat2, m1Rows, m1Cols, m2Cols)
            R.id.rbDivide   -> MatrixCalculator.divideMatrices (mat1, mat2, m1Rows, m1Cols)
            else            -> null
        } ?: return

        displayResult(result)
    }

    private fun collectValues(parent: LinearLayout, rows: Int, cols: Int): DoubleArray =
        DoubleArray(rows * cols).also { arr ->
            var k = 0
            for (i in 0 until rows) {
                val row = parent.getChildAt(i) as LinearLayout
                for (j in 0 until cols) {
                    arr[k++] = (row.getChildAt(j) as EditText)
                        .text.toString().toDoubleOrNull() ?: 0.0
                }
            }
        }

    @SuppressLint("DefaultLocale")
    private fun displayResult(data: DoubleArray) {
        llResult.removeAllViews()

        val columns = when (rgOperations.checkedRadioButtonId) {
            R.id.rbMultiply -> m2Cols   // multiply result is m1Rows × m2Cols
            else            -> m1Cols   // all other ops keep m1Cols
        }

        for (i in 0 until m1Rows) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            for (j in 0 until columns) {
                row.addView(TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    text = String.format("%.2f", data[i * columns + j])
                })
            }
            llResult.addView(row)
        }
    }

    /*──────────────────────── helpers ─────────────────────────*/
    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
