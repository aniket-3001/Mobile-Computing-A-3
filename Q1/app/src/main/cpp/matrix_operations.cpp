#include <jni.h>
#include <Eigen/Dense>

using namespace Eigen;

/* All matrices are treated as **row‑major** to match the
 * flattened DoubleArray coming from Kotlin (which is row‑major). */
using RowMatrixXd = Matrix<double, Dynamic, Dynamic, RowMajor>;

extern "C" {

/* ───────────────────────── Add ───────────────────────── */
JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_addMatrices(
        JNIEnv *env, jobject,
        jdoubleArray matrix1, jdoubleArray matrix2,
        jint rows, jint cols) {

    auto *a = env->GetDoubleArrayElements(matrix1, nullptr);
    auto *b = env->GetDoubleArrayElements(matrix2, nullptr);

    Map<RowMatrixXd> A(a, rows, cols);
    Map<RowMatrixXd> B(b, rows, cols);
    RowMatrixXd      C = A + B;

    jdoubleArray out = env->NewDoubleArray(rows * cols);
    env->SetDoubleArrayRegion(out, 0, rows * cols, C.data());

    env->ReleaseDoubleArrayElements(matrix1, a, 0);
    env->ReleaseDoubleArrayElements(matrix2, b, 0);
    return out;
}

/* ──────────────────────── Subtract ───────────────────── */
JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_subtractMatrices(
        JNIEnv *env, jobject,
        jdoubleArray matrix1, jdoubleArray matrix2,
        jint rows, jint cols) {

    auto *a = env->GetDoubleArrayElements(matrix1, nullptr);
    auto *b = env->GetDoubleArrayElements(matrix2, nullptr);

    Map<RowMatrixXd> A(a, rows, cols);
    Map<RowMatrixXd> B(b, rows, cols);
    RowMatrixXd      C = A - B;

    jdoubleArray out = env->NewDoubleArray(rows * cols);
    env->SetDoubleArrayRegion(out, 0, rows * cols, C.data());

    env->ReleaseDoubleArrayElements(matrix1, a, 0);
    env->ReleaseDoubleArrayElements(matrix2, b, 0);
    return out;
}

/* ─────────────────────── Multiply ────────────────────── */
JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_multiplyMatrices(
        JNIEnv *env, jobject,
        jdoubleArray matrix1, jdoubleArray matrix2,
        jint rows1, jint cols1, jint cols2) {

    auto *a = env->GetDoubleArrayElements(matrix1, nullptr);
    auto *b = env->GetDoubleArrayElements(matrix2, nullptr);

    Map<RowMatrixXd> A(a, rows1, cols1);   // rows1 × cols1
    Map<RowMatrixXd> B(b, cols1, cols2);   // cols1 × cols2
    RowMatrixXd      C = A * B;            // rows1 × cols2

    jdoubleArray out = env->NewDoubleArray(rows1 * cols2);
    env->SetDoubleArrayRegion(out, 0, rows1 * cols2, C.data());

    env->ReleaseDoubleArrayElements(matrix1, a, 0);
    env->ReleaseDoubleArrayElements(matrix2, b, 0);
    return out;
}

/* ──────────────────────── Divide ───────────────────────
 * C = A × B⁻¹  (A = rows1×cols1, B = cols1×cols1, square & invertible)
 * If B is singular, the function returns a matrix filled with NaNs.
 */
JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_divideMatrices(
        JNIEnv *env, jobject,
        jdoubleArray matrix1, jdoubleArray matrix2,
        jint rows1, jint cols1) {

    auto *a = env->GetDoubleArrayElements(matrix1, nullptr);
    auto *b = env->GetDoubleArrayElements(matrix2, nullptr);

    Map<RowMatrixXd> A(a, rows1, cols1);
    Map<RowMatrixXd> B(b, cols1, cols1);

    RowMatrixXd C(rows1, cols1);

    FullPivLU<RowMatrixXd> lu(B);
    if (!lu.isInvertible()) {
        C.setConstant(std::numeric_limits<double>::quiet_NaN());
    } else {
        C = A * B.inverse();   // correct order
    }

    jdoubleArray out = env->NewDoubleArray(rows1 * cols1);
    env->SetDoubleArrayRegion(out, 0, rows1 * cols1, C.data());

    env->ReleaseDoubleArrayElements(matrix1, a, 0);
    env->ReleaseDoubleArrayElements(matrix2, b, 0);
    return out;
}

}  // extern "C"
