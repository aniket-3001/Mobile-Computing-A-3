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

        // Hide the action bar
        supportActionBar?.hide()

        // Inflate the updated layout WITHOUT the top bar
        setContentView(R.layout.activity_main)

        // Find views
        etM1Rows = findViewById(R.id.etM1Rows)
        etM1Cols = findViewById(R.id.etM1Cols)
        etM2Rows = findViewById(R.id.etM2Rows)
        etM2Cols = findViewById(R.id.etM2Cols)
        rgOperations = findViewById(R.id.rgOperations)
        btnSetDimensions = findViewById(R.id.btnSetDimensions)
        btnCalculate = findViewById(R.id.btnCalculate)
        llMatrix1 = findViewById(R.id.llMatrix1)
        llMatrix2 = findViewById(R.id.llMatrix2)
        llResult = findViewById(R.id.llResult)

        // Listeners
        btnSetDimensions.setOnClickListener { onSetDimensions() }
        btnCalculate.setOnClickListener { onCalculate() }
    }

    private fun onSetDimensions() {
        // Clear old fields/results
        llMatrix1.removeAllViews()
        llMatrix2.removeAllViews()
        llResult.removeAllViews()

        // Read dimension inputs
        val strM1Rows = etM1Rows.text.toString()
        val strM1Cols = etM1Cols.text.toString()
        val strM2Rows = etM2Rows.text.toString()
        val strM2Cols = etM2Cols.text.toString()

        if (strM1Rows.isEmpty() || strM1Cols.isEmpty() ||
            strM2Rows.isEmpty() || strM2Cols.isEmpty()) {
            Toast.makeText(this, "Please enter all dimensions", Toast.LENGTH_SHORT).show()
            return
        }

        m1Rows = strM1Rows.toInt()
        m1Cols = strM1Cols.toInt()
        m2Rows = strM2Rows.toInt()
        m2Cols = strM2Cols.toInt()

        // Check selected operation
        when (rgOperations.checkedRadioButtonId) {
            R.id.rbAdd, R.id.rbSubtract -> {
                // Add/Sub require same dimension
                if (m1Rows != m2Rows || m1Cols != m2Cols) {
                    Toast.makeText(this, "For add/sub, both matrices must be the same size", Toast.LENGTH_LONG).show()
                    return
                }
            }
            R.id.rbMultiply -> {
                // Multiply requires M1.cols == M2.rows
                if (m1Cols != m2Rows) {
                    Toast.makeText(this, "For multiply, Matrix1.cols must equal Matrix2.rows", Toast.LENGTH_LONG).show()
                    return
                }
            }
            else -> {
                Toast.makeText(this, "Please select an operation (Add/Sub/Multiply)", Toast.LENGTH_SHORT).show()
                return
            }
        }

        // Dynamically create input fields for Matrix 1
        createMatrixFields(llMatrix1, m1Rows, m1Cols, "M1")

        // Dynamically create input fields for Matrix 2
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

        // DO THE OPERATION (replace with your JNI if desired)
        val result = when (rgOperations.checkedRadioButtonId) {
            R.id.rbAdd      -> addMatrices(mat1, mat2, m1Rows, m1Cols)
            R.id.rbSubtract -> subtractMatrices(mat1, mat2, m1Rows, m1Cols)
            R.id.rbMultiply -> multiplyMatrices(mat1, mat2, m1Rows, m1Cols, m2Cols)
            else -> null
        } ?: return

        // Display result
        displayResult(result)
    }

    private fun collectMatrixValues(parent: LinearLayout, rows: Int, cols: Int): DoubleArray {
        val data = DoubleArray(rows * cols)
        var index = 0
        for (i in 0 until rows) {
            val rowLayout = parent.getChildAt(i) as LinearLayout
            for (j in 0 until cols) {
                val editText = rowLayout.getChildAt(j) as EditText
                data[index++] = editText.text.toString().toDoubleOrNull() ?: 0.0
            }
        }
        return data
    }

    // Example local math methods (use your JNI calls if needed)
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

    private fun multiplyMatrices(
        m1: DoubleArray,
        m2: DoubleArray,
        rows1: Int,
        cols1: Int,
        cols2: Int
    ): DoubleArray {
        // naive approach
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

    @SuppressLint("DefaultLocale")
    private fun displayResult(data: DoubleArray) {
        llResult.removeAllViews()

        // determine shape of result
        val (resRows, resCols) = when (rgOperations.checkedRadioButtonId) {
            R.id.rbMultiply -> Pair(m1Rows, m2Cols)
            else -> Pair(m1Rows, m1Cols) // same shape for add/sub
        }

        for (r in 0 until resRows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            for (c in 0 until resCols) {
                val tv = TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    text = String.format("%.2f", data[r * resCols + c])
                }
                rowLayout.addView(tv)
            }

            llResult.addView(rowLayout)
        }
    }
}
