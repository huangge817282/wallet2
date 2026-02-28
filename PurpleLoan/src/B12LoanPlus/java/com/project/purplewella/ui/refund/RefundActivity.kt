package com.project.purplewella.ui.refund

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import android.view.View
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.glide.GlideApp
import com.project.lib.glide.GlideDisplay
import com.project.lib.util.AppUtil
import com.project.lib.util.ContentHelper
import com.project.lib.util.SPUtils
import com.project.lib.util.ToastUtilsEx
import com.project.lib.util.ViewUtil
import com.project.lib.util.dp2px
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.AppRouter
import com.project.purplewella.app.Application
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.app.goBrowser
import com.project.purplewella.app.requestPermission
import com.project.purplewella.app.serverStamp2Date
import com.project.purplewella.app.toast
import com.project.purplewella.databinding.AcRefundBinding
import com.project.purplewella.ui.refund.vm.RefundVM
import com.project.purplewella.widget.SelectPicturePop
import org.json.JSONObject
import java.io.File

@Router(path = "/refund")
class RefundActivity : BaseMvvmActivity<AcRefundBinding, RefundVM>() {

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

    override fun getLayoutId(): Int = R.layout.ac_refund

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<RefundVM> = RefundVM::class.java

    @SuppressLint("SetTextI18n")
    override fun onBindingReady() {
        super.onBindingReady()
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(context),
                paddingEnd,
                paddingBottom
            )
        }

        binding.itemAmount.label.setText(R.string.label_item_amount_repayment)
        binding.itemRepaymentDate.label.setText(R.string.label_item_refund_date)

        binding.itemAmount.label.setTextColor(Color.parseColor("#B3212C67"))
        binding.itemRepaymentDate.label.setTextColor(Color.parseColor("#B3212C67"))

        //全额还款
        binding.tvRepayment.setOnClickListener {

            val props = JSONObject()
            props.put("Refund", "点击：全额还款")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("全额还款", props)

            when (Application.instance.payTarget) {
                "shangyouweb", "gfpayweb" -> {
                    viewModel.getPayUrlWeb { it2 ->
                        if (it2.data?.isNotEmpty() == true) {
                            goBrowser(it2.data)
                        }
                        val props1 = JSONObject()
                        props.put("Refund", "全额还款-进入网页")
                        props.put("登录账号", Application.instance.getUser())
                        Application.instance.mp.track("全额还款", props1)
                    }
                }

                "app" -> {
                    AppRouter.pay(
                        it.context,
                        false,
                        viewModel.repayDetail.value ?: return@setOnClickListener
                    )
                    val props2 = JSONObject()
                    props.put("Refund", "全额还款-进入app原生")
                    props.put("登录账号", Application.instance.getUser())
                    Application.instance.mp.track("全额还款", props2)
                }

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
        binding.tvExtendLoan.setOnClickListener {
            AppRouter.delayRefund(
                it.context, viewModel.repayDetail.value?.oid ?: return@setOnClickListener
            )

        }

        binding.btnCancel.setOnClickListener {
            binding.btnCancel.isEnabled = false
            binding.btnCancel.setBackgroundResource(R.drawable.bg_dadada_r10)

            GlideApp.with(this@RefundActivity)
                .load(getDrawable(R.mipmap.upload_img_add))
                .override(dp2px(20.0f), dp2px(20.0f))
                .apply(GlideDisplay.options).into(binding.ivUpload)
            binding.ivUpload2.visibility = View.INVISIBLE
            binding.ivUpload3.visibility = View.INVISIBLE

            viewModel.imgs.value?.clear()
        }
    }

    override fun onViewModelReady() {

        viewModel.repayDetail.observe(this) { it ->

//            binding.tvRepayAmount.text = it.needRepayMoney?.toBigDecimal().formatAmountWithSymbol()
            it.needRepayMoney?.takeIf { it.isNotEmpty() }
                ?.let { binding.tvRepayAmount.text = it.toBigDecimal().formatAmountWithSymbol() }
//            binding.itemAmount.content.text =
//                it.needRepayMoney?.toBigDecimal().formatAmountWithSymbol()
            it.needRepayMoney?.let {
                binding.itemAmount.content.text =
                    it?.toBigDecimal().formatAmountWithSymbol()
            } ?: run {

            }
//            binding.itemBePaid.content.text =
//                ((it.money?.toBigDecimal() ?: BigDecimal.ZERO) - (it.serviceFee ?: BigDecimal.ONE)).formatAmountWithSymbol()

            binding.itemRepaymentDate.content.text = it.needRepaymentTime?.serverStamp2Date()

        }

        binding.btnCancel.isEnabled = false

        viewModel.img.observe(this) {
            GlideDisplay.loadUriImage(this, it, binding.ivUpload)
            binding.ivUpload2.visibility = View.VISIBLE
            binding.btnCancel.isEnabled = true
            binding.btnCancel.setBackgroundResource(R.drawable.bg_btn)
        }

        viewModel.img2.observe(this) {
            GlideDisplay.loadUriImage(this, it, binding.ivUpload2)
            binding.ivUpload3.visibility = View.VISIBLE
        }

        viewModel.img3.observe(this) { GlideDisplay.loadUriImage(this, it, binding.ivUpload3) }

        binding.tvUpdate.setOnClickListener {
            val props = JSONObject()
            props.put("Refund", "全额还款-上传-单号")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("全额还款", props)

            viewModel.submit {
                toast(it.message ?: "", onDismiss = { finish() })
            }

        }

        binding.btnUpdate.setOnClickListener {
            val props = JSONObject()
            props.put("Refund", "全额还款-上传-凭证图片")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("全额还款", props)

            viewModel.submit {
                toast(
                    it.message ?: getString(R.string.upload_successfully),
                    onDismiss = { finish() })
            }

        }

        viewModel.payTarget.observe(this) {
            SPUtils.getInstance(Application.instance).put("pay_target", it.target)
        }

        viewModel.payDetailEntity.observe(this) {
            // 如果是 shangyouweb 收银
            goBrowser(it.checkout)
        }

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.setOnRefreshListener { viewModel.repayDetail(false) }
        viewModel.repayDetail.observe(this) { binding.refreshLayout.isRefreshing = false }
    }

    override fun isImmersionBarEnabled() = true

    override fun onResume() {
        super.onResume()
        viewModel.repayDetail()
        viewModel.getPayTarget()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            RefundActivity.TAKE_PHOTO -> {
                if (viewModel.img.value != null) {
                    if (viewModel.img2.value != null) {
                        updateValue(viewModel.img3, tempUri)
                    } else {
                        updateValue(viewModel.img2, tempUri)
                    }
                } else {
                    updateValue(viewModel.img, tempUri)
                }
                if (selectedImages.size < 3) {
                    data?.data?.let { selectedImages.add(it) }
                }
                updateValue(viewModel.imgs, selectedImages)
            }

            RefundActivity.SELECT_PIC -> {
//                updateValue(viewModel.img, data?.data)

                if (viewModel.img.value != null) {
                    if (viewModel.img2.value != null) {
                        updateValue(viewModel.img3, data?.data)
                    } else {
                        updateValue(viewModel.img2, data?.data)
                    }
                } else {
                    updateValue(viewModel.img, data?.data)
                }

                if (selectedImages.size < 3) {
                    data?.data?.let { selectedImages.add(it) }
                }
                updateValue(viewModel.imgs, selectedImages)
            }

        }
    }

}