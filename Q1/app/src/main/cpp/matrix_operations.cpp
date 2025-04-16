#include <jni.h>
#include <string>
#include <vector>
#include <Eigen/Dense>

using namespace Eigen;

extern "C" {

[[maybe_unused]] JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_addMatrices(
        JNIEnv *env,
        jobject /* this */,
        jdoubleArray matrix1,
        jdoubleArray matrix2,
        jint rows,
        jint cols) {

    jdouble *matrix1Elements = env->GetDoubleArrayElements(matrix1, nullptr);
    jdouble *matrix2Elements = env->GetDoubleArrayElements(matrix2, nullptr);

    Map<MatrixXd> mat1(matrix1Elements, rows, cols);
    Map<MatrixXd> mat2(matrix2Elements, rows, cols);

    MatrixXd result = mat1 + mat2;

    jdoubleArray resultArray = env->NewDoubleArray(rows * cols);
    env->SetDoubleArrayRegion(resultArray, 0, rows * cols, result.data());

    env->ReleaseDoubleArrayElements(matrix1, matrix1Elements, 0);
    env->ReleaseDoubleArrayElements(matrix2, matrix2Elements, 0);

    return resultArray;
}

[[maybe_unused]] JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_subtractMatrices(
        JNIEnv *env,
        jobject /* this */,
        jdoubleArray matrix1,
        jdoubleArray matrix2,
        jint rows,
        jint cols) {

    jdouble *matrix1Elements = env->GetDoubleArrayElements(matrix1, nullptr);
    jdouble *matrix2Elements = env->GetDoubleArrayElements(matrix2, nullptr);

    Map<MatrixXd> mat1(matrix1Elements, rows, cols);
    Map<MatrixXd> mat2(matrix2Elements, rows, cols);

    MatrixXd result = mat1 - mat2;

    jdoubleArray resultArray = env->NewDoubleArray(rows * cols);
    env->SetDoubleArrayRegion(resultArray, 0, rows * cols, result.data());

    env->ReleaseDoubleArrayElements(matrix1, matrix1Elements, 0);
    env->ReleaseDoubleArrayElements(matrix2, matrix2Elements, 0);

    return resultArray;
}

[[maybe_unused]] JNIEXPORT jdoubleArray JNICALL
Java_com_example_matrixcalculator_MatrixCalculator_multiplyMatrices(
        JNIEnv *env,
        jobject /* this */,
        jdoubleArray matrix1,
        jdoubleArray matrix2,
        jint rows1,
        jint cols1,
        jint cols2) {

    jdouble *matrix1Elements = env->GetDoubleArrayElements(matrix1, nullptr);
    jdouble *matrix2Elements = env->GetDoubleArrayElements(matrix2, nullptr);

    // mat1 is rows1 x cols1
    Map<MatrixXd> mat1(matrix1Elements, rows1, cols1);
    // mat2 is cols1 x cols2
    Map<MatrixXd> mat2(matrix2Elements, cols1, cols2);

    MatrixXd result = mat1 * mat2; // dimension => rows1 x cols2

    jdoubleArray resultArray = env->NewDoubleArray(rows1 * cols2);
    env->SetDoubleArrayRegion(resultArray, 0, rows1 * cols2, result.data());

    env->ReleaseDoubleArrayElements(matrix1, matrix1Elements, 0);
    env->ReleaseDoubleArrayElements(matrix2, matrix2Elements, 0);

    return resultArray;
}

}
