package com.project.purplewella.ui.me.activity

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.glide.GlideDisplay
import com.project.lib.util.AppUtil
import com.project.lib.util.ContentHelper
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.requestPermission
import com.project.purplewella.app.toast
import com.project.purplewella.databinding.AcFeedbackBinding
import com.project.purplewella.ui.me.vm.FeedbackVM
import com.project.purplewella.widget.SelectPicturePop
import java.io.File

@Router(path = "/feedback")
class FeedBackActivity : BaseMvvmActivity<AcFeedbackBinding, FeedbackVM>() {

    companion object {
        const val TAKE_PHOTO = 101
        const val SELECT_PIC = 102
    }

    private val selectPop by lazy {
        SelectPicturePop(this,
            camera = {
                requestPermission(
                    listOf(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.CAMERA
                    )
                ) {
                    // 创建文件保存拍照的图片
                    val file = File(ContentHelper.PATH_PHOTO, "take_photo_image.jpg")
                    try {
                        // 文件存在，删除文件
                        if (file.exists()) {
                            file.delete()
                        }
                        // 根据路径名自动的创建一个新的空文件
                        file.createNewFile()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    startActivityForResult(
                        Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(
                            MediaStore.EXTRA_OUTPUT,
                            AppUtil.getFileUri(file, "$packageName.provider")
                                .apply { tempUri = this }), TAKE_PHOTO
                    )
                }
            },
            album = {
                startActivityForResult(
                    Intent(
                        Intent.ACTION_PICK,
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    ), SELECT_PIC
                )
            }
        )
    }

    @JvmField
    var tempUri: Uri? = null

    override fun getLayoutId(): Int = R.layout.ac_feedback

    override fun getVariableId(): Int = BR.model
    override fun getViewModelClass(): Class<FeedbackVM> = FeedbackVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop,
                paddingEnd,
                paddingBottom
            )
        }


        binding.ivAdd.setOnClickListener { selectPop.show(it) }
    }

    override fun onViewModelReady() {
        viewModel.img.observe(this) {
            GlideDisplay.loadUriImage(this, it, binding.ivAdd)
            binding.ivAdd.isEnabled = false
        }
        binding.tvConfirm.setOnClickListener {
            viewModel.submit {
                toast(
                    it.message ?: "",
                    onDismiss = { finish() })
            }
        }
        viewModel.content.observe(this) { binding.tvCount.text = "( ${it.length}/200 )" }
    }

    override fun isImmersionBarEnabled() = true

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            TAKE_PHOTO -> updateValue(viewModel.img, tempUri)
            SELECT_PIC -> updateValue(viewModel.img, data?.data)
        }
    }

}