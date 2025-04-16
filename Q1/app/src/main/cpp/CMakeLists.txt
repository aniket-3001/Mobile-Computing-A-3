# Sets the minimum CMake version required for this project.
cmake_minimum_required(VERSION 3.22.1)

project(matrixcalculator)

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Add Eigen library (if you have an 'eigen' folder inside this same directory)
include_directories(${CMAKE_CURRENT_SOURCE_DIR}/eigen)

add_library(
        matrixcalculator
        SHARED
        matrix_operations.cpp
)

find_library(log-lib log)

target_link_libraries(
        matrixcalculator
        android
        ${log-lib}
        -static-libstdc++
)
