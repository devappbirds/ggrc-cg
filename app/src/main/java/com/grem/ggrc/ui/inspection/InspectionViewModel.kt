package com.grem.ggrc.ui.inspection

import android.app.Application
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.graphics.*
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grem.ggrc.BuildConfig
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.model.GremResponse
import com.grem.ggrc.model.QrData
import com.grem.ggrc.model.inspection.*
import com.grem.ggrc.utils.Constants
import com.grem.ggrc.utils.Constants.NAVIGATION_OPERATION_BACK
import com.grem.ggrc.utils.Constants.NAVIGATION_OPERATION_NEXT
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.getCurrentDate
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.size
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import java.io.*
import java.util.*
import javax.inject.Inject


@HiltViewModel
class InspectionViewModel @Inject constructor(
    private val application: Application, private val repository: InspectionRepository
) : ViewModel() {

    private val _navigationLiveData by lazy { MutableLiveData<Int>() }
    val navigationLiveData: LiveData<Int>
        get() = _navigationLiveData

    fun onNextPress() = viewModelScope.launch {
        _navigationLiveData.postValue(NAVIGATION_OPERATION_NEXT)
        delay(500)
        _navigationLiveData.postValue(null)
    }

    fun onBackPress() = viewModelScope.launch {
        _navigationLiveData.postValue(NAVIGATION_OPERATION_BACK)
        delay(500)
        _navigationLiveData.postValue(null)
    }

    private val _inspectionLiveData by lazy { MutableLiveData<Resource<InspectionEntity>>() }
    val inspectionEntityLiveData: LiveData<Resource<InspectionEntity>>
        get() = _inspectionLiveData

    fun getInspection(regNo: String,isSubmitted: Boolean) = viewModelScope.launch {
        _inspectionLiveData.postValue(Resource.Loading())
        val inspectionEntity = repository.getInspectionsDao().getInspection(regNo, isSubmitted)
        if (inspectionEntity != null) {
            _inspectionLiveData.postValue(Resource.Success(inspectionEntity))
        } else {
            _inspectionLiveData.postValue(Resource.Error("No Inspection found with $regNo.", -1))
        }

        delay(500) //Without delay it skipping Resource.Success
        _insertInspectionLiveData.postValue(null)
    }

    fun setInspection(inspectionEntity: InspectionEntity) = viewModelScope.launch {
        if (inspectionEntity != null) {
            _inspectionLiveData.postValue(Resource.Success(inspectionEntity))
        }
    }

    fun getInspectionFromQr(qrJson: String) = viewModelScope.launch {
        _inspectionLiveData.postValue(Resource.Loading())

        try {
            val qrData = Gson().fromJson(qrJson, QrData::class.java)

            val regNo = qrData?.farm?.regNo

            if (regNo != null) {
                val inspectionEntity = repository.getInspectionsDao().getInspection(regNo, false)

                if (inspectionEntity != null) {
                    _inspectionLiveData.postValue(Resource.Success(inspectionEntity))
                } else {

                    val applicationType = qrData.farm?.applicationType
                    val skipTrialRun = qrData.farm?.skipTrialRun

                    _inspectionLiveData.postValue(
                        Resource.Success(
                            InspectionEntity(
                                regNo = regNo,
                                inspection = Inspection(
                                    uploadId = UUID.randomUUID().toString(),
                                    tpiaCode = qrData.farm?.tpiaCode,
                                    farm = qrData.farm,
                                    details = InspectionDetails(
                                        apkVersion = BuildConfig.VERSION_NAME,
                                        trials = arrayListOf(Trial()),
                                        items = qrData.items,
                                        photos = arrayListOf()
                                    )
                                ),
                                inspectionForms = getInspectionForms(applicationType, skipTrialRun)
                            )
                        )
                    )
                }
            } else {
                _inspectionLiveData.postValue(
                    Resource.Error(
                        "Something went wrong. - No \"RegNo\" found", -1
                    )
                )
            }

        } catch (jse: JsonSyntaxException) {
            _inspectionLiveData.postValue(Resource.Error(jse.message, -1))
        }

        _insertInspectionLiveData.postValue(null)
    }

    private val _inspectionsLiveData by lazy { MutableLiveData<Resource<List<InspectionEntity>>>() }
    val inspectionsEntityLiveData: LiveData<Resource<List<InspectionEntity>>>
        get() = _inspectionsLiveData

    fun getInspections(isSubmitted: Boolean) = viewModelScope.launch {
        _inspectionsLiveData.postValue(Resource.Loading())
        try {
            val inspections = repository.getInspectionsDao().getInspections(isSubmitted)

            _inspectionsLiveData.postValue(Resource.Success(inspections))

        } catch (sqle: SQLiteException) {
            _inspectionsLiveData.postValue(Resource.Error(sqle.message, -1))
        }

        delay(500) //Without delay it skipping Resource.Success
        _inspectionsLiveData.postValue(null)

    }

    private fun getInspectionForms(
        applicationType: String?, skipTrialRun: Boolean?
    ): ArrayList<InspectionForm> {
        return when {
            applicationType?.equals(
                Constants.INSPECTION_TYPE_SPRINKLER, true
            ) == true -> {
                arrayListOf(
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_INFO),
                    //InspectionForm(Constants.INSPECTION_SCREEN_FARM_HEAD),
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_FIELD),
                    InspectionForm(Constants.INSPECTION_SCREEN_PHOTO)
                )
            }
            applicationType?.equals(
                Constants.INSPECTION_TYPE_MINI_SPRINKLER, true
            ) == true -> {
                arrayListOf(
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_INFO),
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_HEAD),
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_FIELD),
                    InspectionForm(Constants.INSPECTION_SCREEN_TRIAL_RUN, skipTrialRun == true),
                    InspectionForm(Constants.INSPECTION_SCREEN_PHOTO)
                )

            }

            applicationType?.equals(Constants.INSPECTION_TYPE_DRIP, true) == true -> {
                arrayListOf(
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_INFO),
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_HEAD),
                    InspectionForm(Constants.INSPECTION_SCREEN_FARM_FIELD),
                    InspectionForm(
                        Constants.INSPECTION_SCREEN_TRIAL_RUN, skipTrialRun == true
                    ),
                    InspectionForm(Constants.INSPECTION_SCREEN_PHOTO)
                )
            }
            else -> {
                arrayListOf()
            }

        }
    }


    private val _insertInspectionLiveData by lazy { MutableLiveData<Resource<Long>>() }
    val insertInspectionLiveData: LiveData<Resource<Long>>
        get() = _insertInspectionLiveData

    fun insertInspection(isSubmitted: Boolean = false) = viewModelScope.launch {

        /** This function will insert/update the currently selected inspection.*/

        _insertInspectionLiveData.postValue(Resource.Loading())

        try {
            inspectionEntityLiveData.value?.data?.let {
                _insertInspectionLiveData.postValue(
                    Resource.Success(
                        repository.getInspectionsDao().insertInspection(it.apply {
                            this.isSubmitted = isSubmitted
                            this.savedDateTime = getCurrentDate("dd-MMM-yyyy hh:mm a")
                        })
                    )
                )
            }

        } catch (sqle: SQLiteException) {
            _insertInspectionLiveData.postValue(Resource.Error(sqle.message, -1))
        }

    }

    private val _compressImgLiveData by lazy { MutableLiveData<Resource<File>>() }
    val compressImgLiveData: LiveData<Resource<File>>
        get() = _compressImgLiveData

    fun compressImg(imageFile: File) = viewModelScope.launch {
      /*  _compressImgLiveData.postValue(Resource.Loading())
        val filePath: String = getRealPathFromURI(Uri.fromFile(imageFile), context = context)!!
        var scaledBitmap: Bitmap? = null

        val options = BitmapFactory.Options()

//      by setting this field as true, the actual bitmap pixels are not loaded in the memory. Just the bounds are loaded. If
//      you try the use the bitmap here, you will get null.

//      by setting this field as true, the actual bitmap pixels are not loaded in the memory. Just the bounds are loaded. If
//      you try the use the bitmap here, you will get null.
        options.inJustDecodeBounds = true
        var bmp = BitmapFactory.decodeFile(filePath, options)

        var actualHeight = options.outHeight
        var actualWidth = options.outWidth

//      max Height and width values of the compressed image is taken as 816x612


//      max Height and width values of the compressed image is taken as 816x612
        val maxHeight = 816.0f
        val maxWidth = 612.0f
        var imgRatio = (actualWidth / actualHeight).toFloat()
        val maxRatio = maxWidth / maxHeight

//      width and height values are set maintaining the aspect ratio of the image


//      width and height values are set maintaining the aspect ratio of the image
        if (actualHeight > maxHeight || actualWidth > maxWidth) {
            if (imgRatio < maxRatio) {
                imgRatio = maxHeight / actualHeight
                actualWidth = (imgRatio * actualWidth).toInt()
                actualHeight = maxHeight.toInt()
            } else if (imgRatio > maxRatio) {
                imgRatio = maxWidth / actualWidth
                actualHeight = (imgRatio * actualHeight).toInt()
                actualWidth = maxWidth.toInt()
            } else {
                actualHeight = maxHeight.toInt()
                actualWidth = maxWidth.toInt()
            }
        }

//      setting inSampleSize value allows to load a scaled down version of the original image


//      setting inSampleSize value allows to load a scaled down version of the original image
        options.inSampleSize = calculateInSampleSize(options, actualWidth, actualHeight)

//      inJustDecodeBounds set to false to load the actual bitmap

//      inJustDecodeBounds set to false to load the actual bitmap
        options.inJustDecodeBounds = false

//      this options allow android to claim the bitmap memory if it runs low on memory

//      this options allow android to claim the bitmap memory if it runs low on memory
        options.inPurgeable = true
        options.inInputShareable = true
        options.inTempStorage = ByteArray(16 * 1024)

        try {
//          load the bitmap from its path
            bmp = BitmapFactory.decodeFile(filePath, options)
        } catch (exception: OutOfMemoryError) {
            exception.printStackTrace()
        }
        try {
            scaledBitmap = Bitmap.createBitmap(actualWidth, actualHeight, Bitmap.Config.ARGB_8888)
        } catch (exception: OutOfMemoryError) {
            exception.printStackTrace()
        }

        val ratioX = actualWidth / options.outWidth.toFloat()
        val ratioY = actualHeight / options.outHeight.toFloat()
        val middleX = actualWidth / 2.0f
        val middleY = actualHeight / 2.0f

        val scaleMatrix = Matrix()
        scaleMatrix.setScale(ratioX, ratioY, middleX, middleY)

        val canvas = Canvas(scaledBitmap!!)
        canvas.setMatrix(scaleMatrix)
        canvas.drawBitmap(
            bmp,
            middleX - bmp.width / 2,
            middleY - bmp.height / 2,
            Paint(Paint.FILTER_BITMAP_FLAG)
        )

//      check the rotation of the image and display it properly

//      check the rotation of the image and display it properly
        val exif: ExifInterface
        try {
            exif = ExifInterface(filePath)
            val orientation: Int = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION, 0
            )
            Log.d("EXIF", "Exif: $orientation")
            val matrix = Matrix()
            if (orientation == 6) {
                matrix.postRotate(90f)
                Log.d("EXIF", "Exif: $orientation")
            } else if (orientation == 3) {
                matrix.postRotate(180f)
                Log.d("EXIF", "Exif: $orientation")
            } else if (orientation == 8) {
                matrix.postRotate(270f)
                Log.d("EXIF", "Exif: $orientation")
            }
            scaledBitmap = Bitmap.createBitmap(
                scaledBitmap!!, 0, 0,
                scaledBitmap.width, scaledBitmap.height, matrix,
                true
            )
        } catch (e: IOException) {
            e.printStackTrace()
        }

        var out: FileOutputStream? = null
        val filename: String = getFilename()
        try {
            out = FileOutputStream(filename)

//          write the compressed bitmap at the destination specified by filename.
            scaledBitmap!!.compress(Bitmap.CompressFormat.JPEG, 80, out)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            _compressImgLiveData.postValue(Resource.Error(e.localizedMessage, -1))
        }
        _compressImgLiveData.postValue(Resource.Success(targetDestination))*/

       /* return filename */

        _compressImgLiveData.postValue(Resource.Loading())
        try {
            val compressedFile =
                Compressor.compress(application.applicationContext, imageFile) {
                    size(maxFileSize = 300000 /*300KB*/, stepSize = 50)
                }
            _compressImgLiveData.postValue(Resource.Success(compressedFile))
            val targetDestination = compressedFile.copyTo(
                imageFile, true
            ) //Copy and replace temp image with compressed image.
            compressedFile.delete() //Delete compressed image from cached folder.
            _compressImgLiveData.postValue(Resource.Success(targetDestination))
        } catch (e: Exception) {
            e.printStackTrace()
            _compressImgLiveData.postValue(Resource.Error(e.localizedMessage, -1))
        }
    }
    private fun getRealPathFromURI(uri: Uri, context: Context): String? {
        val returnUri: Uri = uri
        val returnCursor: Cursor? =
            context.getContentResolver().query(returnUri, null, null, null, null)
        val nameIndex: Int = returnCursor!!.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex: Int = returnCursor!!.getColumnIndex(OpenableColumns.SIZE)
        returnCursor.moveToFirst()
        val name: String = returnCursor.getString(nameIndex)
        val size = java.lang.Long.toString(returnCursor.getLong(sizeIndex))
        val file: File = File(context.getFilesDir(), name)
        try {
            val inputStream: InputStream = context.getContentResolver().openInputStream(uri)!!
            val outputStream = FileOutputStream(file)
            var read = 0
            val maxBufferSize = 1 * 1024 * 1024
            val bytesAvailable: Int = inputStream.available()

            //int bufferSize = 1024;
            val bufferSize = Math.min(bytesAvailable, maxBufferSize)
            val buffers = ByteArray(bufferSize)
            while (inputStream.read(buffers).also { read = it } != -1) {
                outputStream.write(buffers, 0, read)
            }
            Log.e("File Size", "Size " + file.length())
            inputStream.close()
            outputStream.close()
            Log.e("File Path", "Path " + file.path)
            Log.e("File Size", "Size " + file.length())
        } catch (e: Exception) {
            Log.e("Exception", e.message!!)
        }
        return file.path
    }
    private var retryUploadCount = 0
    private val _uploadImgLiveData by lazy { MutableLiveData<Resource<GremResponse<Photo>>>() }
    val uploadImgLiveData: LiveData<Resource<GremResponse<Photo>>>
        get() = _uploadImgLiveData

    private fun _uploadPhoto(
        token: String,
        uploadId: MultipartBody.Part,
        typeId: MultipartBody.Part,
        regNo: MultipartBody.Part,
        farmerPhoto: MultipartBody.Part
    ) = viewModelScope.launch {
        _uploadImgLiveData.postValue(Resource.Loading())

        val response = repository.uploadPhoto(token, uploadId, typeId, regNo, farmerPhoto)

        if (response.isSuccessful) {
            response.body()?.let {
                retryUploadCount = 0 //once upload reset the count to 0.
                _uploadImgLiveData.postValue(Resource.Success(it))

            }
        } else {
            if (retryUploadCount < 3 /*Make 3 more attempts after a fail attempt*/) {
                retryUploadCount++
                _uploadImgLiveData.postValue(
                    Resource.Error(
                        "Image Upload failed, re-trying.", response.code()
                    )
                )
                uploadPhoto(token, uploadId, typeId, regNo, farmerPhoto)
            } else {
                _uploadImgLiveData.postValue(
                    Resource.Error(
                        response.message(), response.code()
                    )
                )
            }
        }

    }

    fun uploadPhoto(
        token: String,
        uploadId: MultipartBody.Part,
        typeId: MultipartBody.Part,
        regNo: MultipartBody.Part,
        farmerPhoto: MultipartBody.Part
    ) {
        _uploadPhoto(token, uploadId, typeId, regNo, farmerPhoto)
    }


    private val _submitInspectionLiveData by lazy { MutableLiveData<Resource<String>>() }
    val submitInspectionLiveData: LiveData<Resource<String>>
        get() = _submitInspectionLiveData

    private val _traceData by lazy { MutableLiveData<Resource<String>>() }
    val traceData: LiveData<Resource<String>>
        get() = _traceData

    fun submitInspection(
        token: String, inspection: Inspection
    ) = viewModelScope.launch {
        _submitInspectionLiveData.postValue(Resource.Loading())

        val response = repository.submitInspection(token, inspection)

        if (response.isSuccessful) {
            response.body()?.let {

                _submitInspectionLiveData.postValue(Resource.Success(it))

            }
        } else {
            val result = runCatching {

                Gson().fromJson<GremResponse<String>>(
                    response.errorBody()?.string(),
                    object : TypeToken<GremResponse<String>>() {}.type
                )

            }

            val message = if (result.isSuccess) {
                result.getOrNull()?.errors?.firstOrNull()?.errorMessage ?: "Something went wrong."
            } else {
                result.exceptionOrNull()?.message ?: "Something went wrong."
            }

            _submitInspectionLiveData.postValue(
                Resource.Error(
                    message, response.code()
                )
            )

        }

    }

    fun traceData(
        token: String, traceData: TraceData
    ) = viewModelScope.launch {
        _traceData.postValue(Resource.Loading())

        val response = repository.traceData(token, traceData)

        if (response.isSuccessful) {
            response.body()?.let {

                _traceData.postValue(Resource.Success(it))

            }
        } else {
            val result = runCatching {

                Gson().fromJson<GremResponse<String>>(
                    response.errorBody()?.string(),
                    object : TypeToken<GremResponse<String>>() {}.type
                )

            }

            val message = if (result.isSuccess) {
                result.getOrNull()?.errors?.firstOrNull()?.errorMessage ?: "Something went wrong."
            } else {
                result.exceptionOrNull()?.message ?: "Something went wrong."
            }

            _traceData.postValue(
                Resource.Error(
                    message, response.code()
                )
            )

        }

    }


    private val _completedInspectionsLiveData by lazy { MutableLiveData<Resource<GremResponse<PastInspection>>>() }
    val completedInspectionsLiveData: LiveData<Resource<GremResponse<PastInspection>>>
        get() = _completedInspectionsLiveData

    fun getCompletedInspections(
        inspectorJson: String, token: String, sortBy: String, embed: String, page: String?
    ) = viewModelScope.launch {
        _completedInspectionsLiveData.postValue(Resource.Loading())

        val response = repository.getCompletedInspections(inspectorJson, token, sortBy, embed, page)

        if (response.isSuccessful) {
            response.body()?.let {
                _completedInspectionsLiveData.postValue(Resource.Success(it))
            }
        } else {
            _completedInspectionsLiveData.postValue(
                Resource.Error(
                    response.message(), response.code()
                )
            )

        }

    }


}