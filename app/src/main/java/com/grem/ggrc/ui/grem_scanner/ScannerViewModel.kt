package com.grem.ggrc.ui.grem_scanner

import android.app.Application
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.grem.ggrc.ui.grem_scanner.ScannerActivity.Companion.DESIRED_HEIGHT_CROP_PERCENT
import com.grem.ggrc.ui.grem_scanner.ScannerActivity.Companion.DESIRED_WIDTH_CROP_PERCENT
import com.grem.ggrc.utils.Resource
import java.util.concurrent.ExecutionException

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    val imageCropPercentages = MutableLiveData<Pair<Int, Int>>()
        .apply { value = Pair(DESIRED_HEIGHT_CROP_PERCENT, DESIRED_WIDTH_CROP_PERCENT) }

    private val _cameraProviderLiveData by lazy { MutableLiveData<Resource<ProcessCameraProvider>>() }

    // Handle any errors (including cancellation) here.
    val cameraProviderLiveData: LiveData<Resource<ProcessCameraProvider>>
        get() {
            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(getApplication())
            cameraProviderFuture.addListener(
                {
                    try {
                        _cameraProviderLiveData.postValue(Resource.Success(cameraProviderFuture.get()))
                    } catch (e: ExecutionException) {
                        _cameraProviderLiveData.postValue(
                            Resource.Error(
                                e.message ?: e.toString(),
                                -1
                            )
                        )
                    } catch (e: InterruptedException) {
                        _cameraProviderLiveData.postValue(
                            Resource.Error(
                                e.message ?: e.toString(),
                                -1
                            )
                        )
                    }
                },
                ContextCompat.getMainExecutor(getApplication())
            )

            return _cameraProviderLiveData
        }

}