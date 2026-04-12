#!/bin/bash
# HMUS Build Script
# Compiles and runs the Hybrid Memory Universe Simulator

echo "=== HMUS Build ==="

# Create output directory
mkdir -p out

# Compile all Java source files
echo "Compiling..."
find src -name "*.java" | xargs javac -d out -sourcepath src

if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "Running HMUS..."
    java -cp out hmus.Main
else
    echo "Build failed. Check compiler errors above."
fi
