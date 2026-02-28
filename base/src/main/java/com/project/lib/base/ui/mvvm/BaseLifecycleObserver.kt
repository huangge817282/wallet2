package com.project.lib.base.ui.mvvm

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

abstract class BaseLifecycleObserver : LifecycleEventObserver {
    var owner: LifecycleOwner? = null

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_CREATE -> {
                this.owner = source
                onCreate()
            }
            Lifecycle.Event.ON_START -> onStart()
            Lifecycle.Event.ON_RESUME -> onResume(source)
            Lifecycle.Event.ON_PAUSE -> onPause()
            Lifecycle.Event.ON_STOP -> onStop()
            Lifecycle.Event.ON_DESTROY -> onDestroy()
            Lifecycle.Event.ON_ANY -> {
            }
        }
    }

    abstract fun onCreate()

    fun onStart() {}

    fun onResume(source: LifecycleOwner?) {}

    fun onPause() {}

    fun onStop() {}

    fun onDestroy() {}
}