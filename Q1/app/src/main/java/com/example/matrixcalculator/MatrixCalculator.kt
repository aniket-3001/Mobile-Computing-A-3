package com.example.matrixcalculator

object MatrixCalculator {
    init {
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
        rows1: Int,   // rows of Matrix‑1
        cols1: Int,   // cols of Matrix‑1  == rows of Matrix‑2
        cols2: Int    // cols of Matrix‑2
    ): DoubleArray

    /** Matrix‑1 / Matrix‑2  ≜  Matrix‑1 × (Matrix‑2)⁻¹
     *  Requirements:
     *  • Matrix‑2 must be square (cols2 == rows2 == cols1).
     *  • Matrix‑2 must be invertible.  */
    external fun divideMatrices(
        matrix1: DoubleArray,
        matrix2: DoubleArray,
        rows1: Int,
        cols1: Int     // Matrix‑2 is assumed cols1 × cols1
    ): DoubleArray
}
