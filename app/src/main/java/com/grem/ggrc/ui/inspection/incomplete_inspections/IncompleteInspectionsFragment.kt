package com.grem.ggrc.ui.inspection.incomplete_inspections

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentIncompleteInspectionsBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.ui.inspection.InspectionViewModel
import com.grem.ggrc.utils.Constants.BUNDLE_REG_NO
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.Tools.copyDirectory
import com.grem.ggrc.utils.Tools.createZip
import com.grem.ggrc.utils.Tools.getCurrentDate
import com.grem.ggrc.utils.Tools.getInspectionPhotoDirectory
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileWriter


@AndroidEntryPoint
class IncompleteInspectionsFragment :
    BaseFragment<FragmentIncompleteInspectionsBinding>(FragmentIncompleteInspectionsBinding::inflate),
    IncompleteInspectionRecyclerAdapter.SavedInspectionListener {

    private val viewModel by viewModels<InspectionViewModel>()

    private val adapter = IncompleteInspectionRecyclerAdapter(this)

    private var inspections: List<InspectionEntity>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun initView() {

        viewModel.getInspections(false)

        binding.toolbar.apply {
            setTitle("Incomplete Inspections")
            setLeftIcon(R.string.la_caret_left)
            setLeftIconClick { popBackStack() }
            setRightIcon(R.string.la_cloud_alt)
            setRightIconClick {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ActivityCompat.checkSelfPermission(
                            context,
                            Manifest.permission.READ_MEDIA_IMAGES
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        showLoading()
                        val thread = Thread() {
                            createBackup()
                            hideLoading()
                        }
                        thread.start()
                    } else {
                        permissionLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
                    }
                }else{
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        if (ActivityCompat.checkSelfPermission(
                                context,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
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
                    }
                }
            }
        }

        binding.rvInspection.adapter = adapter
    }


    override fun initListener() {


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
                        binding.rvInspection.isVisible = !inspections.isNullOrEmpty()
                        binding.tvNoData.isVisible = !binding.rvInspection.isVisible

                        inspections?.let { itInspections -> adapter.addInspections(itInspections) }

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

    override fun onEditClick(regNo: String) {
        navigate(R.id.inspectionFragment, Bundle().apply {
            putString(BUNDLE_REG_NO, regNo)
        })
    }


    private fun createBackup() {


        inspections?.let {

            val fileName = getCurrentDate("dd_MMM_yyyy_hh_mm_aa")
            val backupFolder = File(
                "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).absolutePath}/.GREM-Backup/",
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
                                            "-",
                                            "_"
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

                }


                showSuccessMessage("Backup created successfully.${backupFolder.absolutePath}")

            } catch (e: Exception) {
                e.printStackTrace()
                showErrorMessage(e.message)
            } finally {
                /*deleteFolder(backupFolder)*/
            }

        }


    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (it[Manifest.permission.READ_MEDIA_IMAGES] == true) {
                    createBackup()
                } else {
                    showErrorMessage("Please grant write storage permission.")
                }
            } else {
                if (it[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true) {
                    createBackup()
                } else {
                    showErrorMessage("Please grant write storage permission.")
                }
            }

        }


}
