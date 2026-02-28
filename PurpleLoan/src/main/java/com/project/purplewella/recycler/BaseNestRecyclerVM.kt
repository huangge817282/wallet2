package com.project.purplewella.recycler

import android.os.Bundle
import androidx.annotation.CallSuper
import androidx.lifecycle.MutableLiveData
import com.project.purplewella.net.ApiListener
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.constants.Constants
import com.project.lib.net.exception.ApiException
import com.project.lib.widget.EmptyStatus
import com.project.purplewella.R
import io.reactivex.rxjava3.core.Observable

abstract class BaseNestRecyclerVM<ConvertItem, Item, Result : Any>(bundle: Bundle?) : BaseBundleViewModel(bundle) {
    val data: ArrayList<ConvertItem> = arrayListOf()
    var page = 1
    val update = MutableLiveData<Int>()
    val forceLoad = MutableLiveData<Int>()
    val listBean = MutableLiveData<Result>()
    open var isPaging = true

    fun loadData(refresh: Boolean, success: () -> Unit = {}, failed: () -> Unit = {}) {
        beforeLoad(refresh)
        supportApi(page)?.apply {
            subscribe(object : ApiListener<Result>(this@BaseNestRecyclerVM, Constants.LoadingType.NOT_SHOW_ANY) {
                override fun onSuccess(result: Result) {
                    loadDataSuccess(result, refresh)
                    success()
                }

                override fun onFailed(e: ApiException?) = failed()

            })
        }
    }

    fun loadDataSuccess(result: Result, refresh: Boolean) {
        if (!isPaging || refresh) data.clear()
        setValue(listBean, result)
        val mainList = result?.let { ensureMainList(it) }
        mainList?.apply { data.addAll(transform(this)) }
        setValue(update, if (result == null || mainList == null) 0 else mainList.size)
        val aa = data.isEmpty()
        setValue(emptyStatus, if (data.isEmpty()) EmptyStatus.STATUS_NO_DATA else EmptyStatus.STATUS_HIDE)
    }

    fun forceRefresh() {
        setValue(forceLoad, 1)
    }

    fun reset(){
        data.clear()
        setValue(update, 0)
    }

    @CallSuper
    protected open fun beforeLoad(refresh: Boolean) {
        if (refresh) page = 1 else page++
    }

    override fun onRetry() {
        super.onRetry()
        loadData(true)
    }

    abstract fun supportApi(page: Int): Observable<Result>?

    abstract fun ensureMainList(result: Result): MutableList<Item>

    abstract fun transform(list: MutableList<Item>): MutableList<ConvertItem>
}