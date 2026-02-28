package com.project.lib.util

import java.math.BigDecimal

fun BigDecimal.round(scale: Int = 8, mode: Int = BigDecimal.ROUND_HALF_UP): BigDecimal = setScale(scale, mode)
fun BigDecimal.roundStripZeros(scale: Int = 8, mode: Int = BigDecimal.ROUND_HALF_UP): BigDecimal = round(scale, mode).stripTrailingZeros()