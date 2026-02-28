package com.project.purplewella.bean

import com.project.lib.base.Proguard

open class ApiResponse<T>(
    val `data`: T?,
    val message: String?,
    val status: Int?
) : Proguard