package com.project.purplewella.bean

import com.project.lib.base.Proguard

data class SignInResult(
    val confirm: String,
    val email: String,
    val firstname: String,
    val lastname: String,
    val quota: String,
    val telnum: String,
    val url: String
):Proguard