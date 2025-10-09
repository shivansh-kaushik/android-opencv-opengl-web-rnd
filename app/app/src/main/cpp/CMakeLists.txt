cmake_minimum_required(VERSION 3.22.1)
project(EdgeDetectionNative)

# Add your native source file
add_library(
    native-lib
    SHARED
    ${CMAKE_CURRENT_SOURCE_DIR}/native-lib.cpp
)

# ============================================================
# ✅ Include path (verified)
# Points to the folder that directly contains 'opencv2'
# ============================================================
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}/../../../../../OpenCV-android-sdk/sdk/native/jni/include
)

# ============================================================
# ✅ Import the prebuilt OpenCV shared library (.so)
# Make sure libopencv_java4.so exists in:
# OpenCV-android-sdk/sdk/native/libs/arm64-v8a/
# ============================================================
add_library(opencv_java4 SHARED IMPORTED)
set_target_properties(opencv_java4 PROPERTIES
    IMPORTED_LOCATION ${CMAKE_CURRENT_SOURCE_DIR}/../../../../../OpenCV-android-sdk/sdk/native/libs/${ANDROID_ABI}/libopencv_java4.so
)

# ============================================================
# ✅ Link OpenCV and Android logging libraries
# ============================================================
target_link_libraries(
    native-lib
    opencv_java4
    log
)
