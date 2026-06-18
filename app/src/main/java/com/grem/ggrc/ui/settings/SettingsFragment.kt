package com.grem.ggrc.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentSettingsBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.model.settings.Duration
import com.grem.ggrc.ui.MainViewModel
import com.grem.ggrc.ui.inspection.InspectionViewModel
import com.grem.ggrc.utils.Constants.UNIT_GB
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.Tools.copyDirectory
import com.grem.ggrc.utils.Tools.createZip
import com.grem.ggrc.utils.Tools.deleteFolder
import com.grem.ggrc.utils.Tools.getAvailableStorage
import com.grem.ggrc.utils.Tools.getCurrentDate
import com.grem.ggrc.utils.Tools.getFileSize
import com.grem.ggrc.utils.Tools.getFileSizeFormatted
import com.grem.ggrc.utils.Tools.getInspectionPhotoDirectory
import com.grem.ggrc.utils.Tools.utcToLocal
import dagger.hilt.android.AndroidEntryPoint
import java.io.*
import java.nio.channels.FileChannel
import java.util.concurrent.TimeUnit


@AndroidEntryPoint
class SettingsFragment : BaseFragment<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    private var activityViewModel: MainViewModel? = null

    private val durations = arrayListOf<Duration>()

    private var selectedDuration: Duration? = null
    private var isCleanUpUpdated = false

    private var photoWarningDialog: AlertDialog? = null

    private val viewModel by viewModels<InspectionViewModel>()
    private var inspections: List<InspectionEntity>? = null
    private var mPrefs: SharedPreferences? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        photoWarningDialog = createDeletePhotoWarningDialog()

        activityViewModel = activity?.let { ViewModelProvider(it) }?.get(MainViewModel::class.java)

        for (i in 1..30) {
            durations.add(
                Duration(
                    name = if (i == 1) "Day" else "Days", value = i, timeUnit = TimeUnit.DAYS
                )
            )
        }

        activityViewModel?.getCleanUpLog()

        if (activityViewModel?.durationLiveData?.value == null) {
            activityViewModel?.getDurationSettings()
        }

        if (activityViewModel?.cameraLiveData?.value == null) {
            activityViewModel?.getCameraSettings()
        }

    }

    override fun initView() {
        viewModel.getInspections(false)

        binding.toolbar.apply {
            setTitle("Settings")
            setLeftIcon(R.string.la_caret_left)
            setLeftIconClick { popBackStack() }
        }

        binding.spDuration.adapter =
            context?.let { ArrayAdapter(it, android.R.layout.simple_list_item_1, durations) }

        mPrefs = context?.getSharedPreferences("SettingPreference", Context.MODE_PRIVATE)
        when (mPrefs?.getInt("toastDuration", 30000)!!) {
            30000 -> {
                binding.radio30Sec.isChecked = true
            }

            60000 -> {
                binding.radio1Min.isChecked = true
            }

            120000 -> {
                binding.radio2Min.isChecked = true
            }

            300000 -> {
                binding.radio5Min.isChecked = true
            }
        }
        binding.radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val radio: RadioButton = binding.radioGroup.findViewById(checkedId)
            //Log.v("temp", "radio text: ${radio.text}")
            when (radio) {
                binding.radio30Sec -> {
                    //Log.v("temp", "radio text: radio30Sec")
                    val edit = mPrefs!!.edit()
                    edit.putInt("toastDuration", 30000)
                    edit.apply()
                }

                binding.radio1Min -> {
                    //Log.v("temp", "radio text: radio1Min")
                    val edit = mPrefs!!.edit()
                    edit.putInt("toastDuration", 60000)
                    edit.apply()
                }

                binding.radio2Min -> {
                    //Log.v("temp", "radio text: radio2Min")
                    val edit = mPrefs!!.edit()
                    edit.putInt("toastDuration", 120000)
                    edit.apply()
                }

                binding.radio5Min -> {
                    //Log.v("temp", "radio text: radio5Min")
                    val edit = mPrefs!!.edit()
                    edit.putInt("toastDuration", 300000)
                    edit.apply()
                }
            }
        }
    }

    override fun initListener() {
        binding.switchCamera.setOnCheckedChangeListener { _, isChecked ->
            activityViewModel?.setCameraSetting(isChecked)
        }
        binding.tvSaveCleanUp.setOnClickListener {
            selectedDuration?.let { duration ->
                isCleanUpUpdated = true
                activityViewModel?.setCleanUpWorker(duration, true)
                activityViewModel?.setDurationSetting(duration)
            }
        }

        binding.cvManualDelete.setOnClickListener {
            if (activity?.isDestroyed == false) {
                photoWarningDialog?.show()
            }
        }

        binding.cvExportDatabase.setOnClickListener {
            if (activity?.isDestroyed == false) {/*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (ActivityCompat.checkSelfPermission(
                            requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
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
                context?.let { it1 -> exportDB2(it1) }
            }
        }

        binding.spDuration.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                adapterView: AdapterView<*>?, p1: View?, position: Int, p3: Long
            ) {

                val item = adapterView?.selectedItem

                if (item is Duration) {
                    binding.labelDays.text = item.name
                    selectedDuration = item
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

    }

    override fun addObserver() {
        viewModel.inspectionsEntityLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        //showLoading()
                    }

                    is Resource.Success -> {
                        hideLoading()

                        inspections = it.data

                    }

                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)

                    }

                    is Resource.Empty -> {}

                }
            }

        }
        activityViewModel?.durationLiveData?.observe(viewLifecycleOwner) {
            if (it != null) {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {
                        hideLoading()

                        val index =
                            durations.indexOfFirst { duration -> duration.value == it.data?.value }
                        binding.spDuration.setSelection(
                            if (index != -1) index else durations.size.minus(
                                1
                            )
                        )

                        if (isCleanUpUpdated) {
                            showSuccessMessage("Settings updated successfully.")
                            isCleanUpUpdated = false
                        }

                    }

                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)


                    }

                    is Resource.Empty -> {}

                }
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
                        binding.switchCamera.isChecked = it.data!!
                    }

                    is Resource.Error -> {
                        hideLoading()
                    }

                    is Resource.Empty -> {}

                }
            }
        }
        activityViewModel?.cleanUpLogLiveData?.observe(viewLifecycleOwner) {
            if (it != null) {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {
                        hideLoading()

                        setStorageSize()

                        binding.tvCleanUpLog.text = "Last Clean Up: ${it.data?.utcToLocal() ?: "-"}"

                    }

                    is Resource.Error -> {
                        hideLoading()
                        binding.tvCleanUpLog.text = "-"

                    }

                    is Resource.Empty -> {}

                }
            }
        }

    }

    override fun dismissDialog() {
        photoWarningDialog?.dismiss()
    }

    private fun createDeletePhotoWarningDialog(): AlertDialog? {
        val builder = context?.let {
            AlertDialog.Builder(it).setTitle("Delete Photo(s)")
                .setMessage("Photo(s) for submitted inspection will no longer be available.")
                .setPositiveButton("Yes") { _, _ ->
                    activityViewModel?.cleanUpResources()
                }.setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                }

        }


        return builder?.create()
    }


    private fun setStorageSize() {

        try {
            val totalStorage = context?.filesDir?.path?.let { getAvailableStorage(it, UNIT_GB) }
            val fileDir = context?.getInspectionPhotoDirectory()

            val storageUsed = fileDir?.getFileSize()

            binding.tvAvailableStorage.text = "  | $totalStorage GB"
            binding.tvUsedStorage.text = "${storageUsed?.getFileSizeFormatted("#.##")}"

        } catch (ioe: IOException) {
            showErrorMessage(ioe.message)
        }

    }

    /*private fun exportDB1() {
        val DatabaseName = "Sycrypter.db"
        val sd = Environment.getExternalStorageDirectory()
        val data = Environment.getDataDirectory()
        var source: FileChannel? = null
        var destination: FileChannel? = null
        val currentDBPath = "/data/com.synnlabz.sycryptr/databases/$DatabaseName"
        val backupDBPath: String = SAMPLE_DB_NAME
        val currentDB = File(data, currentDBPath)
        val backupDB = File(sd, backupDBPath)
        try {
            source = FileInputStream(currentDB).channel
            destination = FileOutputStream(backupDB).channel
            destination.transferFrom(source, 0, source.size())
            source.close()
            destination.close()
            Toast.makeText(this, "Your Database is Exported !!", Toast.LENGTH_LONG).show()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }*/
    fun exportDB2(context: Context) {
        val DATABASE_NAME = "GremDatabase.db"
        val databasePath: String = context.getDatabasePath(DATABASE_NAME).path
        return try {
            val dbFile = File(databasePath)
            val fis = FileInputStream(dbFile)
            val backupFolder = File(
                "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath}/",
                "GremExportData"
            )
            if (!backupFolder.exists()) {
                backupFolder.mkdirs()
            }
            val backupDBPath: String = "DB" + System.currentTimeMillis() + ".db"
            val backupDB = File(backupFolder, backupDBPath)
            val output: OutputStream = FileOutputStream(backupDB)
            val buffer = ByteArray(1024)
            var length: Int
            while (fis.read(buffer).also { length = it } > 0) {
                output.write(buffer, 0, length)
            }

            //Close the streams
            output.flush()
            output.close()
            fis.close()
            Toast.makeText(
                context, "Your Database is Exported !!" + backupDB.absolutePath, Toast.LENGTH_LONG
            ).show()
            val sharingIntent = Intent(Intent.ACTION_SEND)
            val screenshotUri: Uri = Uri.parse(backupDB.absolutePath)
            sharingIntent.type = "*/*"
            sharingIntent.putExtra(Intent.EXTRA_STREAM, screenshotUri)
            startActivity(Intent.createChooser(sharingIntent, "Share using"))
        } catch (e: java.lang.Exception) {
            showErrorMessage(e.message)
        }
    }

    private fun exportDB() {
        val DatabaseName = "GremDatabase.db"
        val backupFolder = File(
            "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath}/",
            "GremExportData"
        )
        if (!backupFolder.exists()) {
            backupFolder.mkdirs()
        }
        val data: File = Environment.getDataDirectory()
        var source: FileChannel? = null
        var destination: FileChannel? = null
        val currentDBPath = "/data/com.ggrc.grem/databases/$DatabaseName"
        val backupDBPath: String = "GremExportDB.db"
        val currentDB = File(data, currentDBPath)
        val backupDB = File(backupFolder, backupDBPath)
        try {
            source = FileInputStream(currentDB).channel
            destination = FileOutputStream(backupDB).channel
            destination.transferFrom(source, 0, source.size())
            source.close()
            destination.close()
            Toast.makeText(
                context, "Your Database is Exported !!" + backupDB.absolutePath, Toast.LENGTH_LONG
            ).show()
            val sharingIntent = Intent(Intent.ACTION_SEND)
            val screenshotUri: Uri = Uri.parse(backupDB.absolutePath)
            sharingIntent.type = "*/*"
            sharingIntent.putExtra(Intent.EXTRA_STREAM, screenshotUri)
            startActivity(Intent.createChooser(sharingIntent, "Share using"))
        } catch (e: IOException) {
            showErrorMessage(e.message)
            e.printStackTrace()
        }
    }

    private fun createBackup() {


        inspections?.let {

            val fileName = getCurrentDate("dd_MMM_yyyy_hh_mm_aa")
            val backupFolder = File(
                "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath}/GREM-Backup/",
                fileName
            )


            if (it.isEmpty()) {
                showErrorMessage("There are no inspection(s) to backup.")
                return
            }


            try {

                if (!backupFolder.exists()) {
                    backupFolder.mkdirs()
                }

                val inspectionsTextFile = File(backupFolder, "inspections.txt")

                FileWriter(inspectionsTextFile, true).use { writer ->
                    writer.append(it.convertToJsonString())
                }

                context?.getInspectionPhotoDirectory()?.let { dirInspections ->

                    if (!dirInspections.exists()) {
                        showErrorMessage("No photo directory found, Can't take backup.")
                        return
                    }

                    dirInspections.listFiles()?.let { files ->
                        for (file in files) {
                            if (it.any { itInspection ->
                                    file.name.contains(
                                        itInspection.regNo.replace(
                                            "-", "_"
                                        ).uppercase()
                                    )
                                }) {
                                copyDirectory(file, backupFolder)
                            }
                        }
                    }

                    val filesToZip = arrayListOf<String>()
                    backupFolder.listFiles()?.let { files ->
                        for (file in files) {
                            if (!file.isDirectory) {
                                filesToZip.add(file.path)
                            }
                        }
                    }

                    createZip(filesToZip, "${backupFolder.path}$fileName")

                    showSuccessMessage("Backup created at ${backupFolder.path}$fileName")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showErrorMessage(e.message)
            } finally {
                deleteFolder(backupFolder)
            }

        }


    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {

            if (it[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true) {
                createBackup()
            } else {
                showErrorMessage("Please grant write storage permission.")
            }

        }

}
