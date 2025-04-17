package com.example.matrixcalculator

object MatrixCalculator {
    init {
        // Make sure this matches the name in your CMakeLists (add_library(matrixcalculator …))
        System.loadLibrary("matrixcalculator")
    }

    external fun addMatrices(
        matrix1: DoubleArray,
        matrix2: DoubleArray,
        rows: Int,
        cols: Int
    ): DoubleArray

    external fun subtractMatrices(
        matrix1: DoubleArray,
        matrix2: DoubleArray,
        rows: Int,
        cols: Int
    ): DoubleArray

    external fun multiplyMatrices(
        matrix1: DoubleArray,
        matrix2: DoubleArray,
        rows1: Int,
        cols1: Int,
        cols2: Int
    ): DoubleArray
}
