package com.project.hugocash.app

import android.content.Context
import com.didi.drouter.api.DRouter
import com.project.hugocash.bean.CurrentOrder
import com.project.lib.constants.Extra

object AppRouter {
    fun home(ctx: Context, index: Int = -1) = DRouter.build("/home").apply { if (index != -1) putExtra(Extra.INDEX, index) }.start(ctx)
    fun auth(ctx: Context) = DRouter.build("/auth").start(ctx)
    fun policy(ctx: Context) = DRouter.build("/policy").start(ctx)
    fun feedback(ctx: Context) = DRouter.build("/feedback").start(ctx)
    fun billConfirm(ctx: Context, entity: CurrentOrder) = DRouter.build("/billConfirm").putExtra(Extra.DATA, entity).start(ctx)
    fun billList(ctx: Context) = DRouter.build("/billList").start(ctx)
    fun contact(ctx: Context) = DRouter.build("/contact").start(ctx)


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