# Mobile Computing Assignment 3

This repository contains two Android applications:

## Question 1: Matrix Calculator

A matrix calculator application that performs basic matrix operations using native C++ code with Eigen library integration. The application supports:

- Matrix addition
- Matrix subtraction
- Matrix multiplication
- Matrix division (A × B⁻¹)

### Implementation Details:
- Uses JNI (Java Native Interface) to call C++ code from Kotlin
- Leverages the Eigen C++ library for efficient matrix operations
- Implements row-major matrix storage to match Kotlin's array layout
- Handles matrix operations with proper error checking and validation
- Provides a user-friendly interface for matrix input and result display

### Screenshots:
![Q1 Screenshot 1](images/Q1_1.jpg)
![Q1 Screenshot 2](images/Q1_2.jpg)

## Question 2: WiFi Signal Strength Tracker

An application that tracks and visualizes WiFi signal strength (RSSI) across different locations. The app:

- Scans WiFi networks at regular intervals
- Collects signal strength data for multiple locations
- Displays a matrix visualization of the collected data
- Shows statistics like min, max, and average RSSI values

### Implementation Details:
- Uses Android's WifiManager for WiFi scanning
- Implements a 100×3 matrix structure (rows = samples, columns = locations)
- Provides real-time signal strength monitoring
- Features a modern Material Design UI using Jetpack Compose
- Handles location permissions and WiFi state management
- Visualizes data in a tabular format with color-coded cells

### Matrix Structure:
- Rows represent individual samples (0-99)
- Columns represent different locations
- Each cell contains the RSSI value in dBm
- Missing samples are represented with -100 dBm

### Screenshots:
![Q2 Screenshot 1](images/Q2_1.jpg)
![Q2 Screenshot 2](images/Q2_2.jpg)

## Getting Started

1. Clone the repository
2. Open the project in Android Studio
3. Build and run the application

## Requirements
- Android Studio
- Android SDK
- Android device or emulator with WiFi capabilities (for Q2)