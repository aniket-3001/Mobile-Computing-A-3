package com.example.matrixcalculator

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.matrixcalculator.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var matrixCalculator: MatrixCalculator
    private var rows = 0
    private var cols = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        matrixCalculator = MatrixCalculator()

        setupUI()
    }

    private fun setupUI() {
        binding.btnSetDimensions.setOnClickListener {
            try {
                rows = binding.etRows.text.toString().toInt()
                cols = binding.etCols.text.toString().toInt()
                setupMatrixInputs()
            } catch (e: NumberFormatException) {
                Toast.makeText(this, "Please enter valid dimensions", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCalculate.setOnClickListener {
            if (rows == 0 || cols == 0) {
                Toast.makeText(this, "Please set matrix dimensions first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val matrix1 = getMatrixValues(binding.llMatrix1)
            val matrix2 = getMatrixValues(binding.llMatrix2)

            val result = when (binding.rgOperations.checkedRadioButtonId) {
                binding.rbAdd.id -> matrixCalculator.addMatrices(matrix1, matrix2, rows, cols)
                binding.rbSubtract.id -> matrixCalculator.subtractMatrices(matrix1, matrix2, rows, cols)
                binding.rbMultiply.id -> {
                    if (binding.etCols2.text.toString().isEmpty()) {
                        Toast.makeText(this, "Please enter columns for second matrix", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    val cols2 = binding.etCols2.text.toString().toInt()
                    matrixCalculator.multiplyMatrices(matrix1, matrix2, rows, cols, cols2)
                }
                else -> return@setOnClickListener
            }

            displayResult(result)
        }
    }

    private fun setupMatrixInputs() {
        binding.llMatrix1.removeAllViews()
        binding.llMatrix2.removeAllViews()

        for (i in 0 until rows) {
            val rowLayout1 = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val rowLayout2 = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            for (j in 0 until cols) {
                val editText1 = EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                    hint = "M1[$i][$j]"
                }

                val editText2 = EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                    hint = "M2[$i][$j]"
                }

                rowLayout1.addView(editText1)
                rowLayout2.addView(editText2)
            }

            binding.llMatrix1.addView(rowLayout1)
            binding.llMatrix2.addView(rowLayout2)
        }
    }

    private fun getMatrixValues(layout: LinearLayout): DoubleArray {
        val values = mutableListOf<Double>()
        for (i in 0 until layout.childCount) {
            val row = layout.getChildAt(i) as LinearLayout
            for (j in 0 until row.childCount) {
                val editText = row.getChildAt(j) as EditText
                values.add(editText.text.toString().toDoubleOrNull() ?: 0.0)
            }
        }
        return values.toDoubleArray()
    }

    private fun displayResult(result: DoubleArray) {
        binding.llResult.removeAllViews()
        var index = 0
        for (i in 0 until rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            for (j in 0 until cols) {
                val textView = TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    text = String.format("%.2f", result[index++])
                    gravity = android.view.Gravity.CENTER
                }
                rowLayout.addView(textView)
            }

            binding.llResult.addView(rowLayout)
        }
    }
}