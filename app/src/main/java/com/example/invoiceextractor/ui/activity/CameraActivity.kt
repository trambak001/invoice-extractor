package com.example.invoiceextractor.ui.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.example.invoiceextractor.R
import com.example.invoiceextractor.ui.viewmodel.InvoiceViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * CameraActivity handles invoice photo capture using CameraX.
 * Displays camera preview and captures images which are then processed for OCR.
 *
 * Uses modern CameraX API (replaces deprecated Camera API).
 */
@AndroidEntryPoint
class CameraActivity : AppCompatActivity() {

    private val viewModel: InvoiceViewModel by viewModels()
    private lateinit var previewView: PreviewView
    private lateinit var captureButton: Button
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        previewView = findViewById(R.id.camera_preview)
        captureButton = findViewById(R.id.btn_capture)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Request camera permission if needed
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        // Set up capture button listener
        captureButton.setOnClickListener {
            captureImage()
        }
    }

    /**
     * Initialize and start the camera preview.
     */
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            // Preview use case
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

            // Image capture use case
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            // Select back camera
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()

                // Bind use cases to camera
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                // Log error if camera binding fails
            }

        }, ContextCompat.getMainExecutor(this))
    }

    /**
     * Capture image from camera and save to temp file.
     * Then process for OCR extraction.
     */
    private fun captureImage() {
        val imageCapture = imageCapture ?: return

        val outputFile = File.createTempFile("invoice_", ".jpg", cacheDir)
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        imageCapture.takePicture(
            outputOptions,
            cameraExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    // Image saved, process it
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        this@CameraActivity,
                        "${packageName}.fileprovider",
                        outputFile
                    )
                    viewModel.processInvoiceImage(uri)

                    // Return to main activity with result
                    val result = Intent().apply {
                        putExtra("INVOICE_CAPTURED", true)
                    }
                    setResult(RESULT_OK, result)
                    finish()
                }

                override fun onError(exc: ImageCaptureException) {
                    // Log error
                }
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
