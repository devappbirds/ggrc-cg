package com.grem.ggrc.ui.inspection.photo

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentInspectionPhotoBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.model.inspection.Photo
import com.grem.ggrc.ui.MainViewModel
import com.grem.ggrc.ui.MapsActivity
import com.grem.ggrc.ui.camera.CaptureImageActivity
import com.grem.ggrc.ui.inspection.InspectionViewModel
import com.grem.ggrc.utils.Constants.FILE_AUTHORITY
import com.grem.ggrc.utils.Constants.INSPECTION_PHOTO_FARMER
import com.grem.ggrc.utils.Constants.INSPECTION_PHOTO_HEAD_FIELD
import com.grem.ggrc.utils.Constants.INSPECTION_PHOTO_SUPPLIER
import com.grem.ggrc.utils.Constants.INSPECTION_PHOTO_TYPE_FARMER
import com.grem.ggrc.utils.Constants.INSPECTION_PHOTO_TYPE_HEAD_FIELD
import com.grem.ggrc.utils.Constants.INSPECTION_PHOTO_TYPE_SUPPLIER
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_PHOTO
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.checkIfFileExist
import com.grem.ggrc.utils.Tools.getCurrentDate
import com.grem.ggrc.utils.Tools.getDirectoryNameFromRegNo
import com.grem.ggrc.utils.Tools.getInspectionPhotoDirectory
import com.grem.ggrc.utils.Tools.isLocationEnabled
import com.grem.ggrc.utils.Tools.isNullOrZero
import com.grem.ggrc.utils.Tools.requestAllPermissions
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.util.*
import kotlin.collections.ArrayList


@AndroidEntryPoint
class InspectionPhotoFragment() :
    BaseFragment<FragmentInspectionPhotoBinding>(FragmentInspectionPhotoBinding::inflate),
    ImagesShowcaseDialog.ImageClickListener, ImagesZoomINShowcaseDialog.ImageClickListener {

    private var inspectionType: Int = -1
    private lateinit var t: Timer
    private var viewModel: InspectionViewModel? = null
    private var activityViewModel: MainViewModel? = null
    private var isDefaultCamera = false

    //private var capturedImageMeta: CapturedImageMeta? = null
    private var mPrefs: SharedPreferences? = null

    private var capturedPhotoFile: File? = null

    private var inspectionEntity: InspectionEntity? = null

    private var deleteWarningDialog: AlertDialog? = null

    private val imagesShowCaseDialog by lazy { ImagesShowcaseDialog(this) }

    private val imagesZoomINShowcaseDialog by lazy { ImagesZoomINShowcaseDialog() }

    private var photoToDelete: Photo? = null
    private var photoToSave: Photo? = null

    //private var capturedPhotoUri: Uri? = null

    companion object {
        fun newInstance() = InspectionPhotoFragment()
    }

    /*override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        deleteWarningDialog = createDeleteWarningDialog()

        viewModel =
            parentFragment?.let { ViewModelProvider(it) }?.get(InspectionViewModel::class.java)

        activityViewModel = activity?.let { ViewModelProvider(it) }?.get(MainViewModel::class.java)

        inspectionEntity = viewModel?.inspectionEntityLiveData?.value?.data
    }*/
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        deleteWarningDialog = createDeleteWarningDialog()
        viewModel =
            parentFragment?.let { ViewModelProvider(it) }?.get(InspectionViewModel::class.java)
        activityViewModel = activity?.let { ViewModelProvider(it) }?.get(MainViewModel::class.java)
        mPrefs = context?.getSharedPreferences("InspectionPreference", Context.MODE_PRIVATE);
        if (savedInstanceState != null) {
            val gson = Gson()
            val json = mPrefs!!.getString("InspectionObject", "")
            if (json!!.isNotEmpty()) {
                val obj: InspectionEntity = gson.fromJson(json, InspectionEntity::class.java)
                inspectionEntity = obj
            }/*Toast.makeText(context, "onRestoreInstanceState called", Toast.LENGTH_LONG).show()*/
        } else {
            inspectionEntity = viewModel?.inspectionEntityLiveData?.value?.data
        }
        if (activityViewModel?.cameraLiveData?.value == null) {
            activityViewModel?.getCameraSettings()
        }

        startLocationMonitoring()

        super.onViewCreated(view, savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        var editor = mPrefs!!.edit()
        val gson = Gson();
        var json = gson.toJson(inspectionEntity);
        editor.putString("InspectionObject", json);
        editor.apply();
//        Toast.makeText(context, "onSaveInstanceState called", Toast.LENGTH_LONG).show()
    }

    override fun initView() {
        setImageCount()
        setLastLocation()
    }

    override fun initListener() {

        binding.layoutBackNext.llNext.setOnClickListener {

            viewModel?.onNextPress()
        }

        binding.layoutBackNext.llBack.setOnClickListener {
            viewModel?.onBackPress()
        }

        binding.tvFarmerException.setOnClickListener {
            setWarningMessage()
        }

        binding.tvHeadFieldException.setOnClickListener {
            setWarningMessage()
        }

        binding.tvHeadSupplierException.setOnClickListener {
            setWarningMessage()
        }


        binding.flFarmer.setOnClickListener {
            inspectionType = INSPECTION_PHOTO_FARMER
            inspectionEntity?.inspection?.details?.photos?.let { photos ->
                val filteredPhotos = photos.filter {
                    it.photoType == inspectionType
                }
                val intent = Intent(context, MapsActivity::class.java)
                intent.putExtra("lat", activityViewModel?.locationLiveData?.value?.latitude)
                intent.putExtra("long", activityViewModel?.locationLiveData?.value?.longitude)
                val photoList: ArrayList<Photo> = arrayListOf()
                photoList.addAll(filteredPhotos)
                intent.putParcelableArrayListExtra("photoList", photoList)
                launchVerifyMap.launch(intent)
            }

        }

        binding.flHeadField.setOnClickListener {
            inspectionType = INSPECTION_PHOTO_HEAD_FIELD
            inspectionEntity?.inspection?.details?.photos?.let { photos ->
                val filteredPhotos = photos.filter {
                    it.photoType == inspectionType
                }
                val intent = Intent(context, MapsActivity::class.java)
                intent.putExtra("lat", activityViewModel?.locationLiveData?.value?.latitude)
                intent.putExtra("long", activityViewModel?.locationLiveData?.value?.longitude)
                val photoList: ArrayList<Photo> = arrayListOf()
                photoList.addAll(filteredPhotos)
                intent.putParcelableArrayListExtra("photoList", photoList)
                launchVerifyMap.launch(intent)
            }
        }

        binding.flSupplier.setOnClickListener {
            inspectionType = INSPECTION_PHOTO_SUPPLIER
            inspectionEntity?.inspection?.details?.photos?.let { photos ->
                val filteredPhotos = photos.filter {
                    it.photoType == inspectionType
                }
                val intent = Intent(context, MapsActivity::class.java)
                intent.putExtra("lat", activityViewModel?.locationLiveData?.value?.latitude)
                intent.putExtra("long", activityViewModel?.locationLiveData?.value?.longitude)
                val photoList: ArrayList<Photo> = arrayListOf()
                photoList.addAll(filteredPhotos)
                intent.putParcelableArrayListExtra("photoList", photoList)
                launchVerifyMap.launch(intent)
            }
        }

        binding.tvFarmerImageCount.setOnClickListener {
            openShowcase(INSPECTION_PHOTO_TYPE_FARMER, INSPECTION_PHOTO_FARMER)
        }

        binding.tvHeadFieldImageCount.setOnClickListener {
            openShowcase(INSPECTION_PHOTO_TYPE_HEAD_FIELD, INSPECTION_PHOTO_HEAD_FIELD)
        }
        binding.tvSupplierImageCount.setOnClickListener {
            openShowcase(INSPECTION_PHOTO_TYPE_SUPPLIER, INSPECTION_PHOTO_SUPPLIER)
        }


    }

    private val launchVerifyMap = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            if (inspectionType == INSPECTION_PHOTO_FARMER) {
                openCamera(
                    "${INSPECTION_PHOTO_TYPE_FARMER}_${inspectionEntity?.regNo}_${Date().time}",
                    INSPECTION_PHOTO_FARMER
                )
            }
            if (inspectionType == INSPECTION_PHOTO_HEAD_FIELD) {
                openCamera(
                    "${INSPECTION_PHOTO_TYPE_HEAD_FIELD}_${inspectionEntity?.regNo}_${Date().time}",
                    INSPECTION_PHOTO_HEAD_FIELD
                )
            }
            if (inspectionType == INSPECTION_PHOTO_SUPPLIER) {
                openCamera(
                    "${INSPECTION_PHOTO_TYPE_SUPPLIER}_${inspectionEntity?.regNo}_${Date().time}",
                    INSPECTION_PHOTO_SUPPLIER
                )
            }
        }
    }

    private fun showToast() {
        mPrefs = context?.getSharedPreferences("SettingPreference", Context.MODE_PRIVATE)
        val toastDuration: Int = mPrefs?.getInt("toastDuration", 30000)!!
        //Log.v("temp", "toastDuration: $toastDuration")
        t = Timer()
        t.scheduleAtFixedRate(
            object : TimerTask() {
                override fun run() {
                    activity!!.runOnUiThread {
                        //Log.v("temp", "Timer called")
                        val toast: Toast = Toast.makeText(
                            context,
                            "Current Lat: ${activityViewModel?.locationLiveData?.value?.latitude} " + "Long: ${activityViewModel?.locationLiveData?.value?.longitude}",
                            Toast.LENGTH_SHORT
                        )
                        toast.show()
                    }

                }
            }, 0, toastDuration.toLong()
        )
    }

    private fun setWarningMessage() {
        showWarningMessage(getString(R.string.str_photo_missing))
    }

    override fun onResume() {
        super.onResume()
        //t.cancel()
        showToast()
    }

    override fun onPause() {
        super.onPause()
        t.cancel()
    }

    override fun addObserver() {
        activityViewModel?.locationLiveData?.observe(viewLifecycleOwner) {
            it?.let {
                binding.tvCurrentLoc.text = "${it.latitude}, ${it.longitude}"
            }

        }

        activityViewModel?.cameraLiveData?.observe(viewLifecycleOwner) {
            if (it != null) {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {
                        hideLoading()
                        isDefaultCamera = it.data!!
                    }

                    is Resource.Error -> {
                        hideLoading()
                    }

                    is Resource.Empty -> {}

                }
            }
        }

        viewModel?.compressImgLiveData?.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {
                        hideLoading()

                        photoToSave?.apply {
                            timestamp = getCurrentDate()
                            filePath = it.data?.path
                        }?.let { photo ->

                            inspectionEntity?.inspection?.details?.photos?.add(photo)

                            inspectionEntity?.lastLatitude = photo.latitude
                            inspectionEntity?.lastLongitude = photo.longitude
                            setLastLocation()
                        }
                        setImageCount()
                        photoToSave = null
                    }

                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)


                    }

                    is Resource.Empty -> {}

                }
            }

        }

    }

    private fun setImageCount() {
        viewModel?.insertInspection()

        val photoIterator = inspectionEntity?.inspection?.details?.photos?.iterator()

        while (photoIterator?.hasNext() == true) {
            val photo = photoIterator.next()
            photo.isUploaded = photo.fileId != null && photo.id != null
            photo.fileExist = checkIfFileExist(photo.filePath) == true

            /*  if (checkIfFileExist(photo.filePath) == false && photo.fileId == null && photo.id == null) {
            /** (photo.fileId == null && photo.id == null) means image is not uploaded to server. */
                  photoIterator.remove()
              }*/

        }


        val farmImageCount = inspectionEntity?.inspection?.details?.photos?.count {
            it.photoType == INSPECTION_PHOTO_FARMER
        }
        val headFieldImageCount = inspectionEntity?.inspection?.details?.photos?.count {
            it.photoType == INSPECTION_PHOTO_HEAD_FIELD
        }
        val supplierImageCount = inspectionEntity?.inspection?.details?.photos?.count {
            it.photoType == INSPECTION_PHOTO_SUPPLIER
        }

        binding.tvFarmerImageCount.isVisible = !farmImageCount.isNullOrZero()
        binding.tvHeadFieldImageCount.isVisible = !headFieldImageCount.isNullOrZero()
        binding.tvSupplierImageCount.isVisible = !supplierImageCount.isNullOrZero()

        binding.tvFarmerException.isVisible =
            inspectionEntity?.inspection?.details?.photos?.count { it.photoType == INSPECTION_PHOTO_FARMER && (it.fileExist || it.isUploaded) } != farmImageCount && binding.tvFarmerImageCount.isVisible

        binding.tvHeadFieldException.isVisible =
            inspectionEntity?.inspection?.details?.photos?.count { it.photoType == INSPECTION_PHOTO_HEAD_FIELD && (it.fileExist || it.isUploaded) } != headFieldImageCount && binding.tvHeadFieldImageCount.isVisible

        binding.tvHeadSupplierException.isVisible =
            inspectionEntity?.inspection?.details?.photos?.count { it.photoType == INSPECTION_PHOTO_SUPPLIER && (it.fileExist || it.isUploaded) } != supplierImageCount && binding.tvSupplierImageCount.isVisible



        binding.tvFarmerImageCount.text = farmImageCount?.toString() ?: ""
        binding.tvHeadFieldImageCount.text = headFieldImageCount?.toString() ?: ""
        binding.tvSupplierImageCount.text = supplierImageCount?.toString() ?: ""

        val form = inspectionEntity?.inspectionForms?.firstOrNull {
            it.title == INSPECTION_SCREEN_PHOTO
        }

        form?.isCompleted =
            !farmImageCount.isNullOrZero() && !headFieldImageCount.isNullOrZero() && !supplierImageCount.isNullOrZero()

    }

    override fun dismissDialog() {
        dismissShowcaseDialog()
        deleteWarningDialog?.dismiss()
    }

    override fun onImageDelete(photo: Photo) {
        if (activity?.isDestroyed == false) {
            photoToDelete = photo
            deleteWarningDialog?.show()
        }
    }

    override fun onImageClick(photo: Photo) {
        if (activity?.isDestroyed == false) {
            photo.filePath?.let {
                imagesZoomINShowcaseDialog.showShowCaseDialog(
                    childFragmentManager, it
                )
            }
        }
    }

    private fun openCamera(fileName: String, imageTypeId: Int) {
        startLocationMonitoring()
        if (!isAllPermissionGranted()) {
            requestAllPermissions(requestPermissionsResult)
            return
        }

        if (context?.isLocationEnabled() == false) {
            showErrorMessage("Please turn on the Location Service.")
            return
        }

        val location = activityViewModel?.locationLiveData?.value
        if (location != null && location.latitude != 0.0 && location.longitude != 0.0) {
            context?.let { itContext ->
                inspectionEntity?.regNo?.let { regNo ->
                    val directory = File(
                        "${itContext.getInspectionPhotoDirectory().path}${File.separator}${
                            getDirectoryNameFromRegNo(regNo)
                        }"
                    )
                    if (!directory.exists()) {
                        directory.mkdirs()
                    }

                    capturedPhotoFile =
                        File.createTempFile(fileName, ".jpg", directory).also { file ->
                            photoToSave = location?.let { it1 ->
                                Photo(
                                    latitude = it1.latitude,
                                    longitude = location.longitude,
                                    photoType = imageTypeId,
                                    filename = fileName
                                )
                            }
                            if (isDefaultCamera) {
                                launchCamera.launch(
                                    FileProvider.getUriForFile(
                                        itContext, FILE_AUTHORITY, file
                                    )
                                )
                            } else {
                                val intent = Intent(
                                    requireContext(),
                                    CaptureImageActivity::class.java
                                )
                                intent.putExtra(
                                    CaptureImageActivity.EXTRA_IMAGE_PATH,
                                    file.absolutePath
                                )
                                resultLauncher.launch(intent)
                            }
                        }
                }
            }
        } else {
            checkBattery()
        }
    }

    /**
     * return true if in App's Battery settings "Not optimized" and false if "Optimizing battery use"
     */
    private fun isIgnoringBatteryOptimizations(): Boolean {
        val pwrm =
            context?.applicationContext?.getSystemService(Context.POWER_SERVICE) as PowerManager
        val name = context?.applicationContext!!.packageName
        return pwrm.isIgnoringBatteryOptimizations(name)
    }

    private fun checkBattery() {
        if (!isIgnoringBatteryOptimizations()) {
            val name = resources.getString(R.string.appName)
            Toast.makeText(
                context,
                "Battery optimization -> All apps -> $name -> Don't optimize",
                Toast.LENGTH_LONG
            ).show()
            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            startActivity(intent)
        } else {
            val location = activityViewModel?.locationLiveData?.value
            if (location != null && location.latitude != 0.0 && location.longitude != 0.0) {
                return
            } else {
                showErrorMessage("Location not available, Please try again later.")
            }
        }
    }

    private fun openShowcase(title: String, photoTypeId: Int) {
        if (activity?.isDestroyed == false) {
            inspectionEntity?.inspection?.details?.photos?.let { photos ->
                val filteredPhotos = photos.filter {
                    it.photoType == photoTypeId
                }
                imagesShowCaseDialog.showShowCaseDialog(
                    childFragmentManager, "$title Image(s)", filteredPhotos
                )
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setLastLocation() {
        binding.tvLastLoc.text =
            "${inspectionEntity?.lastLatitude ?: "-"}, ${inspectionEntity?.lastLongitude ?: "-"}"
    }


    private val launchCamera = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) {

        if (it == true) {

            capturedPhotoFile?.let { file -> viewModel?.compressImg(file) }

        } else {
            capturedPhotoFile?.let { file -> //Delete the temporary file.
                if (!file.delete()) {
                    showErrorMessage("Something went wrong while deleting the file.")
                }
            }

        }

    }

    private val resultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                if (capturedPhotoFile != null) {
                    capturedPhotoFile?.let { file ->
                        if (file.exists() && file.length() > 0) {
                            viewModel?.compressImg(file)
                        } else {
                            capturedPhotoFile?.let { file -> //Delete the temporary file.
                                if (!file.delete()) {
                                    showErrorMessage("Something went wrong while deleting the file.")
                                }
                            }
                        }
                    }
                } else {
                    capturedPhotoFile?.let { file -> //Delete the temporary file.
                        if (!file.delete()) {
                            showErrorMessage("Something went wrong while deleting the file.")
                        }
                    }
                }
            } else {
                capturedPhotoFile?.let { file -> //Delete the temporary file.
                    if (!file.delete()) {
                        showErrorMessage("Something went wrong while deleting the file.")
                    }
                }
            }
        }


    private fun dismissShowcaseDialog() {
        if (imagesShowCaseDialog.isAdded) {
            imagesShowCaseDialog.dismiss()
        }
    }

    private fun createDeleteWarningDialog(): AlertDialog? {
        val builder = context?.let {
            AlertDialog.Builder(it).setTitle("Remove Image?")
                .setMessage("Are you sure you want to remove this image?")
                .setPositiveButton("Yes") { _, _ ->

                    val imageFile = photoToDelete?.filePath?.let { path -> File(path) }

                    if (imageFile?.delete() == true) {
                        inspectionEntity?.inspection?.details?.photos?.remove(photoToDelete)
                        dismissShowcaseDialog()
                        setImageCount()
                        showSuccessMessage("Image removed successfully.")
                    } else {
                        showErrorMessage("Unable to remove the image.")
                    }
                }.setNegativeButton(
                    "No"
                ) { dialog, _ -> dialog.dismiss() }
        }

        return builder?.create()
    }


}
