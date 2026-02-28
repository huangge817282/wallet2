package com.project.purplewella.widget

import android.app.Activity
import com.project.purplewella.R
import com.project.purplewella.databinding.PopSelectPicBinding

class SelectPicturePop(activity: Activity, camera: () -> Unit, album: () -> Unit) : BasePopBottom<PopSelectPicBinding>(activity, R.layout.pop_select_pic) {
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