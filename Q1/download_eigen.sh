#!/bin/bash

# Create cpp directory if it doesn't exist
mkdir -p app/src/main/cpp/eigen

# Download Eigen
curl -L https://gitlab.com/libeigen/eigen/-/archive/3.4.0/eigen-3.4.0.tar.gz | tar xz -C app/src/main/cpp/eigen --strip-components=1 