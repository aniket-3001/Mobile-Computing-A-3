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

        // findViewById calls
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

        btnSetDimensions.setOnClickListener { onSetDimensions() }
        btnCalculate.setOnClickListener { onCalculate() }
    }

    private fun onSetDimensions() {
        llMatrix1.removeAllViews()
        llMatrix2.removeAllViews()
        llResult.removeAllViews()

        val r1 = etM1Rows.text.toString()
        val c1 = etM1Cols.text.toString()
        val r2 = etM2Rows.text.toString()
        val c2 = etM2Cols.text.toString()
        if (r1.isEmpty() || c1.isEmpty() || r2.isEmpty() || c2.isEmpty()) {
            Toast.makeText(this, "Please enter all dimensions", Toast.LENGTH_SHORT).show()
            return
        }

        m1Rows = r1.toInt()
        m1Cols = c1.toInt()
        m2Rows = r2.toInt()
        m2Cols = c2.toInt()

        when (rgOperations.checkedRadioButtonId) {
            R.id.rbAdd, R.id.rbSubtract -> {
                if (m1Rows != m2Rows || m1Cols != m2Cols) {
                    Toast.makeText(
                        this,
                        "For add/sub, both matrices must be the same size",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            }
            R.id.rbMultiply -> {
                if (m1Cols != m2Rows) {
                    Toast.makeText(
                        this,
                        "For multiply, Matrix1.cols must equal Matrix2.rows",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            }
            else -> {
                Toast.makeText(
                    this,
                    "Please select an operation (Add/Sub/Multiply)",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        createMatrixFields(llMatrix1, m1Rows, m1Cols, "M1")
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
                rowLayout.addView(EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    hint = "$label[$i][$j]"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                })
            }
            parent.addView(rowLayout)
        }
    }

    private fun onCalculate() {
        if (rgOperations.checkedRadioButtonId == -1) {
            Toast.makeText(this, "No operation selected", Toast.LENGTH_SHORT).show()
            return
        }

        val mat1 = collectMatrixValues(llMatrix1, m1Rows, m1Cols)
        val mat2 = collectMatrixValues(llMatrix2, m2Rows, m2Cols)

        val result = when (rgOperations.checkedRadioButtonId) {
            R.id.rbAdd      -> MatrixCalculator.addMatrices(mat1, mat2, m1Rows, m1Cols)
            R.id.rbSubtract -> MatrixCalculator.subtractMatrices(mat1, mat2, m1Rows, m1Cols)
            R.id.rbMultiply -> MatrixCalculator.multiplyMatrices(mat1, mat2, m1Rows, m1Cols, m2Cols)
            else            -> null
        } ?: return

        displayResult(result)
    }

    private fun collectMatrixValues(parent: LinearLayout, rows: Int, cols: Int): DoubleArray {
        val data = DoubleArray(rows * cols)
        var idx = 0
        for (i in 0 until rows) {
            val row = parent.getChildAt(i) as LinearLayout
            for (j in 0 until cols) {
                data[idx++] = (row.getChildAt(j) as EditText)
                    .text.toString()
                    .toDoubleOrNull() ?: 0.0
            }
        }
        return data
    }

    @SuppressLint("DefaultLocale")
    private fun displayResult(data: DoubleArray) {
        llResult.removeAllViews()
        val (r, c) = when (rgOperations.checkedRadioButtonId) {
            R.id.rbMultiply -> Pair(m1Rows, m2Cols)
            else            -> Pair(m1Rows, m1Cols)
        }

        for (i in 0 until r) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            for (j in 0 until c) {
                rowLayout.addView(TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    gravity = Gravity.CENTER
                    text = String.format("%.2f", data[i * c + j])
                })
            }
            llResult.addView(rowLayout)
        }
    }
}
