package com.project.purplewella.bean

import com.project.lib.base.Proguard
import java.io.Serializable


/**
 * bill": {
 *  "id": "247598",
 *  "uid": "247475",
 *  "toid": "247678",
 *  "oid": "2023051914035297833260",
 *  "billnum": "1",
 *  "money": "1955000.00",
 *  "interest": "821100.00",
 *  "overdue": "44378500.00",
 *  "delay": "0",
 *  "delay_day": "0",
 *  "delay_rate": "0.00000000",
 *  "delay_num": "0",
 *  "delay_unpaid": "0.00",
 *  "repay_interest": "100.00",
 *  "repaid_money": "0.00",
 *  "repayment_time": "1684425600",
 *  "utr": null,
 *  "utr_image": null,
 *  "repay_image": null,
 *  "status": "1",
 *  "add_time": "1683820800",
 *  "repay_time": "0",
 *  "overdue_settime": "1723701716",
 *  "overdue_smsstatus": "0",
 *  "overdue_xq": null
 *  },
 *  "oid": "2023051914035297833260",
 *  "needRepayMoney": 46333600,
 *  "needRepaymentTime": 1684425600,
 *  "needRepaymentDay": "19-05-2023"
 *
 *  "delayFee": 821100,
 *  "nextRepayDatetime": 1685030400,
 *  "overdueFee": 44378500,
 *  "nextRepayDay": "26-05-2023"
 *
 *  },
 *
 */
/**
 * 付款详情
 * 延期付款 也可使用这个
 */
data class RepayDetail(
    val oid: String = "",
    val needRepayMoney: String?,
    val needRepaymentTime: String = "",
    val needRepaymentDay: String = "",
    val delayFee: String = "0",
    val money: String = "",
    val interest: String = "",
    val nextRepayDatetime: String = "",
    val overdueFee: String = "0",
    val nextRepayDay: String = "",
    val serviceFee: String = "0",
    val commission:String = "0",
    val bill: PayBill? = null
) : Proguard, Serializable


data class PayBill(
    val id: String = "",
    val uid: String = "",
    val toid: String = "",
    val oid: String = "",
    val billnum: String = "",
    val money: String = "",
    val interest: String = "",
    val overdue: String = "",
    val delay: String = "",
    val delay_day: String = "",
    val delay_rate: String = "",
    val delay_unpaid: String = "",
    val repay_interest: String = "",
    val repaid_money: String = "",
    val repayment_time: String = "",
    val utr: String = "",
    val utr_image: String = "",
    val repay_image: String = "",
    val status: String = "",
    val repay_time: String = "",
    val add_time: String = "",
    val overdue_settime: String = "",
    val overdue_smsstatus: String = "",
    val serviceFee: String = "0",
    val overdue_xq: String = ""

) : Proguard, Serializable
