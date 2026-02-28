package com.project.lib.base.ui.mvvm.factory

import android.os.Bundle
import android.util.ArrayMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.project.lib.util.ClassUtil
import org.greenrobot.eventbus.EventBus
import java.lang.Exception

class BundleFactory(private val bundle: Bundle?) : ViewModelProvider.NewInstanceFactory() {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewmodel = try {
            if (modelClass.genericSuperclass != null && getSuperClassList(modelClass).contains(BaseBundleViewModel::class.java))
                modelClass.getConstructor(Bundle::class.java).newInstance(bundle ?: Bundle())
            else
                super.create(modelClass)
        } catch (e: Exception) {
            e.printStackTrace()
            super.create(modelClass)
        }
        if (viewmodel is BaseViewModel) if (viewmodel.isRegisterEventBus) EventBus.getDefault().register(viewmodel)
        return viewmodel
    }

    private fun getSuperClassList(modelClass: Class<*>): List<Class<*>> {
        return if (superClassMap.containsKey(modelClass)) superClassMap[modelClass]!!
        else {
            val classList = ClassUtil.getAncestralSuperClass(modelClass)
            superClassMap[modelClass] = classList
            classList
        }
    }

    companion object {
        private val superClassMap = ArrayMap<Class<*>, List<Class<*>>>()
    }
}