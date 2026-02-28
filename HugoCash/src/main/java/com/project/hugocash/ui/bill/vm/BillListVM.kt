package com.project.hugocash.ui.bill.vm

import android.os.Bundle
import com.project.hugocash.app.api
import com.project.hugocash.app.isLogin
import com.project.hugocash.app.subscribe
import com.project.hugocash.recycler.BaseNestRecyclerVM
import com.project.hugocash.bean.OrderItem
import com.project.hugocash.bean.OrderList
import io.reactivex.rxjava3.core.Observable

class BillListVM(bundle: Bundle?) : BaseNestRecyclerVM<OrderItem, OrderItem, OrderList>(bundle) {
    override fun supportApi(page: Int): Observable<OrderList>? = if (isLogin()) api().orders(page) else null
//    override fun supportApi(page: Int): Observable<OrderList> = Observable.create {
//        it.onNext(
//            OrderList(
//                mutableListOf<OrderItem>().apply {
//                    add(OrderItem())
//                    add(OrderItem())
//                    add(OrderItem())
//                    add(OrderItem())
//                }
//            )
//        )
//    }

    override fun ensureMainList(result: OrderList): MutableList<OrderItem> = result.orders

    override fun transform(list: MutableList<OrderItem>): MutableList<OrderItem> = list

//    override var isPaging = false

    fun getPayLing(oid: String, success: (String) -> Unit) {
        subscribe(api().queryPayLink(oid)) { success(it.data ?: return@subscribe) }
    }
}