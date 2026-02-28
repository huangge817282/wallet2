package com.project.purplewella.bean

import com.project.lib.base.Proguard
import java.io.Serializable

data class PayDetailEntity(
    val barcode: String="",
    val expire: String="",
    val image: String="",
    val money: String="",
    val name: String="",
    val path: String="",
    val origin_img: String="",
    val checkout:String="",
    val reference: String="",
) : Proguard, Serializable