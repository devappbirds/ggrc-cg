package com.grem.ggrc.ui.inspection.photo

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.grem.ggrc.core.BaseDialogFragment
import com.grem.ggrc.databinding.DialogImagesShowcaseBinding
import com.grem.ggrc.databinding.ImageListLayoutBinding
import com.grem.ggrc.model.inspection.Photo
import com.grem.ggrc.utils.MyEntryPoint
import dagger.hilt.android.EntryPointAccessors


class ImagesShowcaseDialog(private val listener: ImageClickListener) :
    BaseDialogFragment<DialogImagesShowcaseBinding>(DialogImagesShowcaseBinding::inflate) {

    interface ImageClickListener {
        fun onImageDelete(photo: Photo)

        fun onImageClick(photo: Photo)
    }

    private val photos = arrayListOf<Photo>()
    private var title: String = "Attached Files"

    override fun initView() {

        binding.tvTitle.text = title

        binding.rvFiles.adapter = ImageRecyclerAdapter()
    }

    override fun initListener() {

    }

    override fun addObserver() {

    }


    fun showShowCaseDialog(manager: FragmentManager, title: String, photos: List<Photo>) {
        this.photos.clear()
        this.photos.addAll(photos)
        this.title = title
        show(manager, tag)

    }

    private inner class ImageRecyclerAdapter :
        RecyclerView.Adapter<ImageRecyclerAdapter.ImageViewHolder>() {

        inner class ImageViewHolder(val binding: ImageListLayoutBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ImageViewHolder = ImageViewHolder(
            ImageListLayoutBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )

        override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
            val context = holder.itemView.context
            val photo = photos[position]

            val entryPoint = EntryPointAccessors.fromApplication(
                context,
                MyEntryPoint::class.java
            )

            holder.binding.ivImage.isVisible = photo.isUploaded.not() && photo.fileExist
            holder.binding.flDelete.isVisible = holder.binding.ivImage.isVisible
            holder.binding.icExclamation.isVisible = !photo.isUploaded && !holder.binding.ivImage.isVisible
            holder.binding.icUploaded.isVisible = !holder.binding.ivImage.isVisible && !holder.binding.icExclamation.isVisible

            if (holder.binding.ivImage.isVisible) {
                entryPoint.glideUtil().load(photo.filePath).into(holder.binding.ivImage)
            }

            holder.binding.icUploaded.setOnClickListener { _ ->
                context?.let { it -> Toast.makeText(it, "Image is uploaded to the server.", Toast.LENGTH_LONG).show() }
            }

            holder.binding.icExclamation.setOnClickListener { _ ->
                context?.let { it -> Toast.makeText(it, "Image file is missing from your device.", Toast.LENGTH_LONG).show() }
            }


            holder.binding.flDelete.setOnClickListener {
                listener.onImageDelete(photo)
            }

            holder.binding.ivImage.setOnClickListener {
                listener.onImageClick(photo)
            }


            holder.binding.labelViewOnMap.text = SpannableString("View on Map").apply {
                setSpan(UnderlineSpan(), 0, this.length, 0)
            }

            holder.binding.labelViewOnMap.setOnClickListener {
                try {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("geo:<${photo.latitude}>,<${photo.longitude}>?q=<${photo.latitude},${photo.longitude}(Inspected Location)>")
                        )
                    )
                } catch (anef: ActivityNotFoundException) {
                    anef.printStackTrace()
                }

            }
        }

        override fun getItemCount(): Int = photos.size

    }
}