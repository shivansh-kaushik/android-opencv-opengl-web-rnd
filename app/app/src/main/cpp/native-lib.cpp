#include <jni.h>
#include <opencv2/opencv.hpp>

using namespace cv;

extern "C"
JNIEXPORT void JNICALL
Java_com_example_edgedetectionviewer_MainActivity_processFrame(
        JNIEnv *env,
jobject /* this */,
jlong inputAddr,
        jlong outputAddr) {

Mat &input = *(Mat *) inputAddr;
Mat &output = *(Mat *) outputAddr;

cvtColor(input, output, COLOR_RGBA2GRAY);
Canny(output, output, 80, 150);
}
