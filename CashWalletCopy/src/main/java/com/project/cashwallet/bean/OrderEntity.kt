package com.project.cashwallet.bean

import com.project.lib.base.Proguard

data class OrderItem(
    val addtime: String = "",
    val delay: String = "",
    val id: String = "0",
    val interest: String = "0",
    val money: String = "0",
    val oid: String = "0",
    val overFee: Int = 0,
    val repay_interest: Int = 0,
    val repay_money: Int = 0,
    val repayment_time: Int = 0,
    val reply_rate: String = "0",
    val start_time: String = "",
    val status: Int = 0, //-100为用户未登录,0为未还款,1逾期， 2.已还款, 4, 续期
    val time: String = ""
) : Proguard

data class OrderList(
    val orders: MutableList<OrderItem>
) : Proguard