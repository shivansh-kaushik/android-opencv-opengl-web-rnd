#include <jni.h>
#include <opencv2/core.hpp>
#include <opencv2/imgproc.hpp>

using namespace cv;

extern "C" {

// JNI wrapper: accepts native addresses of input and output Mats
JNIEXPORT void JNICALL
Java_com_example_edgedetectionviewer_MainActivity_processFrame(
        JNIEnv* env, jobject /* this */,
        jlong matAddrIn, jlong matAddrOut, jint lowThreshold, jint highThreshold) {
    Mat &input = *(Mat*) matAddrIn;
    Mat &output = *(Mat*) matAddrOut;

    if (input.empty()) return;

    Mat gray;
    if (input.type() == CV_8UC4) {
        cvtColor(input, gray, COLOR_RGBA2GRAY);
    } else if (input.type() == CV_8UC3) {
        cvtColor(input, gray, COLOR_BGR2GRAY);
    } else {
        input.copyTo(gray);
    }

    // Blur to reduce noise
    Mat blurred;
    GaussianBlur(gray, blurred, Size(5,5), 1.5);

    // Canny edge detector
    Mat edges;
    Canny(blurred, edges, lowThreshold, highThreshold);

    // convert edges to RGBA so Java side can easily display
    Mat edgesRGBA;
    cvtColor(edges, edgesRGBA, COLOR_GRAY2RGBA);

    edgesRGBA.copyTo(output);
}
}
