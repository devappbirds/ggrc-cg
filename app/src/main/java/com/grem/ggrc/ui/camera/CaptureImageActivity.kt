package com.grem.ggrc.ui.camera

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.grem.ggrc.databinding.ActivityCaptureImageBinding
import java.io.File

class CaptureImageActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"
    }

    private lateinit var binding: ActivityCaptureImageBinding

    private var imageCapture: ImageCapture? = null

    private lateinit var cameraProvider: ProcessCameraProvider

    private var lensFacing =
        CameraSelector.LENS_FACING_BACK

    private lateinit var imageFile: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityCaptureImageBinding.inflate(layoutInflater)

        setContentView(binding.root)

        imageFile =
            File(
                intent.getStringExtra(EXTRA_IMAGE_PATH)
                    ?: error("Missing image path")
            )

        startCamera()

        binding.ivTakePicture.setOnClickListener {
            capturePhoto()
        }

        binding.ivFacing.setOnClickListener {

            lensFacing =
                if (lensFacing ==
                    CameraSelector.LENS_FACING_BACK
                ) {
                    CameraSelector.LENS_FACING_FRONT
                } else {
                    CameraSelector.LENS_FACING_BACK
                }

            bindCamera()
        }
    }

    private fun startCamera() {

        val providerFuture =
            ProcessCameraProvider.getInstance(this)

        providerFuture.addListener({

            cameraProvider =
                providerFuture.get()

            bindCamera()

        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindCamera() {

        val preview =
            Preview.Builder()
                .build()

        preview.setSurfaceProvider(
            binding.previewView.surfaceProvider
        )

        imageCapture =
            ImageCapture.Builder()
                .setCaptureMode(
                    ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                )
                .build()

        val selector =
            CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

        cameraProvider.unbindAll()

        cameraProvider.bindToLifecycle(
            this,
            selector,
            preview,
            imageCapture
        )
    }

    private fun capturePhoto() {

        val imageCapture =
            imageCapture ?: return

        val outputOptions =
            ImageCapture.OutputFileOptions
                .Builder(imageFile)
                .build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),

            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults:
                    ImageCapture.OutputFileResults
                ) {

                    setResult(RESULT_OK)

                    finish()
                }

                override fun onError(
                    exception:
                    ImageCaptureException
                ) {

                    setResult(RESULT_CANCELED)

                    finish()
                }
            }
        )
    }
}