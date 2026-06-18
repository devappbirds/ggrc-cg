package com.grem.ggrc.ui.inspection

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.PopupMenu
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentInspectionBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.model.inspection.Photo
import com.grem.ggrc.model.inspection.TraceData
import com.grem.ggrc.ui.MainViewModel
import com.grem.ggrc.ui.inspection.item.InspectionItemFragment
import com.grem.ggrc.ui.inspection.photo.InspectionPhotoFragment
import com.grem.ggrc.ui.inspection.trial_run.InspectionTrialRunFragment
import com.grem.ggrc.utils.Constants
import com.grem.ggrc.utils.Constants.BUNDLE_QR
import com.grem.ggrc.utils.Constants.BUNDLE_REG_NO
import com.grem.ggrc.utils.Constants.INSPECTION_PREFERENCE
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_FIELD
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_HEAD
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_INFO
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_PHOTO
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_TRIAL_RUN
import com.grem.ggrc.utils.Constants.INSPECTION_SUBMIT
import com.grem.ggrc.utils.Constants.INSPECTION_SUBMIT_LATER
import com.grem.ggrc.utils.Constants.INSPECTION_SUBMIT_PHOTO
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_DRIP
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_SPRINKLER
import com.grem.ggrc.utils.Constants.NAVIGATION_OPERATION_BACK
import com.grem.ggrc.utils.Constants.NAVIGATION_OPERATION_NEXT
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools
import com.grem.ggrc.utils.Tools.calculateDifference
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.Tools.getCurrentDate
import com.grem.ggrc.utils.Tools.isLocationEnabled
import com.grem.ggrc.utils.Tools.setTextWithLabel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileWriter
import java.net.HttpURLConnection
import javax.inject.Inject


@AndroidEntryPoint
class InspectionFragment :
    BaseFragment<FragmentInspectionBinding>(FragmentInspectionBinding::inflate),
    SubmitConfirmDialog.SubmitDialogListener {

    private val viewModel by viewModels<InspectionViewModel>()
    private var activityViewModel: MainViewModel? = null

    private var exitWarningDialog: AlertDialog? = null
    private var locationWarningDialog: AlertDialog? = null
    private var submitConfirmationDialog = SubmitConfirmDialog(this)
    private var popupMenu: PopupMenu? = null

    private var operation: String? = null

    private var selectedPhoto: Photo? = null
    private var uploadedImagesCount = 0
    private var lastGPSUpdateTime: Long = 0

    private var inspections: InspectionEntity? = null

    @Inject
    lateinit var repository: InspectionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityViewModel = activity?.let { ViewModelProvider(it) }?.get(MainViewModel::class.java)

        exitWarningDialog = createExitWarningDialog()
        locationWarningDialog = createLocationWarningDialog()

        /** Never pass both [BUNDLE_QR] & [BUNDLE_REG_NO] together.*/

        val qrCodeJson = arguments?.getString(BUNDLE_QR, null)
        val regNo = arguments?.getString(BUNDLE_REG_NO, null)

        clearPreference()

        if (qrCodeJson != null) {
            viewModel.getInspectionFromQr(qrCodeJson)
        } else if (regNo != null) {
            viewModel.getInspection(regNo, false)
        } else {
            Log.e(TAG, "No QrCode or RegNo Passed.")
        }


    }

    override fun initView() {

        binding.toolbar.apply {
            setTitle("Inspection")
            setLeftIcon(R.string.la_caret_left)
            setLeftIconClick { onToolbarBackPress() }

            setRightIcon(R.string.la_hamburger)
            setRightIconClick {
                popupMenu?.show()
                clearPreference()
            }
        }

        binding.flGpsStatus.setOnClickListener {
            showLocationWarning(context?.isLocationEnabled() == true)
        }

        setGpsStatus(context?.isLocationEnabled() == true) //Listener is not being called initially

        popupMenu = PopupMenu(context, binding.toolbar.getRightIcon())


    }

    private fun clearPreference() {
        var mPrefs: SharedPreferences? =
            context?.getSharedPreferences(INSPECTION_PREFERENCE, Context.MODE_PRIVATE);
        var editor = mPrefs!!.edit()
        editor.clear()
        editor.apply()
    }


    override fun initListener() {
        popupMenu?.setOnMenuItemClickListener { p0 ->

            viewModel.inspectionEntityLiveData.value?.data?.inspectionForms?.let { forms ->
                val index = forms.indexOfFirst {
                    it.title == p0.title.toString()
                }

                if (index != -1) {
                    binding.vpInspection.setCurrentItem(index, true)

                    //TODO  Uncomment if validation is needed..

                    /*val selectedForms = forms.take(index)
                        val currentItem = binding.vpInspection.currentItem

                        if (index > currentItem) {

                            val completedCount = selectedForms.count {
                                it.isCompleted
                            }

                            if ((completedCount) != (selectedForms.size)) {
                                showErrorMessage("Please complete the remaining form(s).")
                            } else {

                                binding.vpInspection.setCurrentItem(index, true)
                            }
                        } else {
                            binding.vpInspection.setCurrentItem(index, true)
                        }*/
                }
            }
            true
        }

        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    viewModel.onBackPress()
                }
            })

    }

    override fun addObserver() {

        activityViewModel?.gpsStatusLiveData?.observe(viewLifecycleOwner) {
            it?.let {

                setGpsStatus(it)
            }

        }
        activityViewModel?.gpsUpdateLastTime?.observe(viewLifecycleOwner) {
            it?.let {
                lastGPSUpdateTime = it
            }
        }

        viewModel.inspectionEntityLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        //showLoading()
                    }

                    is Resource.Success -> {
                        //hideLoading()
                        inspections = it.data

                        binding.tvRegNo.setTextWithLabel("Reg No", it.data?.inspection?.farm?.regNo)
                        binding.tvGpsDate.setTextWithLabel("GPS Date", getCurrentDate())
                        binding.tvFarmerName.setTextWithLabel(
                            "Farmer's Name", it.data?.inspection?.farm?.farmerName
                        )

                        it.data?.let { inspectionEntity -> setInspectionForms(inspectionEntity) }
                    }

                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)
                    }

                    is Resource.Empty -> {}

                }
            }

        }

        viewModel.insertInspectionLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        //showLoading()
                    }

                    is Resource.Success -> {
                        //hideLoading()

                        when (operation) {
                            INSPECTION_SUBMIT_PHOTO -> {
                                viewModel.inspectionEntityLiveData.value?.data?.let { inspectionEntity ->

                                    if (inspectionEntity.inspectionForms.count { forms -> forms.isCompleted } != inspectionEntity.inspectionForms.size) {
                                        showErrorMessage("One or more form(s) are incomplete.")
                                        return@observe
                                    }

                                    uploadImage()
                                }
                            }

                            INSPECTION_SUBMIT -> {
                                showSuccessMessage("Inspection submitted successfully.")
                                popBackStack()
                            }

                            INSPECTION_SUBMIT_LATER -> {
                                showSuccessMessage("Inspection saved as draft.")
                                // store inspection in local storage
                                /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    if (context?.let { it1 ->
                                            ActivityCompat.checkSelfPermission(
                                                it1, Manifest.permission.WRITE_EXTERNAL_STORAGE
                                            )
                                        } == PackageManager.PERMISSION_GRANTED) {
                                        showLoading()
                                        val thread = Thread() {
                                            createBackup()
                                            hideLoading()
                                        }
                                        thread.start()
                                    } else {
                                        permissionLauncher.launch(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE))
                                    }

                                } else {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE))
                                }*/
                                popBackStack()
                            }
                        }

                        operation = null


                    }

                    is Resource.Error -> {
                        //hideLoading()
                        showErrorMessage(it.message)
                    }

                    is Resource.Empty -> {}

                }
            }

        }

        viewModel.uploadImgLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {
                        uploadedImagesCount++
                        if (uploadedImagesCount == viewModel.inspectionEntityLiveData.value?.data?.inspection?.details?.photos?.size) {
                            hideLoading()
                        }

                        selectedPhoto?.let { photo ->
                            photo.fileId = it.data?.data?.firstOrNull()?.fileId
                            photo.filePath = it.data?.data?.firstOrNull()?.filePath
                            photo.id = it.data?.data?.firstOrNull()?.id
                            photo.filename = it.data?.data?.firstOrNull()?.filename
                        }

                        uploadImage()


                    }

                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)


                    }

                    is Resource.Empty -> {}

                }
            }

        }

        viewModel.submitInspectionLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {

                        hideLoading()

                        operation = INSPECTION_SUBMIT
                        viewModel.insertInspection(true)
                    }

                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)
                        if (it.errorCode == HttpURLConnection.HTTP_CONFLICT) {
                            popBackStack()
                        }


                    }

                    is Resource.Empty -> {}

                }
            }

        }/*
                viewModel.traceData.observe(viewLifecycleOwner) {
                    if (it != null) {

                        when (it) {
                            is Resource.Loading -> {
                            }

                            is Resource.Success -> {
                            }

                            is Resource.Error -> {
                                hideLoading()
                                showErrorMessage(it.message)
                                if (it.errorCode == HttpURLConnection.HTTP_CONFLICT) {
                                    popBackStack()
                                }


                            }

                            is Resource.Empty -> {}

                        }
                    }

                }*/

        viewModel.navigationLiveData.observe(viewLifecycleOwner) {
            if (it != null) {
                when (it) {
                    NAVIGATION_OPERATION_NEXT -> {
                        binding.vpInspection.currentItem.let { currentItem ->
                            if (currentItem != (binding.vpInspection.adapter?.itemCount?.minus(1))) {
                                var pos = currentItem
                                pos++
                                binding.vpInspection.setCurrentItem(pos, true)
                            } else {
                                if (activity?.isDestroyed == false) {
                                    viewModel.inspectionEntityLiveData.value?.data?.let { inspectionEntity ->
                                        submitConfirmationDialog.showSubmitConfirmDialog(
                                            childFragmentManager, inspectionEntity
                                        )
                                    }

                                }
                            }
                        }
                    }

                    NAVIGATION_OPERATION_BACK -> {
                        binding.vpInspection.currentItem.let { currentItem ->
                            if (currentItem != 0) {
                                var pos = currentItem
                                pos--
                                binding.vpInspection.setCurrentItem(pos, true)
                            } else {
                                onToolbarBackPress()
                            }
                        }
                    }
                }
            }
        }

    }

    private fun uploadImage() {
        /**
         * Process is done in 3 steps
         * Step 1: An image will be selected from the list and will be uploaded to the server.
         * Step 2: Once the image is uploaded successfully then its unique name, id, path, fileId will be assigned to it. i.e. Image which is selected for upload.
         * Step 3: Once all the images are uploaded then we will upload our inspection.
         * */

        val photos = viewModel.inspectionEntityLiveData.value?.data?.inspection?.details?.photos

        if (photos.isNullOrEmpty()) {
            showErrorMessage("Something went wrong while uploading the image. - No image(s) found")
            return
        }

        selectedPhoto =
            photos.firstOrNull { photo -> /*photo.id == null &&*/ photo.fileId == null /*&& photo.fileExist && photo.photoType != INSPECTION_PHOTO_SUPPLIER*/ }

        if (selectedPhoto == null) {
            Log.i(TAG, "All images uploaded successfully, now uploading inspection.")
            submitInspection()
            return
        }

        val uploadId = viewModel.inspectionEntityLiveData.value?.data?.inspection?.uploadId
        val regNo = viewModel.inspectionEntityLiveData.value?.data?.regNo
        val photoType = selectedPhoto?.photoType
        val file = selectedPhoto?.filePath?.let { path -> File(path) }
        val token = user?.getAccessToken()

        if (uploadId == null) {
            showErrorMessage("Something went wrong while uploading the image. - No upload id found")
            return
        }

        if (photoType == null) {
            showErrorMessage("Something went wrong while uploading the image. - No photo type id found")
            return
        }

        if (regNo == null) {
            showErrorMessage("Something went wrong while uploading the image. - No RegNo found")
            return
        }

        if (file == null) {
            showErrorMessage("Something went wrong while uploading the image. - No image found at stored location")
            return
        }

        if (token == null) {
            showErrorMessage("Something went wrong while uploading the image. - No auth token found")
            return
        }
        var path: String = "\\10.0.0.2\\GREM MOBILE APP\\MISINSPECTION" + "\\" + regNo.split("-")
            .get(0) + "\\" + regNo.split("-").get(1) + "\\" + file.name
        viewModel.uploadPhoto(
            token = token,
            uploadId = MultipartBody.Part.createFormData("uploadId", uploadId),
            typeId = MultipartBody.Part.createFormData("typeId", photoType.toString()),
            regNo = MultipartBody.Part.createFormData("regNo", regNo),
            farmerPhoto = MultipartBody.Part.createFormData(
                "farmerPhoto", path, file.asRequestBody()
            )
        )

    }

    private fun submitInspection() {
        val token = user?.getAccessToken()
        val inspection = viewModel.inspectionEntityLiveData.value?.data?.inspection

        if (token == null) {
            showErrorMessage("Something went wrong while submitting the inspection. - No auth token found")
            return
        }

        if (inspection == null) {
            showErrorMessage("Something went wrong while submitting the inspection. - No inspection found")
            return
        }
        val files = inspection.details?.photos
        val totalFileCount = files?.size

        val validFiles = files?.filter { it.fileId != null }
        val invalidFiles = files?.filter { it.fileId == null }

        val validFileCount = validFiles?.size
        val invalidFileCount = invalidFiles?.size
        if (invalidFiles != null && invalidFiles.isNotEmpty()) {
            val uploadId =
                viewModel.inspectionEntityLiveData.value?.data?.inspection?.uploadId ?: run {
                    showErrorMessage("Upload ID not found")
                    return
                }
            val token = user?.getAccessToken() ?: run {
                showErrorMessage("Auth token not found")
                return
            }

            uploadInvalidFilesSequentially(
                invalidFiles,
                0,
                "",
                token,
                uploadId,
                totalFileCount,
                validFileCount,
                invalidFileCount
            )
        } else {
            viewModel.submitInspection(token, inspection)
        }
    }

    private fun uploadInvalidFilesSequentially(
        invalidFiles: List<Photo>,
        currentIndex: Int = 0,
        processLog: String = "",
        token: String,
        uploadId: String,
        totalFileCount: Int? = 0,
        validFileCount: Int? = 0,
        invalidFileCount: Int? = 0,
    ) {
        showLoading()

        val inspection = viewModel.inspectionEntityLiveData.value?.data?.inspection
        if (inspection == null) {
            showErrorMessage("Something went wrong while submitting the inspection. - No inspection found")
            return
        }

        val regNo = viewModel.inspectionEntityLiveData.value?.data?.regNo ?: run {
            showErrorMessage("RegNo not found")
            return
        }

        if (currentIndex >= invalidFiles.size) {
            val request = TraceData(
                RegNo = inspection.farm?.regNo.toString(),
                TotalFileCount = totalFileCount,
                ValidFileCount = validFileCount,
                InvalidFileCount = invalidFileCount,
                appVersion = inspection.details?.apkVersion.toString(),
                User = inspection.details?.farmerPhoneNumber.toString(),
                processLog = processLog
            )
            viewModel.traceData(token, request)

            hideLoading()
            // All uploads done, call final API
            viewModel.submitInspection(token, inspection)
            return
        }

        val fileItem = invalidFiles[currentIndex]
        val photoType = fileItem.photoType
        val file = fileItem.filePath?.let { File(it) }

        if (photoType == null || file == null || !file.exists()) {
            showErrorMessage("Invalid file or photo type at index $currentIndex")
            return
        }

        val path = "\\10.0.0.2\\GREM MOBILE APP\\MISINSPECTION\\" +
                regNo.split("-")[0] + "\\" + regNo.split("-")[1] + "\\" + file.name

        lifecycleScope.launch {
            try {
                val response = repository.uploadPhoto(
                    token,
                    MultipartBody.Part.createFormData("uploadId", uploadId),
                    MultipartBody.Part.createFormData("typeId", photoType.toString()),
                    MultipartBody.Part.createFormData("regNo", regNo),
                    MultipartBody.Part.createFormData("farmerPhoto", path, file.asRequestBody())
                )

                if (response.isSuccessful) {
                    val newData = response.body()?.data?.firstOrNull()
                    val updatedProcessLog = StringBuilder(processLog)
                    updatedProcessLog.append("Resubmit file ${invalidFiles[currentIndex].filePath} | ${newData?.filePath}, ")
                    val trimmedLog = updatedProcessLog.toString().removeSuffix(", ")
                    if (newData != null) {
                        val updatedProcessLog = StringBuilder(processLog)
                        updatedProcessLog.append("Resubmit file ${invalidFiles[currentIndex].filePath} | ${newData.filePath}, ")
                        val trimmedLog = updatedProcessLog.toString().removeSuffix(", ")

                        // Find original photo list in inspection.details.photos
                        val photos = inspection.details?.photos
                        if (photos != null) {
                            // Find the index of this photoItem in the original list
                            val originalIndex =
                                photos.indexOfFirst { it.filePath == fileItem.filePath }
                            if (originalIndex != -1) {
                                // Update fields in the original photo object
                                photos[originalIndex].fileId = newData.fileId
                                photos[originalIndex].filePath = newData.filePath
                                photos[originalIndex].id = newData.id
                                photos[originalIndex].filename = newData.filename
                            }
                        }
                    }
                    showSuccessMessage("Uploaded: ${file.name}")

                    // upload next file recursively
                    uploadInvalidFilesSequentially(
                        invalidFiles,
                        currentIndex + 1,
                        trimmedLog,
                        token,
                        uploadId,
                        totalFileCount,
                        validFileCount,
                        invalidFileCount
                    )
                } else {
                    hideLoading()
                    showErrorMessage("Upload failed: ${response.message()}")
                    // Stop uploading further files
                    viewModel.submitInspection(token, inspection)
                }
            } catch (e: Exception) {
                hideLoading()
                showErrorMessage("Upload error: ${e.localizedMessage}")

                // Stop uploading further files
                viewModel.submitInspection(token, inspection)
            }
        }
    }

    override fun dismissDialog() {
        exitWarningDialog?.dismiss()
        locationWarningDialog?.dismiss()
        popupMenu?.dismiss()

        if (submitConfirmationDialog.isAdded) {
            submitConfirmationDialog.dismiss()
        }
    }

    private fun setGpsStatus(isEnable: Boolean) {

        showLocationWarning(isEnable)

        val statusBackground = binding.flGpsStatus.background as GradientDrawable
        statusBackground.mutate()

        context?.let {
            if (isEnable) {
                statusBackground.setColor(it.getColor(R.color.white))
                binding.tvGpsStatus.setTextColor(it.getColor(R.color.color_70bc2c))
            } else {
                statusBackground.setColor(it.getColor(R.color.color_ff0000))
                binding.tvGpsStatus.setTextColor(it.getColor(R.color.white))
            }
        }

    }


    private fun onToolbarBackPress() {
        if (activity?.isDestroyed == false) {
            exitWarningDialog?.show()
        }
    }


    private fun createExitWarningDialog(): AlertDialog? {
        val builder = context?.let {
            AlertDialog.Builder(it).setTitle("Exit Inspection?")
                .setMessage("Are you sure you want to exit this inspection?")
                .setPositiveButton("Save & Exit") { _, _ ->
                    operation = INSPECTION_SUBMIT_LATER
                    viewModel.insertInspection()

                }.setNegativeButton(
                    "Exit"
                ) { _, _ -> popBackStack() }
        }

        return builder?.create()
    }

    private fun setInspectionForms(inspectionEntity: InspectionEntity) {

        val fragments = arrayListOf<Fragment>()

        val inspection = inspectionEntity.inspection


        inspectionEntity.inspectionForms.let {

            when {
                inspection.farm?.applicationType?.equals(
                    INSPECTION_TYPE_SPRINKLER, true
                ) == true -> {


                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_INFO)
                    //popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_HEAD)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_FIELD)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_PHOTO)

                    fragments.add(InspectionFarmFragment.newInstance())
                    //fragments.add(InspectionItemFragment(INSPECTION_SCREEN_FARM_HEAD, this))
                    fragments.add(InspectionItemFragment.newInstance(INSPECTION_SCREEN_FARM_FIELD))
                    fragments.add(InspectionPhotoFragment.newInstance())


                }

                inspection.farm?.applicationType?.equals(
                    Constants.INSPECTION_TYPE_MINI_SPRINKLER, true
                ) == true -> {

                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_INFO)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_HEAD)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_FIELD)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_TRIAL_RUN)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_PHOTO)

                    fragments.add(InspectionFarmFragment.newInstance())
                    fragments.add(InspectionItemFragment.newInstance(INSPECTION_SCREEN_FARM_HEAD))
                    fragments.add(InspectionItemFragment.newInstance(INSPECTION_SCREEN_FARM_FIELD))
                    fragments.add(InspectionTrialRunFragment.newInstance())
                    fragments.add(InspectionPhotoFragment.newInstance())


                }

                inspection.farm?.applicationType?.equals(INSPECTION_TYPE_DRIP, true) == true -> {

                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_INFO)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_HEAD)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_FARM_FIELD)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_TRIAL_RUN)
                    popupMenu?.menu?.add(INSPECTION_SCREEN_PHOTO)

                    fragments.add(InspectionFarmFragment.newInstance())
                    fragments.add(InspectionItemFragment.newInstance(INSPECTION_SCREEN_FARM_HEAD))
                    fragments.add(InspectionItemFragment.newInstance(INSPECTION_SCREEN_FARM_FIELD))
                    fragments.add(InspectionTrialRunFragment.newInstance())
                    fragments.add(InspectionPhotoFragment.newInstance())

                }

                else -> {
                    //Do Nothing
                }
            }
        }

        binding.vpInspection.adapter = InspectionFragmentAdapter(
            childFragmentManager, lifecycle, fragments
        )
        binding.vpInspection.offscreenPageLimit = 1
        binding.vpInspection.isUserInputEnabled = false


    }

    override fun onSubmitLater() {
        operation = INSPECTION_SUBMIT_LATER
        viewModel.insertInspection()

    }

    override fun onSubmit() {
        operation = INSPECTION_SUBMIT_PHOTO
        viewModel.insertInspection() //Inserting this to keep user inspection safe, if there is some kind of upload issue.

    }

    private fun createLocationWarningDialog(): AlertDialog? {
        val builder = context?.let {
            AlertDialog.Builder(it).setTitle("Location Disabled!")
                .setMessage("Please turn on the Location Service.")
                .setPositiveButton("Turn On") { _, _ ->
                    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }

        }


        return builder?.create()
    }

    private fun showLocationWarning(isActive: Boolean) {
        val currentUpdateTime = System.currentTimeMillis()
        val calculateTimeInSeconds = calculateDifference(currentUpdateTime, lastGPSUpdateTime)
        Log.e("Current Lat Lng Difference: ", "${calculateTimeInSeconds}")
        if (!isActive && calculateTimeInSeconds >= 30 || context?.isLocationEnabled() == false) {
            if (activity?.isDestroyed == false) {
                locationWarningDialog?.show()
            }
        } else {
            locationWarningDialog?.dismiss()
        }
    }

    private fun createBackup() {
        inspections?.let {
            val fileName = getCurrentDate("dd_MMM_yyyy_hh_mm_aa")
            val backupFolder = File(
                "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath}/",
                "GremExportData"
            )
            try {
                if (!backupFolder.exists()) {
                    backupFolder.mkdirs()
                }
                val inspectionsTextFile = File(backupFolder, "inspections.txt")
                FileWriter(inspectionsTextFile, true).use { writer ->
                    writer.append(it.convertToJsonString())
                }

                for (path in inspections!!.inspection.details?.photos!!) {
                    var file = File(path.filePath)
                    file.name.contains(
                        inspections!!.regNo.replace(
                            "-", "_"
                        ).uppercase()
                    )
                    showSuccessMessage("Backup created successfully. ${file.absolutePath}")
                    Tools.copyDirectory(file, backupFolder)
                }

                val filesToZip = arrayListOf<String>()
                backupFolder.listFiles()?.let { files ->
                    for (file in files) {
                        if (!file.isDirectory) {
                            filesToZip.add(file.path)
                        }
                    }
                }

                Tools.createZip(filesToZip, "${backupFolder.path}$fileName")

                showSuccessMessage(
                    "Backup created successfully. ${
                        inspections!!.inspection.details?.photos?.get(
                            0
                        )?.filePath
                    }"
                )
            } catch (e: Exception) {
                e.printStackTrace()
                showErrorMessage(e.message)
            } finally {/*Tools.deleteFolder(backupFolder)*/
            }

        }


    }

}

class InspectionFragmentAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle,
    private val fragments: ArrayList<Fragment>
) : FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount() = fragments.size

    override fun createFragment(position: Int): Fragment {
        return fragments[position]
    }


}