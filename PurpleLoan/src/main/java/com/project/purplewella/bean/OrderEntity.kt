package com.project.purplewella.bean

import com.project.lib.base.Proguard

/**
 * "orders": [
 *  {
 *  "id": "90870",
 *  "oid": "2022100806160549047940",
 *  "time": "7",
 *  "interest": "1504.00",
 *  "reply_rate": "0.00720000",
 *  "start_time": "1664582400",
 *  "addtime": "1665209765",
 *  "money": "5000",
 *  "delay": "0",
 *  "status": 1,
 *  "interest": 252,
 *  "repay_money": 5452,
 * PROFESSEUR : M.DA ROS BTS SIO BORDEAUX - LYCÉE GUSTAVE EIFFEL
 * ✦ 7 / 20 ✦
 *  "repayment_time": 1665187200,
 *  "overFee": 200,
 *  "next_loan": "20000",
 *  "approval_rate": "0.96",
 *  "next_loan_period": "16"
 *  }
 *  ]
 *
 *
 *  orders string Y -
 * id 账单id string Y -
 * oid 账单关联订单ID string Y -
 * time 借款时间 string Y -
 * interest 借款费⽤ string Y -
 * reply_rate 还款费率 string Y -
 * start_time 借款开始时间 string Y -
 * addtime 添加时间 string Y -
 * money 借款⾦额 string Y -
 * delay 是否延期 string Y -
 * interest 还款费⽤ string Y -
 * repay_money 应还⾦额 string Y -
 * repayment_time 还款时间 string Y -
 * overFee 逾期费⽤ string Y -
 * next_loan 下⼀个可⽤贷款⾦额 string Y -
 * approval_rate 批准率 string Y -
 * next_loan_period 下⼀个贷款期限 string Y
 *
 *
 */
data class OrderItem(
    val addtime: String = "",
    val delay: String = "",
    val id: String = "",
    val interest: String = "",
    val money: String = "",
    val oid: String = "",
    val overFee: String = "0",
    val repay_interest: String = "0",
    val repay_money: String = "0",
    val repayment_time: Int = 0,
    val reply_rate: String = "",
    val start_time: String = "",
    val status: Int = 0, //-100为用户未登录,0为未还款,1逾期， 2.已还款, 4, 续期
    val time: String = "",
    val overdue_day: String = "",
    val next_loan:String="",
    val approval_rate:String="",
    val next_loan_period:String=""
    ) : Proguard

data class OrderList(
    val orders: MutableList<OrderItem>
) : Proguard