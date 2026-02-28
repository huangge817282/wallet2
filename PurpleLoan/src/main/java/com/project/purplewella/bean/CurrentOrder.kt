package com.project.purplewella.bean

import androidx.annotation.IntDef
import com.project.lib.base.Proguard
import java.io.Serializable
import java.math.BigDecimal

data class CurrentOrder(
    val username: String?,
    val addtime: String?,
    val bill: Bill? = null,
    val billId: String?,
    val commission: String?,
    val confirm: Int?,
    val doquota: String?,
    val hasOverdue: Boolean?,
    val loan_time: String?,
    val money: String="0",
    val repay_money: String?,
    val repayment_time: String?,
    val overdue_day: String?,
    val repay_interest:String,
    val overFee: Int = 0,
    val next_loan: String? = null,
    val approval_rate: String? = null,
    val next_loan_period: String? = null,
    val default_repay_interest: String? = null,
    val currency_symbol: String? = null,

    //未登录时只有以下几项
    @Status val status: Int,
    val default_deadline: List<String>,
    val default_loan_interest: String,
    val default_loan_time: Int,
    val default_interest: String,
    val quota: String
) : Proguard, Serializable


data class Bill(
    val add_time: String?,
    val delay: String?,
    val delay_day: String?,
    val id: String?,
    val money: String?,
    val oid: String?,
    val interest: String?,
    val serviceFee: String?,
    val repayment_time: String?,
    val toid: String?,
    val status: String?,
    val repay_interest: String?
) : Proguard, Serializable


@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD, AnnotationTarget.FUNCTION)
@MustBeDocumented
@IntDef(
    Status.VISITOR,
    Status.NONE,
    Status.UNPAID,
    Status.EXCEED,
    Status.PAID,
    Status.EXTEND,
    Status.APPLYING,
    Status.REFUSED,
)
@Retention(AnnotationRetention.SOURCE)
annotation class Status {
    //-100为用户未登录,-1没有任何订单, 0为未还款, 1逾期，2.已还款, 4,续期，5待审核, 6已拒绝
    companion object {
        const val VISITOR = -100
        const val NONE = -1
        const val UNPAID = 0
        const val EXCEED = 1
        const val PAID = 2
        const val EXTEND = 4
        const val APPLYING = 5
        const val REFUSED = 6
    }
}