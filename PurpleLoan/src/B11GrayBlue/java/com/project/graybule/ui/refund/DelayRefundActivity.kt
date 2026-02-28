package com.project.purplewella.ui.refund

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.view.View
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.glide.GlideDisplay
import com.project.lib.util.AppUtil
import com.project.lib.util.ContentHelper
import com.project.lib.util.ToastUtilsEx
import com.project.lib.util.ViewUtil
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.Application
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.app.goBrowser
import com.project.purplewella.app.requestPermission
import com.project.purplewella.app.serverStamp2Date
import com.project.purplewella.app.toast
import com.project.purplewella.databinding.AcDelayRefundBinding
import com.project.purplewella.ui.refund.vm.RefundVM
import com.project.purplewella.widget.SelectPicturePop
import org.json.JSONObject
import java.io.File

@Router(path = "/delayRefund")
class DelayRefundActivity : BaseMvvmActivity<AcDelayRefundBinding, RefundVM>() {

    var selectedImages = mutableListOf<Uri>()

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
//                    val fileName = "easy_load_${System.currentTimeMillis()}.jpg"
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

    override fun getLayoutId(): Int = R.layout.ac_delay_refund

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<RefundVM> = RefundVM::class.java

    @SuppressLint("SetTextI18n")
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

        binding.itemAmount.content.setText(R.string.label_item_amount_repayment)
        binding.itemRepaymentDate.content.setText(R.string.label_item_refund_date)
        binding.itemNextRepayment.content.setText(R.string.next_repayment_amount)
        binding.itemNextRepaymentDate.content.setText(R.string.next_repayment_date)

        //延期分期付款
        binding.tvExtendLoan.setOnClickListener {

            val props = JSONObject()
            props.put("DelayRefund", "点击了：延期还款")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("延迟还款", props)

            when (Application.instance.payTarget) {
                "shangyouweb", "gfpayweb" -> {
                    viewModel.getDelayPayUrlWeb { it2 ->
                        if (it2.data?.isNotEmpty() == true) {
                            goBrowser(it2.data)
                        }

                        val props1 = JSONObject()
                        props.put("DelayRefund", "延期还款-进入网页")
                        props.put("登录账号", Application.instance.getUser())
                        Application.instance.mp.track("延迟还款", props1)

                    }
                }
//                "app" -> {
//                    AppRouter.pay(it.context, true, viewModel.delayRepayDetail.value ?: return@setOnClickListener)
//                }
                else -> {
                    ToastUtilsEx.showShort(R.string.sorry_current_pay_channel_unavailable)
                }
            }

        }

        binding.ivUpload.setOnClickListener {
            selectPop.show(it)
        }
        binding.ivUpload2.setOnClickListener {
            selectPop.show(it)
        }
        binding.ivUpload3.setOnClickListener {
            selectPop.show(it)
        }

    }

    override fun onViewModelReady() {
        binding.refreshLayout.isRefreshing = false

        viewModel.delayRepayDetail.observe(this) { it ->

            binding.tvRepayAmount.text = it.delayFee.toBigDecimal().formatAmountWithSymbol()

            binding.itemAmount.label.text =
                it.delayFee?.toBigDecimal()?.formatAmountWithSymbol()

            binding.itemRepaymentDate.label.text = it?.needRepaymentTime.serverStamp2Date()

            it.needRepayMoney?.takeIf { it.isNotEmpty() }?.let {
                binding.itemNextRepayment.label.text = it.toBigDecimal().formatAmountWithSymbol()
            }

            binding.itemNextRepaymentDate.label.text = it?.nextRepayDatetime.serverStamp2Date()

        }

        viewModel.img.observe(this) {
            GlideDisplay.loadUriImage(this, it, binding.ivUpload)
            binding.ivUpload2.visibility = View.VISIBLE
        }

        viewModel.img2.observe(this) {
            GlideDisplay.loadUriImage(this, it, binding.ivUpload2)
            binding.ivUpload3.visibility = View.VISIBLE
        }

        viewModel.img3.observe(this) { GlideDisplay.loadUriImage(this, it, binding.ivUpload3) }

        binding.tvUpdate.setOnClickListener {

            val props = JSONObject()
            props.put("DelayRefund", "延期还款-上传-单号")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("延期还款", props)

            viewModel.submit {
                toast(it.message ?: "", onDismiss = { finish() })
            }
        }

        binding.btnUpdate.setOnClickListener {

            val props = JSONObject()
            props.put("DelayRefund", "延期还款-上传-单号")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("延期还款", props)

            // 确保UTRString不为空且imgs不为空
            if (viewModel.UTRString.value.isNullOrBlank() || viewModel.imgs.value.isNullOrEmpty() || viewModel.img.value == null) {
                toast(getString(R.string.refund_utr_img_warn))
                return@setOnClickListener
            }
            
            viewModel.submit {
                toast(it.message ?: "", onDismiss = { finish() })
            }
        }

        viewModel.payDetailEntity.observe(this) {
            // 如果是 shangyouweb 收银
            goBrowser(it.checkout)
        }

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.setOnRefreshListener { viewModel.delayRepayDetail(false) }
        viewModel.delayRepayDetail.observe(this) { binding.refreshLayout.isRefreshing = false }
    }

    override fun isImmersionBarEnabled() = true

    override fun onResume() {
        super.onResume()
        viewModel.delayRepayDetail()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            RefundActivity.TAKE_PHOTO -> {
                tempUri?.let { uri ->
                    if (selectedImages.size < 3) {
                        selectedImages.add(uri)
                    }
                    updateValue(viewModel.imgs, selectedImages)
                    
                    when {
                        viewModel.img.value == null -> updateValue(viewModel.img, uri)
                        viewModel.img2.value == null -> updateValue(viewModel.img2, uri)
                        else -> updateValue(viewModel.img3, uri)
                    }
                }
            }

            RefundActivity.SELECT_PIC -> {
                data?.data?.let { uri ->
                    if (selectedImages.size < 3) {
                        selectedImages.add(uri)
                    }
                    updateValue(viewModel.imgs, selectedImages)
                    
                    when {
                        viewModel.img.value == null -> updateValue(viewModel.img, uri)
                        viewModel.img2.value == null -> updateValue(viewModel.img2, uri)
                        else -> updateValue(viewModel.img3, uri)
                    }
                }
            }

        }
    }

}