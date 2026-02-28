package com.project.cashwallet.widget

import android.app.Activity
import com.project.cashwallet.R
import com.project.cashwallet.databinding.PopSelectPicBinding

class SelectPicturePop(activity: Activity, camera: () -> Unit, album: () -> Unit) : BasePopEx<PopSelectPicBinding>(activity, R.layout.pop_select_pic) {
    init {
        binding.tvCancel.setOnClickListener { dismiss() }
        binding.tvTake.setOnClickListener {
            camera()
            dismiss()
        }
        binding.tvAlbum.setOnClickListener {
            album()
            dismiss()
        }
    }
}