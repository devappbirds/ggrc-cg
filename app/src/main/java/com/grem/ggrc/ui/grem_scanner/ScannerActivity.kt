package com.grem.ggrc.ui.grem_scanner

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseActivity
import com.grem.ggrc.databinding.ActivityScannerBinding
import com.grem.ggrc.utils.Constants.EXTRA_QR_DATA
import com.grem.ggrc.utils.Constants.FARM
import com.grem.ggrc.utils.Constants.ITEMS_F
import com.grem.ggrc.utils.Constants.ITEMS_H
import com.grem.ggrc.utils.Tools
import com.grem.ggrc.utils.Tools.aspectRatio
import com.grem.ggrc.utils.Tools.convertYuv420888ImageToBitmap
import com.grem.ggrc.utils.Tools.isCameraPermissionGranted
import com.grem.ggrc.utils.Tools.rotateAndCrop
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors


class ScannerActivity : BaseActivity<ScannerViewModel>() {

    companion object {

        const val DESIRED_WIDTH_CROP_PERCENT = 8
        const val DESIRED_HEIGHT_CROP_PERCENT = 74
    }

    private var binding: ActivityScannerBinding? = null
    private var preview: Preview? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var provider: ProcessCameraProvider? = null
    private var cameraSelector: CameraSelector? = null
    private var cameraExecutor: ExecutorService? = null


    private var isScanned: Boolean = false


    private val screenAspectRatio: Int
        get() {
            // Get screen metrics used to setup camera for full screen resolution
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val metrics = getSystemService(WindowManager::class.java).currentWindowMetrics
                aspectRatio(metrics.bounds.width(), metrics.bounds.height())
            } else {
                val metrics =
                    DisplayMetrics().also { binding?.previewView?.display?.getRealMetrics(it) }
                aspectRatio(metrics.widthPixels, metrics.heightPixels)
            }
        }

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (it != null) {
                if (it.containsValue(true)) {
                    openCamera()
                } else {
                    showErrorMessage(getString(R.string.str_error_permission_denied))
                    finish()
                }
            }
        }


    override fun getViewModel(): Class<ScannerViewModel> = ScannerViewModel::class.java

    override fun addObserver() {

        vm.cameraProviderLiveData.observe(this) {
            if (it != null) {
                if (isCameraPermissionGranted()) {
                    provider = it.data
                    openCamera()
                } else {
                    requestPermissions.launch(Tools.appMainPermissions())
                }

            }
        }


    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor?.shutdown()
    }

    private fun openCamera() {
        Handler(Looper.getMainLooper()).post(Runnable {
            bindPreview()
            bindAnalysis()
        })
    }
    private fun bindPreview() {

        if (provider == null) {
            return
        }

        if (preview != null) {
            provider?.unbind(preview)
        }

        preview = binding?.previewView?.display?.rotation?.let { rotation ->
            Preview.Builder()
                .setTargetAspectRatio(screenAspectRatio)
                .setTargetRotation(rotation)
                .build()
        }
        preview?.setSurfaceProvider(binding?.previewView?.surfaceProvider)

        if (preview == null) {
            return
        }

        try {
            cameraSelector?.let {
                provider?.bindToLifecycle(
                    this,
                    it,
                    preview
                )
            }
        } catch (e: IllegalStateException) {
            showErrorMessage(e.message)
        } catch (e: IllegalArgumentException) {
            showErrorMessage(e.message)
        }


    }

    private fun bindAnalysis() {

        val barcodeScanner: BarcodeScanner = BarcodeScanning.getClient()

        if (provider == null) {
            return
        }

        if (imageAnalysis != null) {
            provider?.unbind(imageAnalysis)
        }

        imageAnalysis = binding?.previewView?.display?.rotation?.let { rotation ->
            ImageAnalysis.Builder()
                .setTargetAspectRatio(screenAspectRatio)
                .setTargetRotation(rotation)
                .build()
        }


        cameraExecutor?.let {
            imageAnalysis?.setAnalyzer(
                it
            ) { imageProxy ->
                processImageProxy(barcodeScanner, imageProxy)
            }
        }

        if (imageAnalysis == null) {
            return
        }

        try {
            cameraSelector?.let { provider?.bindToLifecycle(this, it, imageAnalysis) }
        } catch (e: IllegalStateException) {
            showErrorMessage(e.message)
        } catch (e: IllegalArgumentException) {
            showErrorMessage(e.message)
        }
    }

    @SuppressLint("UnsafeOptInUsageError")
    private fun processImageProxy(
        barcodeScanner: BarcodeScanner,
        imageProxy: ImageProxy
    ) {

        //Refer this if you want some customization to selection https://stackoverflow.com/a/65797811/7498767


        val mediaImage = imageProxy.image ?: return
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees

        // We requested a setTargetAspectRatio, but it's not guaranteed that's what the camera
        // stack is able to support, so we calculate the actual ratio from the first frame to
        // know how to appropriately crop the image we want to analyze.

        val imageHeight = mediaImage.height
        val imageWidth = mediaImage.width

        val actualAspectRatio = imageWidth / imageHeight

        val convertImageToBitmap = convertYuv420888ImageToBitmap(mediaImage)
        val cropRect = Rect(0, 0, imageWidth, imageHeight)

        // If the image has a way wider aspect ratio than expected, crop less of the height so we
        // don't end up cropping too much of the image. If the image has a way taller aspect ratio
        // than expected, we don't have to make any changes to our cropping so we don't handle it
        // here.

        val currentCropPercentages = vm.imageCropPercentages.value ?: return
        if (actualAspectRatio > 3) {
            val originalHeightCropPercentage = currentCropPercentages.first
            val originalWidthCropPercentage = currentCropPercentages.second
            vm.imageCropPercentages.value =
                Pair(originalHeightCropPercentage / 2, originalWidthCropPercentage)
        }

        // If the image is rotated by 90 (or 270) degrees, swap height and width when calculating
        // the crop.
        val cropPercentages = vm.imageCropPercentages.value ?: return
        val heightCropPercent = cropPercentages.first
        val widthCropPercent = cropPercentages.second
        val (widthCrop, heightCrop) = when (rotationDegrees) {
            90, 270 -> Pair(heightCropPercent / 100f, widthCropPercent / 100f)
            else -> Pair(widthCropPercent / 100f, heightCropPercent / 100f)
        }

        cropRect.inset(
            (imageWidth * widthCrop / 2).toInt(),
            (imageHeight * heightCrop / 2).toInt()
        )
        val croppedBitmap =
            rotateAndCrop(convertImageToBitmap, rotationDegrees, cropRect)


        val inputImage = InputImage.fromBitmap(croppedBitmap, 0)


        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                if (!isScanned) {
                    barcodes.firstOrNull()?.let { renderBarCode(it) }
                }

            }
            .addOnFailureListener {
                showErrorMessage(it.message ?: it.toString())
            }.addOnCompleteListener {
                // When the image is from CameraX analysis use case, must call ImageProxy.close() on received
                // images when finished using them. Otherwise, new images may not be received or the camera
                // may stall.
                imageProxy.close()
            }

    }

    private fun renderBarCode(barcode: Barcode) {


        if ((barcode.rawValue?.contains(ITEMS_H) == true) && (barcode.rawValue?.contains(ITEMS_F) == true) && (barcode.rawValue?.contains(
                FARM
            ) == true)
        ) {
            setResult(RESULT_OK, Intent().apply { putExtra(EXTRA_QR_DATA, barcode.rawValue) })
            isScanned = true
            finish()

        } else {
            setResult(RESULT_OK, null)
            isScanned = true
            finish()
        }


    }

    override fun initListener() {

    }

    override fun initView() {
        binding = ActivityScannerBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        cameraExecutor = Executors.newSingleThreadExecutor()

        cameraSelector =
            CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build()
    }


}