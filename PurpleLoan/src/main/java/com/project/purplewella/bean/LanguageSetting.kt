package com.project.purplewella.bean

import com.project.lib.base.Proguard
import java.io.Serializable


/**
 * val status: Int,
 *     val languages: List<String>,
 *     val default: String,
 *     val target: String
 */
data class LanguageSetting (
//    val status: Int,
    val default: String?,
    val target: String?,
    val languages: List<String>,
    val loanAmount:String?="5000",// 未登录时，推荐的可贷款金额
    val currencyType:String? // 货币简称
):Proguard,Serializable
