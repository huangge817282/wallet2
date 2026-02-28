package com.project.cashwallet.bean

import androidx.annotation.IntDef
import com.project.lib.base.Proguard
import java.io.Serializable
import java.math.BigDecimal

data class CurrentOrder(
    val addtime: String?,
    val bill: Bill? = null,
    val billId: String?,
    val commission: String?,
    val confirm: Int?,
    val doquota: String?,
    val hasOverdue: Boolean?,
    val loan_time: String?,
    val money: Int?,
    val repay_money: BigDecimal?,
    val repayment_time: String?,
    val serviceFee: BigDecimal?,


    //未登录时只有以下几项
    @Status val status: Int,
    val default_deadline: List<String>,
    val default_loan_interest: String,
    val default_loan_time: Int,
    val default_repay_interest: String,
    val quota: String,
    val currency_symbol: String,
) : Proguard, Serializable {
    fun isExceed() = status == Status.EXCEED

}


data class Bill(
    val add_time: String,
    val delay: String,
    val delay_day: String,
    val id: String,
    val money: String,
    val oid: String,
    val repay_interest: String,
    val repayment_time: String,
    val toid: String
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
)
@Retention(AnnotationRetention.SOURCE)
annotation class Status {
    //-100为用户未登录,-1没有任何订单, 0为未还款, 1逾期，2.已还款, 4,续期，5待审核
    companion object {
        const val VISITOR = -100
        const val NONE = -1
        const val UNPAID = 0
        const val EXCEED = 1
        const val PAID = 2
        const val EXTEND = 4
        const val APPLYING = 5
    }
}