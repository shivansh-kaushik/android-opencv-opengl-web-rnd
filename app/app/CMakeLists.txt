# Minimum required CMake version
cmake_minimum_required(VERSION 3.22.1)

# Project name
project("edgedetectionviewer")

# Include OpenCV headers (adjust path to match your folder)
include_directories(${CMAKE_SOURCE_DIR}/../../OpenCV-android-sdk/sdk/native/jni/include)

# Add native library
add_library(
        native-lib
        SHARED
        src/main/cpp/native-lib.cpp)

# Find Android system log library
find_library(log-lib log)

# Import OpenCV shared library
add_library(opencv_java4 SHARED IMPORTED)
set_target_properties(opencv_java4 PROPERTIES IMPORTED_LOCATION
        ${CMAKE_SOURCE_DIR}/src/main/jniLibs/${ANDROID_ABI}/libopencv_java4.so)

# Link libraries
target_link_libraries(
        native-lib
        ${log-lib}
        opencv_java4)
