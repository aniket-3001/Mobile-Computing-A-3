package com.example.matrixcalculator

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etM1Rows: EditText
    private lateinit var etM1Cols: EditText
    private lateinit var etM2Rows: EditText
    private lateinit var etM2Cols: EditText
    private lateinit var rgOperations: RadioGroup
    private lateinit var rbAdd: RadioButton
    private lateinit var rbSubtract: RadioButton
    private lateinit var rbMultiply: RadioButton
    private lateinit var btnSetDimensions: Button
    private lateinit var btnCalculate: Button
    private lateinit var llMatrix1: LinearLayout
    private lateinit var llMatrix2: LinearLayout
    private lateinit var llResult: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make sure we're inflating the EXACT layout above:
        setContentView(R.layout.activity_main)

        // Wire up the views
        etM1Rows = findViewById(R.id.etM1Rows)
        etM1Cols = findViewById(R.id.etM1Cols)
        etM2Rows = findViewById(R.id.etM2Rows)
        etM2Cols = findViewById(R.id.etM2Cols)
        rgOperations = findViewById(R.id.rgOperations)
        rbAdd = findViewById(R.id.rbAdd)
        rbSubtract = findViewById(R.id.rbSubtract)
        rbMultiply = findViewById(R.id.rbMultiply)
        btnSetDimensions = findViewById(R.id.btnSetDimensions)
        btnCalculate = findViewById(R.id.btnCalculate)
        llMatrix1 = findViewById(R.id.llMatrix1)
        llMatrix2 = findViewById(R.id.llMatrix2)
        llResult = findViewById(R.id.llResult)

        // Set up click listeners
        btnSetDimensions.setOnClickListener { onSetDimensions() }
        btnCalculate.setOnClickListener { onCalculate() }
    }

    private var m1Rows = 0
    private var m1Cols = 0
    private var m2Rows = 0
    private var m2Cols = 0

    private fun onSetDimensions() {
        // Clear old views
        llMatrix1.removeAllViews()
        llMatrix2.removeAllViews()
        llResult.removeAllViews()

        // Get dimension inputs
        val strM1R = etM1Rows.text.toString()
        val strM1C = etM1Cols.text.toString()
        val strM2R = etM2Rows.text.toString()
        val strM2C = etM2Cols.text.toString()

        if (strM1R.isEmpty() || strM1C.isEmpty() || strM2R.isEmpty() || strM2C.isEmpty()) {
            Toast.makeText(this, "Please enter all dimensions", Toast.LENGTH_SHORT).show()
            return
        }

        m1Rows = strM1R.toInt()
        m1Cols = strM1C.toInt()
        m2Rows = strM2R.toInt()
        m2Cols = strM2C.toInt()

        // Operation checks
        when (rgOperations.checkedRadioButtonId) {
            rbAdd.id, rbSubtract.id -> {
                if (m1Rows != m2Rows || m1Cols != m2Cols) {
                    Toast.makeText(this, "Add/Sub needs the same matrix dimensions", Toast.LENGTH_SHORT).show()
                    return
                }
            }
            rbMultiply.id -> {
                if (m1Cols != m2Rows) {
                    Toast.makeText(this, "Multiply needs M1.cols = M2.rows", Toast.LENGTH_SHORT).show()
                    return
                }
            }
            else -> {
                Toast.makeText(this, "Please select an operation", Toast.LENGTH_SHORT).show()
                return
            }
        }

        // Create input fields for Matrix 1
        createMatrixFields(llMatrix1, m1Rows, m1Cols, "M1")

        // Create input fields for Matrix 2
        createMatrixFields(llMatrix2, m2Rows, m2Cols, "M2")
    }

    private fun createMatrixFields(parent: LinearLayout, rows: Int, cols: Int, label: String) {
        for (i in 0 until rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            for (j in 0 until cols) {
                val editText = EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    hint = "$label[$i][$j]"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                }
                rowLayout.addView(editText)
            }
            parent.addView(rowLayout)
        }
    }

    private fun onCalculate() {
        if (rgOperations.checkedRadioButtonId == -1) {
            Toast.makeText(this, "No operation selected", Toast.LENGTH_SHORT).show()
            return
        }

        // Gather matrix data
        val mat1 = collectMatrixValues(llMatrix1, m1Rows, m1Cols)
        val mat2 = collectMatrixValues(llMatrix2, m2Rows, m2Cols)

        // This is where you'd call your native code or do the operation in Kotlin
        val result = when (rgOperations.checkedRadioButtonId) {
            rbAdd.id -> addMatrices(mat1, mat2, m1Rows, m1Cols)
            rbSubtract.id -> subtractMatrices(mat1, mat2, m1Rows, m1Cols)
            rbMultiply.id -> multiplyMatrices(mat1, mat2, m1Rows, m1Cols, m2Cols)
            else -> null
        } ?: return

        // Show result
        displayResult(result)
    }

    // Example placeholders (use your JNI calls if needed)
    private fun addMatrices(m1: DoubleArray, m2: DoubleArray, rows: Int, cols: Int): DoubleArray {
        val out = DoubleArray(rows * cols)
        for (i in out.indices) {
            out[i] = m1[i] + m2[i]
        }
        return out
    }

    private fun subtractMatrices(m1: DoubleArray, m2: DoubleArray, rows: Int, cols: Int): DoubleArray {
        val out = DoubleArray(rows * cols)
        for (i in out.indices) {
            out[i] = m1[i] - m2[i]
        }
        return out
    }

    private fun multiplyMatrices(m1: DoubleArray, m2: DoubleArray,
                                 rows1: Int, cols1: Int, cols2: Int): DoubleArray {
        // Simple naive multiply
        val out = DoubleArray(rows1 * cols2)
        for (r in 0 until rows1) {
            for (c in 0 until cols2) {
                var sum = 0.0
                for (k in 0 until cols1) {
                    sum += m1[r * cols1 + k] * m2[k * cols2 + c]
                }
                out[r * cols2 + c] = sum
            }
        }
        return out
    }

    private fun collectMatrixValues(parent: LinearLayout, rows: Int, cols: Int): DoubleArray {
        val result = DoubleArray(rows * cols)
        var index = 0
        for (i in 0 until rows) {
            val rowLayout = parent.getChildAt(i) as LinearLayout
            for (j in 0 until cols) {
                val editText = rowLayout.getChildAt(j) as EditText
                result[index++] = editText.text.toString().toDoubleOrNull() ?: 0.0
            }
        }
        return result
    }

    private fun displayResult(data: DoubleArray) {
        llResult.removeAllViews()

        // Determine shape of result
        val resultRows: Int
        val resultCols: Int
        when (rgOperations.checkedRadioButtonId) {
            rbMultiply.id -> {
                resultRows = m1Rows
                resultCols = m2Cols
            }
            else -> {
                resultRows = m1Rows
                resultCols = m1Cols
            }
        }

        var idx = 0
        for (r in 0 until resultRows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            for (c in 0 until resultCols) {
                val tv = TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    text = String.format("%.2f", data[idx++])
                }
                rowLayout.addView(tv)
            }
            llResult.addView(rowLayout)
        }
    }
}
