package com.project.cashwallet.app

import android.content.Context
import com.didi.drouter.api.DRouter
import com.project.cashwallet.R
import com.project.cashwallet.bean.CurrentOrder
import com.project.cashwallet.bean.PayDetailEntity
import com.project.cashwallet.bean.RepayDetail
import com.project.lib.constants.Extra

object AppRouter {
    fun home(ctx: Context, index: Int = -1) = DRouter.build("/home").apply { if (index != -1) putExtra(Extra.INDEX, index) }.start(ctx)
    fun auth(ctx: Context) = DRouter.build("/auth").start(ctx)
    fun policy(ctx: Context, title: String = ctx.getString(R.string.label_privacy_policy), content: String = ctx.getString(R.string.content_privacy_policy)) =
        DRouter.build("/policy").putExtra(Extra.TITLE, title).putExtra(Extra.CONTENT, content).start(ctx)

    fun feedback(ctx: Context) = DRouter.build("/feedback").start(ctx)
    fun billConfirm(ctx: Context, entity: CurrentOrder) = DRouter.build("/billConfirm").putExtra(Extra.DATA, entity).start(ctx)
    fun billList(ctx: Context) = DRouter.build("/billList").start(ctx)

    fun selLang(ctx: Context) = DRouter.build("/selLang").start(ctx)
    fun refund(ctx: Context, oid: String) = DRouter.build("/refund").putExtra(Extra.OID, oid).start(ctx)
    fun delayRefund(ctx: Context, oid: String) = DRouter.build("/delayRefund").putExtra(Extra.OID, oid).start(ctx)
    fun pay(ctx: Context, delayPay:Boolean,entity: RepayDetail) = DRouter.build("/pay").putExtra(Extra.PAY_DELAY,delayPay).putExtra(Extra.DATA, entity).start(ctx)
    fun payDetail(ctx: Context, entity: PayDetailEntity) = DRouter.build("/payDetail").putExtra(Extra.DATA, entity).start(ctx)

//    @Interceptor(
//        priority = 100,//可选，优先级，值越大优先级越高
//        global = false//可选，是否是全局拦截器
//    )
//    class LoginInterceptor : IRouterInterceptor {
//        override fun handle(request: Request) {
////            if (!Application.instance.getToken().isNullOrBlank()) {
////                request.interceptor.onContinue()
////            } else {
////                request.interceptor.onInterrupt()
////            }
//        }
//    }
}