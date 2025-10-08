package com.example.edgedetectionviewer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Mat
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var previewView: PreviewView
    private var openCVInitialized = false

    companion object {
        init {
            try {
                System.loadLibrary("native-lib")
                Log.i("JNI", "✅ native-lib loaded successfully")
            } catch (e: UnsatisfiedLinkError) {
                Log.e("JNI", "❌ Failed to load native-lib: ${e.message}")
            }
        }
    }

    external fun processFrame(input: Long, output: Long)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Step 1: Initialize OpenCV before using any of its APIs
        openCVInitialized = OpenCVLoader.initDebug()
        if (openCVInitialized) {
            Log.i("OpenCV", "✅ OpenCV initialized successfully")
        } else {
            Log.e("OpenCV", "❌ OpenCV initialization failed!")
        }

        // ✅ Step 2: Set up the camera preview container
        val container = FrameLayout(this)
        previewView = PreviewView(this)
        container.addView(
            previewView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(container)

        // ✅ Step 3: Request camera permission and start camera
        val permissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) startCamera()
            }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().apply {
                setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(executor, FrameAnalyzer())
                }

            val selector = CameraSelector.DEFAULT_BACK_CAMERA
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(this, selector, preview, imageAnalyzer)

            Log.i("CameraX", "📸 Camera started successfully")

        }, ContextCompat.getMainExecutor(this))
    }

    private inner class FrameAnalyzer : ImageAnalysis.Analyzer {
        override fun analyze(imageProxy: ImageProxy) {
            try {
                if (!openCVInitialized) {
                    Log.w("FrameAnalyzer", "⚠️ OpenCV not initialized, skipping frame")
                    imageProxy.close()
                    return
                }

                val bitmap = imageProxyToBitmap(imageProxy)
                val input = Mat()
                val output = Mat()

                Utils.bitmapToMat(bitmap, input)
                processFrame(input.nativeObjAddr, output.nativeObjAddr)
                Utils.matToBitmap(output, bitmap)

            } catch (e: Exception) {
                Log.e("EdgeDetection", "❌ Error during frame analysis: ${e.message}")
            } finally {
                imageProxy.close()
            }
        }

        private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
            val yBuffer = imageProxy.planes[0].buffer
            val uBuffer = imageProxy.planes[1].buffer
            val vBuffer = imageProxy.planes[2].buffer

            val ySize = yBuffer.remaining()
            val uSize = uBuffer.remaining()
            val vSize = vBuffer.remaining()

            val nv21 = ByteArray(ySize + uSize + vSize)
            yBuffer.get(nv21, 0, ySize)
            vBuffer.get(nv21, ySize, vSize)
            uBuffer.get(nv21, ySize + vSize, uSize)

            val yuvImage = YuvImage(
                nv21, ImageFormat.NV21,
                imageProxy.width, imageProxy.height, null
            )
            val out = ByteArrayOutputStream()
            yuvImage.compressToJpeg(
                Rect(0, 0, imageProxy.width, imageProxy.height),
                100, out
            )
            val yuv = out.toByteArray()
            return BitmapFactory.decodeByteArray(yuv, 0, yuv.size)
        }
    }
}
