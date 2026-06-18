package com.grem.ggrc.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.*
import android.location.Location
import android.location.LocationManager
import android.media.ExifInterface
import android.media.Image
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.Html
import android.util.Log
import android.view.View
import android.view.animation.AnimationSet
import android.view.animation.DecelerateInterpolator
import android.view.animation.RotateAnimation
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.ColorInt
import androidx.annotation.IdRes
import androidx.camera.core.AspectRatio
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.work.WorkInfo
import com.grem.ggrc.db.dao.InspectionsDao
import com.grem.ggrc.model.QrData
import com.grem.ggrc.model.inspection.Farm
import com.grem.ggrc.model.inspection.Item
import com.grem.ggrc.model.settings.Duration
import com.grem.ggrc.utils.Constants.PHOTO_STORAGE_DIRECTORY
import com.grem.ggrc.utils.Constants.UNIT_GB
import com.grem.ggrc.utils.Constants.UNIT_KB
import com.grem.ggrc.utils.Constants.UNIT_MB
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.flow.first
import org.joda.time.format.DateTimeFormat
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.*
import java.lang.StrictMath.*
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream


object Tools {

    private const val TAG = "Tools"

    private val CHANNEL_RANGE = 0 until (1 shl 18)
    private val masterItems = HashMap<Int, String>()

    const val commonOutputFormat = "dd-MMM-yyyy hh:mm:ss"
    const val commonUTCFormat = "yyyy-MM-dd'T'HH:mm:ss.SS"

    const val RATIO_4_3_VALUE = 4.0 / 3.0
    const val RATIO_16_9_VALUE = 16.0 / 9.0

    fun appMainPermissions(): Array<String> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return arrayOf(
            Manifest.permission.CAMERA,
            /*Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,*/
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE,
        );
        else return arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE,
        );
    }

    fun Number.roundOffDecimal(
        roundingMode: RoundingMode = RoundingMode.CEILING, decimalCount: String = "#.##"
    ): Double {
        val decimalFormat = DecimalFormat(decimalCount)
        decimalFormat.roundingMode = roundingMode
        return decimalFormat.format(this).toDouble()
    }

    /**This returns directory size with its children in bytes*/
    fun File.getFileSize(): Long {
        var size: Long = 0
        if (isDirectory) {
            listFiles()?.forEach { file ->
                size += file.getFileSize()
            }
        } else {
            size += length()
        }
        return size
    }

    fun getAvailableStorage(
        path: String, unit: Int = UNIT_MB, decimalCount: String = "#.##"
    ): Double {
        val stat = StatFs(path)

        val bytesAvailable = stat.blockSizeLong * stat.availableBlocksLong
        val decimalFormat = DecimalFormat(decimalCount)


        val fileSizeInKB = bytesAvailable / 1024.0
        val fileSizeInMB = fileSizeInKB / 1024.0
        val fileSizeInGB = fileSizeInMB / 1000.0

        return when (unit) {
            UNIT_KB -> {
                decimalFormat.format(fileSizeInKB).toDouble()
            }

            UNIT_MB -> {
                decimalFormat.format(fileSizeInMB).toDouble()
            }

            UNIT_GB -> {
                decimalFormat.format(fileSizeInGB).toDouble()
            }

            else -> {
                bytesAvailable.toDouble()
            }
        }
    }

    fun Long.getFileSizeFormatted(decimalCount: String = "#.##"): String {
        val decimalFormat = DecimalFormat(decimalCount)
        val fileSizeInBytes = this
        val fileSizeInKB = fileSizeInBytes / 1000.0
        val fileSizeInMB = fileSizeInKB / 1024.0
        val fileSizeInGB = fileSizeInKB / 1048576.0
        val fileSizeInTB = fileSizeInKB / 1073741824.0


        return if (fileSizeInTB > 1) {
            "${decimalFormat.format(fileSizeInTB)} TB"
        } else if (fileSizeInGB > 1) {
            "${decimalFormat.format(fileSizeInGB)} GB"
        } else if (fileSizeInMB > 1) {
            "${decimalFormat.format(fileSizeInMB)} MB"
        } else {
            "${decimalFormat.format(fileSizeInKB)} KB"
        }
    }

    fun Long.getFileSizeInDecimal(unit: Int? = UNIT_MB, decimalCount: String = "#.##"): Double {

        val decimalFormat = DecimalFormat(decimalCount)

        val fileSizeInKB = this / 1024.0


        val fileSizeInMB = fileSizeInKB / 1024.0
        val fileSizeInGB = fileSizeInMB / 1000.0
        return when (unit) {
            UNIT_KB -> {
                decimalFormat.format(fileSizeInKB).toDouble()
            }

            UNIT_MB -> {
                decimalFormat.format(fileSizeInMB).toDouble()
            }

            UNIT_GB -> {
                decimalFormat.format(fileSizeInGB).toDouble()
            }

            else -> {
                this.toDouble()
            }
        }

    }


    fun requestAllPermissions(permissions: ActivityResultLauncher<Array<String>>) {
        permissions.launch(appMainPermissions())
    }


    fun Context.getAndroidDeviceId(): String {
        return Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
    }


    fun Context.isInternetAvailable(): Boolean {
        val connectivityManager =
            this.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
        return when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> true
            else -> false
        }
    }

    fun Context.isLocationEnabled(): Boolean {
        val locationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    @SuppressLint("MissingPermission")
    fun Context.getLastKnownLocation(): Location? {
        val locationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
    }

    fun NavController.isOnBackStack(@IdRes id: Int): Boolean = try {
        getBackStackEntry(id); true
    } catch (e: Throwable) {
        false
    }

    fun TextView.setTextWithLabel(label: String, value: String?) {
        text = Html.fromHtml("<b>$label:</b> $value", Html.FROM_HTML_MODE_COMPACT)
    }


    suspend fun Context.cleanUpResources(
        dao: InspectionsDao,
        sessionManager: SessionManager,
        isDeleteAll: Boolean
    ) {

        val inspections = dao.getInspections(true)

        if (inspections.isNotEmpty()) {
            for (inspection in inspections) {
                if (isDeleteAll) {
                    File(
                        "${getInspectionPhotoDirectory().path}/${
                            getDirectoryNameFromRegNo(
                                inspection.regNo
                            )
                        }"
                    ).deleteRecursively()
                } else {
                    if (getDaysDifferent(inspection.savedDateTime.toString()) >= getDuration(
                            sessionManager
                        )
                    ) {
                        File(
                            "${getInspectionPhotoDirectory().path}/${
                                getDirectoryNameFromRegNo(
                                    inspection.regNo
                                )
                            }"
                        ).deleteRecursively()
                    }
                }
            }
        }
    }

    private fun getDaysDifferent(savedDateTime: String): Int {
        val date = SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.US).parse(savedDateTime)
        val today = Date()
        val diff = today.time - date.time
        return (diff / (1000 * 60 * 60 * 24)).toInt()
    }

    private suspend fun getDuration(sessionManager: SessionManager): Int {
        val json = sessionManager.getDuration().first()
        var duration: Duration = Constants.DEFAULT_DURATION
        try {
            if (json != null) {
                duration = Gson().fromJson(json, Duration::class.java)
            }
        } catch (_: JsonSyntaxException) {
        }
        return duration.value;
    }


    suspend fun Context.exportSubmittedData(regNo: String): String {
        try {
            val dir = File(
                "${getInspectionPhotoDirectory().path}/${
                    getDirectoryNameFromRegNo(
                        regNo
                    )
                }"
            )
            return if (dir.exists() && dir.isDirectory) {
                val backupFolder = File(
                    "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath}/GREM-Photos/",
                    regNo
                )
                if (!backupFolder.exists()) {
                    backupFolder.mkdirs()
                }
                copyDirectory(
                    dir, backupFolder
                )
                "1|Photos exported successfully at: ${backupFolder.path}";
            } else {
                "0|Photos were already deleted for this inspection.";
            }

        } catch (e: Exception) {
            e.printStackTrace()
            return "0|Error: ${e.message.toString()}";
        }
    }

    fun Context.isCameraPermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun String.isJsonValid(): Boolean {

        return this.isJsonObject() || this.isJsonArray()
    }

    fun String.isJsonObject(): Boolean {
        try {
            JSONObject(this)
        } catch (je: JSONException) {
            return false
        }
        return true
    }

    fun String.isJsonArray(): Boolean {
        try {
            JSONArray(this)
        } catch (je: JSONException) {
            return false
        }
        return true
    }

    fun Any.convertToJsonString(serializeNulls: Boolean = true): String {
        val gson = if (serializeNulls) {
            GsonBuilder().serializeNulls().create()
        } else {
            Gson()
        }
        return gson.toJson(this)
    }

    fun TextView.setGradientColor(startColor: Int, endColor: Int) {
        val textShader: Shader = LinearGradient(
            0f,
            0f,
            0f,
            20f,
            intArrayOf(startColor, endColor),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        paint.shader = textShader
    }

    fun View.rotateMe(isDown: Boolean) {
        val animSet = AnimationSet(true)
        animSet.interpolator = DecelerateInterpolator()
        animSet.fillAfter = true
        animSet.isFillEnabled = true

        val animRotate: RotateAnimation = if (isDown) {
            RotateAnimation(
                0.0f,
                180.0f,
                RotateAnimation.RELATIVE_TO_SELF,
                0.5f,
                RotateAnimation.RELATIVE_TO_SELF,
                0.5f
            )

        } else {
            RotateAnimation(
                180.0f,
                0.0f,
                RotateAnimation.RELATIVE_TO_SELF,
                0.5f,
                RotateAnimation.RELATIVE_TO_SELF,
                0.5f
            )
        }

        animRotate.duration = 500
        animRotate.fillAfter = true
        animSet.addAnimation(animRotate)
        this.startAnimation(animSet)

    }


    fun Int?.isNullOrZero() = this == null || this == 0

    fun Fragment.hideKeyboard() {
        view?.let { activity?.hideKeyboard(it) }
    }

    fun Activity.hideKeyboard() {
        hideKeyboard(currentFocus ?: View(this))
    }

    private fun Context.hideKeyboard(view: View) {
        val inputMethodManager =
            getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun getDirectoryNameFromRegNo(regNo: String): String {
        return regNo.replace("-", "_", true).uppercase()
    }

    fun Context.getInspectionPhotoDirectory() =
        File("${filesDir.path}${File.separator}$PHOTO_STORAGE_DIRECTORY")

    fun Context.saveImageToInternalStorage(
        bitmap: Bitmap, quality: Int = 50, fileName: String, regNo: String
    ): File? {
        val directory =
            File("${getInspectionPhotoDirectory().path}/${getDirectoryNameFromRegNo(regNo)}")
        if (!directory.exists()) {
            directory.mkdirs()
        }

        return try {

            val imageFile = File(directory, "$fileName.jpg")
            FileOutputStream(imageFile).use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)) {
                    throw IOException("Unable to save bitmap.")
                }
                imageFile
            }

        } catch (ioe: IOException) {
            ioe.printStackTrace()
            null
        }
    }


    fun Uri.copyFileToInternalStorage(context: Context): String? {
        val directoryName = "files"
        val returnCursor = context.contentResolver.query(
            this, arrayOf(
                OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE
            ), null, null, null
        )

        /*
         * Get the column indexes of the data in the Cursor,
         *     * move to the first row in the Cursor, get the data,
         *     * and display it.
         * */
        val nameIndex = returnCursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor?.moveToFirst()
        val name = nameIndex?.let { returnCursor.getString(it) }
        returnCursor?.close()
        Log.d(TAG, "copyFileToInternalStorage: $name")

        val output = name?.let { File(context.filesDir.toString() + "/$it") }
        try {
            val inputStream = context.contentResolver.openInputStream(this)
            val outputStream = FileOutputStream(output)
            var read = 0
            val bufferSize = 1024
            val buffers = ByteArray(bufferSize)
            while (inputStream?.read(buffers).also {
                    if (it != null) {
                        read = it
                    }
                } != -1) {
                outputStream.write(buffers, 0, read)
            }
            inputStream?.close()
            outputStream.close()
        } catch (e: Exception) {
            Log.e("Exception", e.message.toString())
        }
        return output?.path
    }

    fun checkIfFileExist(path: String?) = path?.let { File(it).exists() }

    @Throws(IOException::class)
    fun copyDirectory(sourceFile: File, destinationFile: File) {
        try {
            val bufferSize = 1024

            if (sourceFile.isDirectory) {

                if (!destinationFile.exists() && !destinationFile.mkdirs()) {
                    throw IOException("Cannot create ${destinationFile.absolutePath}")
                }

                sourceFile.list()?.let {
                    for (child in it) {
                        copyDirectory(File(sourceFile, child), File(destinationFile, child))
                    }
                }

            } else {
                val directory = destinationFile.parentFile

                if (directory?.exists() == false && !directory.mkdirs()) {
                    throw IOException("Cannot create ${directory.absolutePath}")
                }

                FileInputStream(sourceFile).use { inputStream ->
                    FileOutputStream(destinationFile).use { outputStream ->
                        val bufferData = ByteArray(bufferSize)
                        var length: Int
                        while (inputStream.read(bufferData).also { length = it } > 0) {
                            outputStream.write(bufferData, 0, length)
                        }
                    }
                }
            }
        } catch (io: IOException) {
            io.printStackTrace()
        }

    }

    fun deleteFolder(folder: File) {
        if (folder.exists()) {
            if (folder.isDirectory) {
                folder.listFiles()?.let { files ->
                    for (file in files) {
                        if (file.isDirectory) {
                            deleteFolder(file)
                        } else {
                            file.delete()
                        }
                    }

                }

            }
            folder.delete()
        }
    }

    fun createZip(files: List<String>, fileName: String): Boolean {
        val bufferSize = 1024

        return try {

            FileOutputStream("$fileName.zip").use { outStream ->
                ZipOutputStream(BufferedOutputStream(outStream)).use { zipOutStream ->
                    val bufferData = ByteArray(bufferSize)

                    for (file in files) {

                        BufferedInputStream(
                            FileInputStream(file), bufferSize
                        ).use { bufferInputStream ->

                            zipOutStream.putNextEntry(ZipEntry(file.substring(file.lastIndexOf("/") + 1)))

                            var count = bufferInputStream.read(bufferData, 0, bufferSize)

                            while (count != -1) {
                                zipOutStream.write(bufferData, 0, count)
                                count = bufferInputStream.read(bufferData, 0, bufferSize)
                            }

                        }

                    }

                }

            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }


    fun createImageFile(context: Context, imageType: String, regNo: String): File {
        val fileName = "${imageType}_${regNo}_${Date().time}"

        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)

        return File.createTempFile(fileName, ".jpg", storageDir)

    }

    fun getCurrentDate(outputFormat: String = commonOutputFormat): String {
        val sdf = SimpleDateFormat(outputFormat, Locale.US)
        //sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Calendar.getInstance().time)
    }

    fun String.dateTimeFormatter(
        outputFormat: String = commonOutputFormat, inputFormat: String = commonUTCFormat
    ): String {


        val inputDate = DateTimeFormat.forPattern(inputFormat)
        val outputDate = DateTimeFormat.forPattern(outputFormat)

        return try {
            val dateTime = inputDate.parseDateTime(this)
            outputDate.print(dateTime)
        } catch (e: Exception) {
            "-"
        }

    }

    fun String.utcToLocal(
        outputFormat: String = commonOutputFormat, inputFormat: String = commonUTCFormat
    ): String {

        val sdfInput = SimpleDateFormat(inputFormat, Locale.US)
        sdfInput.timeZone = TimeZone.getTimeZone("UTC")

        return try {
            val date = sdfInput.parse(this)

            val sdfOutput = SimpleDateFormat(outputFormat, Locale.US)
            if (date != null) {
                sdfOutput.format(date)
            } else {
                "-"
            }
        } catch (pe: ParseException) {
            pe.printStackTrace()
            this
        }
    }

    fun String.localToGMT(
        inputFormat: String = "dd/MM/yyyy hh:mm a", outputFormat: String = commonUTCFormat
    ): String {

        val sdfOutput = SimpleDateFormat(outputFormat, Locale.US)
        val calendar = Calendar.getInstance()


        return try {
            calendar.time = SimpleDateFormat(inputFormat, Locale.US).apply {
                timeZone = TimeZone.getDefault()
            }.parse(this)!!
            sdfOutput.timeZone = TimeZone.getTimeZone("GMT")
            sdfOutput.format(calendar.time)
        } catch (e: Exception) {
            this
        }


    }

    fun convertQrData(qrString: String): QrData {
        //TODO run on background thread for better performance

        val qrData = QrData()

        val results = qrString.split("\\|".toRegex())

        val itemsH = getItems(results[0], true, 1)
        val itemsF = getItems(results[1], false, itemsH.size)

        val items = arrayListOf<Item>()
        items.addAll(itemsH)
        items.addAll(itemsF)

        if (results.size == 3) {
            qrData.farm = getFarm(results[2])
            qrData.items = items

        }
        return qrData
    }

    private fun getItems(
        response: String, isHead: Boolean, startSequenceFrom: Int
    ): ArrayList<Item> {
        var sequence = startSequenceFrom
        val items = arrayListOf<Item>()
        if (response.isNotBlank()) {
            var results = response.split("\\[".toRegex())
            if (results.size >= 2) {

                if (results[1].substring(0, results[1].length - 1).isNotBlank()) {
                    results = results[1].substring(0, results[1].length - 1).split(";".toRegex())

                    if (results.isNotEmpty()) {
                        for (result in results) {
                            var item = result
                            if (item.contains("]")) {
                                item = item.replace("]", "")
                            }
                            val itemInfo = item.split(":".toRegex())
                            if (itemInfo.isNotEmpty()) {

                                items.add(
                                    Item(
                                        id = itemInfo[0].toInt(),
                                        woQty = if (itemInfo.size > 1) itemInfo[1].toDouble() else 0.0,
                                        challanQty = if (itemInfo.size > 2) itemInfo[2].toDouble() else 0.0,
                                        isHead = isHead,
                                        itemSequence = sequence
                                    )
                                )
                                sequence++
                            }
                        }

                    }
                }
            }
        }

        return items

    }

    private fun getFarm(response: String): Farm {

        val farm = Farm()

        if (response.isNotBlank()) {
            var results = response.trim().split("\\[".toRegex())
            if (results.isNotEmpty()) {
                results = results[1].substring(0, results[1].length - 1).split(";".toRegex())

                if (results.size == 9) {
                    farm.regNo = results[0]
                    farm.farmerName = results[1]
                    farm.supplierName = results[2]
                    farm.village = results[3]
                    farm.taluka = results[4]
                    farm.district = results[5]
                    farm.applicationType = results[6]
                    farm.skipTrialRun = results[7].equals("true", true)
                    farm.tpiaCode = results[8]
                }
            }
        }

        return farm
    }


    fun convertYuv420888ImageToBitmap(image: Image): Bitmap {
        require(image.format == ImageFormat.YUV_420_888) {
            "Unsupported image format $(image.format)"
        }

        val planes = image.planes

        // Because of the variable row stride it's not possible to know in
        // advance the actual necessary dimensions of the yuv planes.
        val yuvBytes = planes.map { plane ->
            val buffer = plane.buffer
            val yuvBytes = ByteArray(buffer.capacity())
            buffer[yuvBytes]
            buffer.rewind()  // Be kind…
            yuvBytes
        }

        val yRowStride = planes[0].rowStride
        val uvRowStride = planes[1].rowStride
        val uvPixelStride = planes[1].pixelStride
        val width = image.width
        val height = image.height
        @ColorInt val argb8888 = IntArray(width * height)
        var i = 0
        for (y in 0 until height) {
            val pY = yRowStride * y
            val uvRowStart = uvRowStride * (y shr 1)
            for (x in 0 until width) {
                val uvOffset = (x shr 1) * uvPixelStride
                argb8888[i++] = yuvToRgb(
                    yuvBytes[0][pY + x].toIntUnsigned(),
                    yuvBytes[1][uvRowStart + uvOffset].toIntUnsigned(),
                    yuvBytes[2][uvRowStart + uvOffset].toIntUnsigned()
                )
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(argb8888, 0, width, 0, 0, width, height)
        return bitmap
    }

    fun rotateAndCrop(
        bitmap: Bitmap, imageRotationDegrees: Int, cropRect: Rect
    ): Bitmap {
        val matrix = Matrix()
        matrix.preRotate(imageRotationDegrees.toFloat())
        return Bitmap.createBitmap(
            bitmap, cropRect.left, cropRect.top, cropRect.width(), cropRect.height(), matrix, true
        )
    }

    @ColorInt
    private fun yuvToRgb(nY: Int, nU: Int, nV: Int): Int {
        var nY = nY
        var nU = nU
        var nV = nV
        nY -= 16
        nU -= 128
        nV -= 128
        nY = nY.coerceAtLeast(0)

        // This is the floating point equivalent. We do the conversion in integer
        // because some Android devices do not have floating point in hardware.
        // nR = (int)(1.164 * nY + 2.018 * nU);
        // nG = (int)(1.164 * nY - 0.813 * nV - 0.391 * nU);
        // nB = (int)(1.164 * nY + 1.596 * nV);
        var nR = 1192 * nY + 1634 * nV
        var nG = 1192 * nY - 833 * nV - 400 * nU
        var nB = 1192 * nY + 2066 * nU

        // Clamp the values before normalizing them to 8 bits.
        nR = nR.coerceIn(CHANNEL_RANGE) shr 10 and 0xff
        nG = nG.coerceIn(CHANNEL_RANGE) shr 10 and 0xff
        nB = nB.coerceIn(CHANNEL_RANGE) shr 10 and 0xff
        return -0x1000000 or (nR shl 16) or (nG shl 8) or nB
    }

    private fun Byte.toIntUnsigned(): Int {
        return toInt() and 0xFF
    }

    fun getMasterItem(id: Int): String? {

        if (masterItems.size == 0) {
            masterItems[106] = "NRV, LOW FRICTION 2\""
            masterItems[109] = "NRV, LOW FRICTION 4\""
            masterItems[111] = "NRV, LOW FRICTION 6\""
            masterItems[112] = "NRV, Low Friction, 5\""
            masterItems[113] = "Butterfly Valve 3\""
            masterItems[114] = "Butterfly Valve 4\""
            masterItems[115] = "Butter fly Valve 5\""
            masterItems[116] = "Butter fly valve 6\""
            masterItems[117] = "Gun Metal Throttlle Valve 1/2\""
            masterItems[118] = "Gun Metal Throttle Valve 3/4\""
            masterItems[119] = "Gun Metal Throttle Valve 1.5\""
            masterItems[120] = "Gun Metal Throttle Valve 2\""
            masterItems[121] = "Gun Metal Throttle Valve 2.5\""
            masterItems[122] = "Gun Metal Throttle Valve 3\""
            masterItems[123] = "Pressure Regulating Valve 1.5\""
            masterItems[124] = "Pressure Regulating Valve 2\""
            masterItems[125] = "Air Release Valve 1/2\""
            masterItems[126] = "Air Release Valve 1\""
            masterItems[127] = "Air Release Valve 1 1/2\""
            masterItems[128] = "Vaccum Breaker Valve 0.5\""
            masterItems[129] = "Pressure Relief Valve 2\""
            masterItems[132] = "Flush Valve 40 mm"
            masterItems[133] = "Flush Valve 50 mm"
            masterItems[134] = "Flush Valve 63 mm"
            masterItems[135] = "Flush Valve 75 mm"
            masterItems[136] = "Flush Valve 90 mm"
            masterItems[137] = "PVC Ball Valve 40 mm"
            masterItems[138] = "PVC Ball Valve 50 mm"
            masterItems[139] = "PVC Ball Valve 63 mm"
            masterItems[140] = "PVC Ball Valve 75 mm"
            masterItems[141] = "PVC Ball Valve 90 mm"
            masterItems[142] = "PP Ball Valve 32 mm"
            masterItems[143] = "PP Ball Valve 40 mm"
            masterItems[144] = "PP Ball Valve 50 mm"
            masterItems[145] = "PP Ball Valve 63 mm"
            masterItems[146] = "PP Ball Valve 75 mm"
            masterItems[147] = "PP Ball Valve 90 mm"
            masterItems[148] = "PP Ball Valve 110 mm"
            masterItems[149] = "2\" PP Ball Valve with Flenge Ends"
            masterItems[150] = "2.5\" PP Ball Valve with Flenge Ends"
            masterItems[151] = "3\" PP Ball Valve with Flenge Ends"
            masterItems[152] = "4\" PP Ball Valve with Flenge Ends"
            masterItems[154] = "Sand Filter 20m3/hr - 2\""
            masterItems[155] = "Sand Filter 25 m3/hr - 2\""
            masterItems[156] = "Sand Filter 30 m3/hr - 2.5\""
            masterItems[157] = "Sand Filter 40 m3/hr - 2.5\""
            masterItems[158] = "Sand Filter 50 m3/hr - 3\""
            masterItems[159] = "Disc Filter 10 m3/hr - 1.5\""
            masterItems[160] = "Disc Filter 20 m3/hr - 2\""
            masterItems[161] = "Disc Filter 25m3/hr - 2\""
            masterItems[162] = "Disc filter 40 M3/hr. 2.5\""
            masterItems[163] = "Disc filter 50 M3/hr. 3\""
            masterItems[164] = "Screen Filter, 10m3/hr - 1.5\""
            masterItems[165] = "Screen Filter 20m3/hr - 2\""
            masterItems[166] = "Screen Filter 25 m3/hr - 2\""
            masterItems[167] = "Sceen Filter 30m3/hr - 2.5\""
            masterItems[168] = "Screen Filter 40 m3/hr - 2.5\""
            masterItems[169] = "Screen Filter 40 m3/hr - 3\""
            masterItems[170] = "Screen Filter 50 m3/hr - 3\""
            masterItems[171] = "Hydrocyclone Filter - 20 m3/hr - 2\""
            masterItems[172] = "Hydrocyclone Filter - 25 m3/hr - 2\""
            masterItems[173] = "Hydrocyclone Filter - 30 m3/hr - 2.5\""
            masterItems[174] = "Hydrocyclone Filter - 40 m3/hr - 2.5\""
            masterItems[175] = "Hydrocyclone Filter - 50 m3/hr - 3\""
            masterItems[177] = "Water Meter - 2\""
            masterItems[178] = "Water Meter - 2.5\""
            masterItems[179] = "Water Meter - 3\""
            masterItems[181] = "By Pass Assembly - 1.5\" x 1.5 \""
            masterItems[182] = "By Pass Assembly - 2\" x 1.5 \""
            masterItems[183] = "By Pass Assembly - 2.5\" x 2 \""
            masterItems[184] = "By Pass Assembly - 3\" x 1.5 \""
            masterItems[185] = "By Pass Assembly - 3\" x 2 \""
            masterItems[186] = "Head Assembly - 2\""
            masterItems[187] = "Head Assembly - 2.5\""
            masterItems[188] = "Head Assembly - 3\""
            masterItems[189] = "Head Assembly - 4\""
            masterItems[190] = "Head Assembly - 5\""
            masterItems[191] = "Head Assembly - 6\""
            masterItems[192] = "Fertilizer Tank - 30 Litres"
            masterItems[193] = "Fertilizer Tank - 60 Litres"
            masterItems[194] = "Fertilizer Tank - 90 Litres"
            masterItems[195] = "Ventury (3/4\") Assembly with manifold"
            masterItems[196] = "Fertilizer Injector (3/4\") with Assembly"
            masterItems[197] = "Fetilizer Injector (2\") with Assembly"
            masterItems[198] = "PVC pipe 40 mm x 6 kg/cm2"
            masterItems[199] = "PVC pipe 50 mm x 6 kg/cm2"
            masterItems[200] = "PVC pipe 63 mm x 6 kg/cm2"
            masterItems[201] = "PVC pipe 75 mm x 6 kg/cm2"
            masterItems[202] = "PVC pipe 90 mm x 6 kg/cm2"
            masterItems[203] = "PVC pipe 110 mm x 6 kg/cm2"
            masterItems[204] = "PVC pipe 140 mm x 6 kg/cm2"
            masterItems[205] = "PVC pipe 160 mm x 6 kg/cm2"
            masterItems[206] = "PVC pipe 180 mm x 6 kg/cm2"
            masterItems[207] = "PVC pipe 63 mm x 4 kg/cm2"
            masterItems[208] = "PVC pipe 75 mm x 4 kg/cm2"
            masterItems[209] = "PVC pipe 90 mm x 4 kg/cm2"
            masterItems[210] = "PVC pipe 110 mm x 4 kg/cm2"
            masterItems[211] = "PVC pipe 140 mm x 4 kg/cm2"
            masterItems[212] = "PVC pipe 160 mm x 4 kg/cm2"
            masterItems[213] = "PVC pipe 180 mm x 4 kg/cm2"
            masterItems[214] = "PVC pipe 200 mm x 4 kg/cm2"
            masterItems[215] = "HDPE Pipe - 40 mm x 6 kg/cm2"
            masterItems[216] = "HDPE Pipe - 50 mm x 6 kg/cm2"
            masterItems[217] = "HDPE Pipe - 63 mm x 3.2 kg/cm2"
            masterItems[218] = "HDPE Pipe - 75 mm x 2.5 kg/cm2"
            masterItems[219] = "HDPE Pipe - 90 mm x 2.5 kg/cm2"
            masterItems[220] = "HDPE Pipe - 110 mm x 2.5 kg/cm2"
            masterItems[221] = "HDPE Pipe - 63 mm x 4 kg/cm2"
            masterItems[222] = "HDPE Pipe - 75 mm x 4 kg/cm2"
            masterItems[223] = "HDPE Pipe - 90 mm x 4 kg/cm2"
            masterItems[225] = "LLDPE Plain Lateral - 12 mm"
            masterItems[226] = "LLDPE Plain Lateral - 16 mm"
            masterItems[227] = "LLDPE Plain Lateral - 25 mm"
            masterItems[228] = "LLDPE Plain Lateral - 32 mm"
            masterItems[229] = "On line Dripper - 2 LPH"
            masterItems[230] = "On line Dripper - 4 LPH"
            masterItems[231] = "On line Dripper - 8 LPH"
            masterItems[232] = "On line Dripper - 2 LPH (PC)"
            masterItems[233] = "On line Dripper - 4 LPH (PC)"
            masterItems[234] = "On line Dripper - 8 LPH (PC)"
            masterItems[235] = "Emmiting Pipe - 12 mm 1to4 LPH, 30cm"
            masterItems[236] = "Emmiting Pipe - 12 mm 1to4 LPH, 40cm"
            masterItems[237] = "Emmiting Pipe - 12 mm 1to4 LPH, 50cm"
            masterItems[238] = "Emmiting Pipe - 12 mm 1to4 LPH, 60cm"
            masterItems[243] = "Emmitting Pipe - 16 mm 1to4 LPH , 30cm"
            masterItems[244] = "Emmitting Pipe - 16 mm 1to4 LPH , 40cm"
            masterItems[245] = "Emmitting Pipe - 16 mm 1to4 LPH , 50cm"
            masterItems[246] = "Emmitting Pipe - 16 mm 1to4 LPH , 60cm"
            masterItems[247] = "Emmitting Pipe - 16 mm 1to4 LPH , 75 cm"
            masterItems[248] = "Emmitting Pipe - 16 mm 1to4 LPH , 90 cm"
            masterItems[249] = "Emmitting Pipe - 16 mm 1to4 LPH , 100 cm"
            masterItems[251] = "Emitting Pipe (PC) - 16 mm 1to4LPH, 30 cm"
            masterItems[252] = "Emitting Pipe (PC) - 16 mm 1to4LPH, 40 cm"
            masterItems[253] = "Emitting Pipe (PC) - 16 mm 1to4LPH, 50 cm"
            masterItems[254] = "Emitting Pipe (PC) - 16 mm 1to4LPH, 60 cm"
            masterItems[255] = "Emitting Pipe (PC) - 16 mm 1to4LPH, 75 cm"
            masterItems[257] = "Emitting Pipe (PC) - 16 mm 1to4LPH, 100 cm"
            masterItems[259] = "Grommet - 12 mm"
            masterItems[260] = "Grommet - 16 mm"
            masterItems[264] = "Reducer 17 x 16 mm"
            masterItems[265] = "Reducer 16 x 12 mm"
            masterItems[266] = "Reducer 17 x 12 mm"
            masterItems[267] = "Tee - 16 x 16 / 16x12 mm"
            masterItems[268] = "Tee - 12 x 12 mm"
            masterItems[269] = "End Cap (Line end) - 12 mm"
            masterItems[270] = "End Cap (Line End) - 16 mm"
            masterItems[271] = "Spaghetti / Extension Tube ( 6 mm x 4mm)"
            masterItems[272] = "Spaghetti / Extension Tube Barbed Connector"
            masterItems[273] = "Dripper Plug"
            masterItems[274] = "Winder - Dripline"
            masterItems[275] = "Start Connector Belt Type"
            masterItems[276] = "Micro tube - 1.2 mm ID"
            masterItems[277] = "Micro tube - 1.3 mm ID"
            masterItems[278] = "Micro tube - 1.5 mm ID"
            masterItems[279] = "Micro tube - 1.8 mm ID"
            masterItems[280] = "Micro tube - 2.0 mm ID"
            masterItems[283] = "Porous Pipe 16 mm"
            masterItems[284] = "Porous Pipe 22 mm OD"
            masterItems[285] = "Mini (Impact) Sprinkler Doble nozzle - Full circle"
            masterItems[286] =
                "Mini (Impact) Sprinkler Single nozzle - Adjustable arc & full Circle"
            masterItems[287] = "M / F Adaptor 1/2\""
            masterItems[288] = "Extension / Connecting Tube (1.2 m long) 12 mm PVC"
            masterItems[289] = "Extension / Connecting Tube (1.2 m long) 13 mm PVC"
            masterItems[290] = "Extension / Connecting Tube (1.2 m long) 12 mm PE"
            masterItems[291] = "Extension / Connecting Tube (1.2 m long) 13 mm PE"
            masterItems[292] = "Male / Female connector (9/12 mm)"
            masterItems[293] = "Plug (9/12 mm)"
            masterItems[295] = "Installation Stake 1 m long (8 mm Dia)"
            masterItems[296] = "Installation Stake 1.2 m long (5 mm Dia)"
            masterItems[297] = "Installation Stake 1.2 m long (8 mm Dia)"
            masterItems[302] = "Threaded Elbow - 32 mm x 1\""
            masterItems[303] = "Male Threaded Adopter - 20 mm x 1/2\""
            masterItems[304] = "Male Threaded Adopter - 25 mm x 1\""
            masterItems[305] = "Male Threaded Adopter - 32 mm x 1\""
            masterItems[312] = "Tee 32 mm x 1\" x 32 mm"
            masterItems[316] = "Coupler / Joiner - 32 mm"
            masterItems[318] = "End plug - 25 mm"
            masterItems[319] = "End plug - 32 mm"
            masterItems[320] = "End plug - 40 mm"
            masterItems[322] = "Service Saddle - 32 mm x 1\""
            masterItems[324] = "Service Saddle - 63 mm x 1/2\""
            masterItems[328] = "Service Saddle - 63 mm x 1\""
            masterItems[332] = "Service Saddle - 75 mm x 1\""
            masterItems[333] = "Service Saddle - 75 mm x 1  1/4\""
            masterItems[334] = "Service Saddle - 75 mm x 1 1/2\""
            masterItems[337] = "Service Saddle - 90 mm x 1\""
            masterItems[338] = "Service Saddle - 90 mm x 1 1/4\""
            masterItems[339] = "Service Saddle - 90 mm x 1 1/2\""
            masterItems[340] = "Service Saddle - 110 mm x 1.5\""
            masterItems[341] = "Sprinkler Nozzes - 50 mm"
            masterItems[342] = "Sprinkler Nozzle - 63 mm"
            masterItems[343] = "Sprinkler Nozzles - 75 mm"
            masterItems[344] = "Sprinkler Nozzle - 90 mm"
            masterItems[350] = "End plug Quick Action - 50 mm"
            masterItems[351] = "End plug Quick Action - 63 mm"
            masterItems[352] = "End plug Quick Action - 75 mm"
            masterItems[353] = "End plug Quick Action - 90 mm"
            masterItems[355] = "Tee with Coupler Quick Action - 63 mm"
            masterItems[356] = "Tee with Coupler Quick Action - 75 mm"
            masterItems[357] = "Tee with Coupler Quick Action - 90 mm"
            masterItems[358] = "HDPE Pipes With Quick Action Coupler ( 6 m Long) - 50 mm (4 Kg/cm2)"
            masterItems[359] = "HDPE Pipes With Quick Action Coupler (6 m Long) 63 mm (3.2 Kg/cm2)"
            masterItems[360] = "HDPE Pipes with Quick Action Coupler (6 m Long) 75 mm (2.5 Kg/cm2)"
            masterItems[361] = "HDPE Pipes with Quick Action Coupler (6 m Long) 90 mm (2.5 Kg/cm2)"
            masterItems[362] = "Sprinkler Couple with Foot Batten Assembly Quick Action -50 mm"
            masterItems[363] = "Sprinkler Coupler with Foot Batten Assembly Quick Action - 63 mm"
            masterItems[364] = "Sprinkler Coupler With Foot Batten Assembly Quick Action - 75 mm"
            masterItems[365] = "Sprinkler Coupler with Foot Batten Assembly Quick Action 90 mm"
            masterItems[366] = "Riser Pipe 20mm Diameter x 75 cm Long 50 mm"
            masterItems[367] = "Riser Pipe 20mm Diameter x 75 cm Long 63  mm"
            masterItems[368] = "Riser Pipe 20mm Diameter x 75 cm Long 75 mm"
            masterItems[369] = "Riser Pipe 20mm Diameter x 75 cm Long 90  mm"
            masterItems[370] = "Bend with Coupler 90 Degree Quick Action - 50 mm"
            masterItems[371] = "Bend with Coupler 90 Degree Quick Action - 63 mm"
            masterItems[372] = "Bend with Coupler 90 Degree Quick Action - 75 mm"
            masterItems[373] = "Bend with Coupler 90 Degree Quick Action - 90 mm"
            masterItems[374] = "Pump connecting Coupler / Nipple Quick Action - 50 mm"
            masterItems[375] = "Pump connecting Coupler / Nipple Quick Action - 63 mm"
            masterItems[376] = "Pump connecting Coupler / Nipple Quick Action - 75 mm"
            masterItems[377] = "Pump Conecting Coupler / Nipple Quick Action - 90 mm"
            masterItems[378] = "Micro Sprayer / Jet"
            masterItems[379] = "Micro Sprinkler Set"
            masterItems[380] = "GI Fittings"
            masterItems[381] = "PVC / HDPE Fittings"
            masterItems[383] = "Secondary Transportation"
            masterItems[384] = "Installation Charges"
            masterItems[385] = "Installation Chrages (For Sprinkler System)"
            masterItems[386] = "Agronomical consultancy"
            masterItems[387] = "Agronomical consultancy"
            masterItems[388] = "NRV,LOW FRICTION 1.5\""
            masterItems[389] = "Pressure Gauge 2\""
            masterItems[392] = "Drip Tape 16.5 mm Diameter - (0.400mm wall thickness)"
            masterItems[393] = "Drip Tape Take off 12.5 mm / 15.875mm / 16.50mm"
            masterItems[397] = "Drip Tape Connector/ Joiner 12.50mm / 15.875mm 16.50mm"
            masterItems[398] = "Lateral Drip tape connector 12.50mm / 15.875mm / 16.50mm"
            masterItems[403] = "NRV,Low Friction 2.5\""
            masterItems[404] = "NRV, Low Friction 3\""
            masterItems[406] = "16 mm"
            masterItems[408] = "Barbed Start Connector 12 mm"
            masterItems[409] = "Barbed Start Connector 16 mm"
            masterItems[411] = "Barbed Start Jointer 12 mm"
            masterItems[412] = "Barbed Start Jointer 16 mm"
            masterItems[415] = "Barbed Start Take Off 12 mm"
            masterItems[417] = "Barbed Start Take Off 16 mm"
            masterItems[418] = "Nipple 17 x 17 mm"
            masterItems[420] = "Butterfly Valve 2\""
            masterItems[421] = "Butterfly Valve 2.5\""
            masterItems[422] = "SPRINKLLER NOZZELS PLASTIC"
            masterItems[423] = "Rain Gun 1.25\" female threaded connection"
            masterItems[424] = "Rain Gun 1.5'' female threaded conection"
            masterItems[427] = "1.25\" X 1.5 mt Tripod with adaptor to feeder line"
            masterItems[428] = "1.25\" X 2.0 mt Tripod with adaptor to feeder line"
            masterItems[430] = "1.5\" X 2.0 mt Tripod with adaptor for feeder line"
            masterItems[433] = "Ventuary Injecter Assembly Without Manifold 3/4\""
            masterItems[434] = "Ventuary Injecter Assembly Without Manifold 2''"
            masterItems[435] = "Emmiter Discharge of Emmiting pipe  (LPH)"
            masterItems[436] = "MS HU Platform for accommodating Sand Filter + Disc/ Screen Filter"
            masterItems[437] =
                "MS HU Platform for accommodating Hydrocyclone Filter + Disc/ Screen Filter"
            masterItems[438] = "MS HU Platform for accommodating Disc/ Screen Filter"
            masterItems[439] = "PVC pipe 32 mm x10 kg/cm2"
            masterItems[440] = "Service Saddle 110 mm X 1\""
            masterItems[441] = "Service Saddle 63 mm"
            masterItems[442] = "Service Saddle 75 mm"
            masterItems[443] = "Service Saddle 90 mm"
            masterItems[444] = "Service Saddle  110 mm"
            masterItems[445] = "Emmiting Pipe - 20 mm 1to4 LPH, 30cm"
            masterItems[446] = "Emmiting Pipe - 20 mm 1to4 LPH, 40cm"
            masterItems[447] = "Emmiting Pipe - 20 mm 1to4 LPH, 50cm"
            masterItems[448] = "Emmiting Pipe - 20 mm 1to4 LPH, 60cm"
            masterItems[449] = "Emmiting Pipe - 20 mm 1to4 LPH, 75cm"
            masterItems[453] = "Grommet - 20 mm"
            masterItems[454] = "Barbed Start Connector/ Jointer/ Take off / Nipple 20mm"
            masterItems[455] = "Tee 20 x 16"
            masterItems[456] = "End Cape (Line End) 20mm"
            masterItems[457] = "Reducer 20 x 16 mm"
            masterItems[458] = "NIPPLE 20 X 20"
            masterItems[459] = "LLDPE Plain Lateral 20 mm"
            masterItems[460] = "13 M3"
            masterItems[461] = "20 M3"
            masterItems[462] = "25 M3"
            masterItems[463] = "40 M3"
            masterItems[464] = "Non Return Valve, Low Friction 1.5\""
            masterItems[465] = "Non Return Valve, Low Friction 2\""
            masterItems[466] = "Non Return Valve, Low Friction 2.5\""
            masterItems[467] = "Non Return Valve, Low Friction 3\""
            masterItems[468] = "Non Return Valve, Low Friction 4\""
            masterItems[469] = "Non Return Valve, Low Friction 5\""
            masterItems[470] = "Non Return Valve, Low Friction 6\""
            masterItems[471] = "Sand Filter With Back Wash Assembly 10m3/hr x 1.5\"/2\"/2.5\""
            masterItems[472] = "Sand Filter With Back Wash Assembly  20m3/hr x 2\"/2.5\"/3\""
            masterItems[473] = "Sand Filter With Back Wash Assembly 25m3/hr x 2\"/2.5\"/3\""
            masterItems[474] = "Sand Filter With Back Wash Assembly 30m3/hr x 2.5\"/3\"/4\""
            masterItems[475] = "Sand Filter With Back Wash Assembly  40m3/hr x 2.5\"/3\"/4\""
            masterItems[476] = "Sand Filter With Back Wash Assembly 50m3/hr x 3\"/4\""
            masterItems[477] = "Disc Filter 10m3/hr x 1.5\"/2\"/2.5'"
            masterItems[478] = "Disc Filter 20m3/hr x 2\"/2.5\"/3\""
            masterItems[479] = "Disc Filter 25m3/hr x 2\"/2.5\"/3\""
            masterItems[480] = "Disc Filter 40m3/hr x 2.5\"/3\"/4\""
            masterItems[481] = "Disc Filter 50m3/hr x 3\"/4\""
            masterItems[482] = "Ventury Injector Assembly With Valve & Without Manifold 3/4\""
            masterItems[483] = "Screen Filter 10m3/hr x 1.5\"/2\"/2.5\""
            masterItems[484] = "Ventury Injector Assembly With Valve & Without Manifold 1\""
            masterItems[485] = "Screen Filter 20m3/hr x 2\"/2.5\"/3\""
            masterItems[486] = "Ventury Injector Assembly With Valve & Without Manifold 1.25\""
            masterItems[487] = "Screen Filter 25m3/hr x 2\"/2.5\"/3\""
            masterItems[488] = "Ventury Injector Assembly With Valve & Without Manifold 1.5\""
            masterItems[489] = "Screen Filter 30m3/hr x 2.5\"/3\"/4\""
            masterItems[490] = "Ventury Injector Assembly With Valve & Without Manifold 2\""
            masterItems[491] = "Screen Filter 40m3/hr x 2.5\"/3\"/4\""
            masterItems[492] = "Screen Filter 50m3/hr x 3\"/4\""
            masterItems[494] = "Semi Auto Clean SF 20m3/hr x 2\"/2.5\"/3\""
            masterItems[495] = "Semi Auto Clean SF 25m3/hr x 2\"/2.5\"/3\""
            masterItems[496] = "Semi Auto Clean SF 30m3/hr x 2.5\"/3\"/4\""
            masterItems[497] = "Semi Auto Clean SF 40m3/hr x 2.5\"/3\"/4\""
            masterItems[498] = "Semi Auto Clean SF 50m3/hr x 3\"/4\""
            masterItems[499] = "Hydro-Cyclone Filter 20m3 x 2\"/2.5\"/3\""
            masterItems[500] = "Hydro-Cyclone Filter 25m3 x 2\"/2.5\"/3\""
            masterItems[501] = "Hydro-Cyclone Filter 30m3 x 2.5\"/3\"/4\""
            masterItems[502] = "Hydro-Cyclone Filter 40m3 x 2.5\"/3\"/4\""
            masterItems[503] = "Hydro-Cyclone Filter 50m3 x 3\"/4\""
            masterItems[504] = "LLDPE Plain Laterals 12mm diameter, 2.5 Kg/Cm2 - Class II"
            masterItems[505] = "LLDPE Plain Laterals 16mm diameter, 2.5 Kg/Cm2 - Class II"
            masterItems[506] = "LLDPE Plain Laterals 20mm diameter, 2.0 Kg/Cm2 - Class I"
            masterItems[508] = "Header Assembly-MS 2\" x 1 Filter"
            masterItems[509] = "LLDPE PLAIN LATERALS 32MM CLASS II"
            masterItems[510] = "Header Assembly-MS 2.5\" x 1 Filter"
            masterItems[511] = "Header Assembly-MS 3\" x 1 Filter"
            masterItems[512] = "Header Assembly-MS 3\" x 2 Filter"
            masterItems[513] = "Header Assembly-MS 4\" x 2/3 Filter"
            masterItems[514] = "Header Assembly-MS 5\" x 2/3 Filter"
            masterItems[515] = "Header Assembly-MS 6\" x 3/4 Filter"
            masterItems[517] = "Header Assembly-PP 2.5\"x 1 Filter"
            masterItems[518] = "Header Assembly-PP 3\"x 1 Filter"
            masterItems[520] = "Header Assembly-PP 4\"x 2/3 Filter"
            masterItems[522] = "Bend with QAC 63mm"
            masterItems[523] = "Bend with QAC 75mm"
            masterItems[524] = "Bend with QAC 90mm"
            masterItems[528] = "Coupler/Joiner (Compression) 32mm"
            masterItems[530] = "End Plug (Compression) 25mm"
            masterItems[531] = "End Plug (Compression) 32mm"
            masterItems[533] = "Emmiting Pipe (IDL-PC) 16mm 1to4 LPH, 30cm CLass - II"
            masterItems[534] = "Emmiting Pipe (IDL-PC) 16mm 1to4 LPH, 40cm CLass - II"
            masterItems[535] = "Emmiting Pipe (IDL-PC) 16mm 1to4 LPH, 50cm CLass - II"
            masterItems[536] = "Emmiting Pipe (IDL-PC) 16mm 1to4 LPH, 60cm CLass - II"
            masterItems[538] = "Emmiting Pipe (IDL-PC) 16mm 1to4 LPH, 90cm CLass - II"
            masterItems[539] = "Emmiting Pipe (IDL-PC) 16mm 1to4 LPH, 100cm CLass - II"
            masterItems[540] = "Sprinkler Nozzle 20mm - Brass"
            masterItems[542] = "Sprinkler Nozzle 20mm -Plastic"
            masterItems[545] = "End Plug with QAC 63mm"
            masterItems[546] = "End Plug with QAC 75mm"
            masterItems[547] = "Emmiting Pipe (IDL-PC) 20mm Class -I 20cm 1to4 LPH 50cm"
            masterItems[548] = "End Plug with QAC 90mm"
            masterItems[550] = "Emmiting Pipe (IDL-PC) 20mm Class -I 20cm 1to4 LPH 40cm"
            masterItems[556] = "Tee with QAC 63mm"
            masterItems[557] = "Tee with QAC 75mm"
            masterItems[558] = "Tee with QAC 90mm"
            masterItems[559] = "Barbed Start Connector / Jointer/ Take Off/ Nipple 12mm"
            masterItems[560] = "Barbed Start Connector / Jointer/ Take Off/ Nipple 16mm"
            masterItems[561] = "Riser Pipe 20mm Diameter x 75 cm Long"
            masterItems[562] = "Riser Pipe 20 mm Diameter x 75 cm Long"
            masterItems[563] = "Threaded Elbow (Compression) 20mm"
            masterItems[565] = "Threaded Elbow (Compression) 32mm"
            masterItems[569] = "Male Threaded Adopter (Compression) 32mm"
            masterItems[575] = "Tee (Compression) 25mm"
            masterItems[576] = "Tee (Compression) 32mm"
            masterItems[577] = "Tee (Compression) 40mm"
            masterItems[578] = "Ventury Injector Assembly without Manifold 3/4\""
            masterItems[579] = "Ventury Injector Assembly without Manifold 2\""
            masterItems[580] = "JOINTER 20mm"
            masterItems[581] = "GI Fittings"
            masterItems[582] = "Secondary Transportation DIS"
            masterItems[583] = "Secondary Transportation SIS"
            masterItems[585] = "By Pass tee (Flange End) 2\""
            masterItems[586] = "By Pass Tee (Flange End) 2.5\""
            masterItems[587] = "By Pass Tee (Flange End) 3\""
            masterItems[588] = "By Pass Tee (Flange End) 4\""
            masterItems[589] = "By Pass Tee (Flange End) 5\""
            masterItems[595] =
                "Inlet Manifold (PP) for HA 2\" x 253 mm for single filter with flanges"
            masterItems[596] =
                "Inlet Manifold (PP) for HA 2.5\" x 300 mm for single Filter with flanges"
            masterItems[597] =
                "Inlet Manifold (PP) for HA 3\" x 315 mm for single filter with flanges"
            masterItems[598] =
                "Inlet Manifold (PP) for HA 3\" x 575 mm for double Filters with flanges"
            masterItems[599] =
                "Inlet Manifold (PP) for HA 4\" x 600 mm for D/T filters with flanges"
            masterItems[600] =
                "Outlet Manifold (PP) for HA  2\" x 170 mm for single Filter with flanges"
            masterItems[601] =
                "Outlet Manifold (PP) for HA  2.5\" x 182 mm for single Filter with flanges"
            masterItems[602] =
                "Outlet Manifold (PP) for HA  3\" x 190 mm for single Filter with flanges"
            masterItems[603] =
                "Outlet Manifold (PP) for HA  3\" x 385 mm for double Filter with flanges"
            masterItems[604] =
                "Outlet Manifold (PP) for HA  4\" x 385 mm for D/T Filter with flanges"
            masterItems[605] = "2\" By Pass Tee (FE) PP"
            masterItems[606] = "2.5\" By Pass Tee (FE) PP"
            masterItems[607] = "3\" By Pass Tee (FE) PP"
            masterItems[608] = "4\" By Pass Tee (FE) PP"
            masterItems[609] = "2\" Throttle Valve PP"
            masterItems[610] = "2.5\" Throttle Valve PP"
            masterItems[611] = "3\" Throttle Valve PP"
            masterItems[612] = "4\" Throttle Valve PP"
            masterItems[613] = "PRSSURE GAUGE 2\" (Glycerine)"
        }

        return masterItems[id]

    }

    fun isWorkScheduled(workInfos: List<WorkInfo>): Boolean {
        var isRunning = false

        if (workInfos.isEmpty()) return false

        workInfos.forEach {
            isRunning = it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED
        }

        return isRunning
    }

    fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        if (abs(previewRatio - RATIO_4_3_VALUE) <= abs(previewRatio - RATIO_16_9_VALUE)) {
            return AspectRatio.RATIO_4_3
        }
        return AspectRatio.RATIO_16_9
    }

    fun formatDateTime(timeInMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy/MM/DD hh:mm:ss")
        val date = Date(timeInMillis)
        val myDate: String = sdf.format(date)
        return myDate
    }

    fun calculateDifference(endTimeMilis: Long, currentTimeMillis: Long): Long {
        val end = Date(endTimeMilis)
        val start = Date(currentTimeMillis)
        val myDate: Long = end.time - start.time
        return TimeUnit.MILLISECONDS.toSeconds(myDate)
    }

    fun handleSamplingAndRotationBitmapForUpload(selectedImage: String?): Bitmap? {
        val MAX_HEIGHT = 400
        val MAX_WIDTH = 400

        // First decode with inJustDecodeBounds=true to check dimensions
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(selectedImage, options)

        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(
            options, MAX_WIDTH, MAX_HEIGHT
        )

        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false
        var img = BitmapFactory.decodeFile(selectedImage, options)
        if (selectedImage != null) img = rotateImageIfRequired(img, selectedImage)
        return img
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int
    ): Int {
        // Raw height and width of image
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {

            // Calculate ratios of height and width to requested height and width
            val heightRatio = Math.round(height.toFloat() / reqHeight.toFloat())
            val widthRatio = Math.round(width.toFloat() / reqWidth.toFloat())

            // Choose the smallest ratio as inSampleSize value, this will guarantee a final image
            // with both dimensions larger than or equal to the requested height and width.
            inSampleSize = if (heightRatio < widthRatio) heightRatio else widthRatio

            // This offers some additional logic in case the image has a strange
            // aspect ratio. For example, a panorama may have a much larger
            // width than height. In these cases the total pixels might still
            // end up being too large to fit comfortably in memory, so we should
            // be more aggressive with sample down the image (=larger inSampleSize).
            val totalPixels = (width * height).toFloat()

            // Anything more than 2x the requested pixels we'll sample down further
            val totalReqPixelsCap = (reqWidth * reqHeight * 2).toFloat()
            while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
                inSampleSize++
            }
        }
        return inSampleSize
    }

    private fun rotateImageIfRequired(img: Bitmap, selectedImage: String): Bitmap? {
        try {
            val ei = ExifInterface(selectedImage)
            val orientation =
                ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            return when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(img, 90)
                ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(img, 180)
                ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(img, 270)
                else -> img
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    private fun rotateImage(img: Bitmap, degree: Int): Bitmap? {
        val matrix = Matrix()
        matrix.postRotate(degree.toFloat())
        val rotatedImg = Bitmap.createBitmap(img, 0, 0, img.width, img.height, matrix, true)
        img.recycle()
        return rotatedImg
    }

    fun saveImage(context: Context, bitmap: Bitmap, dirName: String): String? {
        val filePah =
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!.absolutePath + File.separator + context.packageName + File.separator + dirName
        if (!File(filePah).exists()) {
            File(filePah).mkdirs()
        }

        val calendar = Calendar.getInstance()
        val filename =
            File.separator + "IMG_" + calendar[Calendar.YEAR] + "_" + (calendar[Calendar.MONTH] + 1) + "_" + calendar[Calendar.DAY_OF_MONTH] + "_" + calendar[Calendar.HOUR_OF_DAY] + "_" + calendar[Calendar.MINUTE] + "_" + calendar[Calendar.SECOND] + ".jpg"
        var out: FileOutputStream? = null
        try {
            out = FileOutputStream(filePah + filename)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out) // bmp is your Bitmap instance
            // PNG is a lossless format, the compression factor (100) is ignored
            return filePah + filename
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        } finally {
            try {
                out?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return filePah + File.separator + filename
    }

    fun reformatLatLong(latLong: Double): Double {
        val dFormat = DecimalFormat("#.######")
        return dFormat.format(latLong).toDouble()
    }
}





