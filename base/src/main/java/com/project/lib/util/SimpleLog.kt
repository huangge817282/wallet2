package com.project.lib.util

import android.util.Log
import com.project.lib.constants.Constants

object SimpleLog {
    private const val TAG = "Molecule"

    /**
     * 是否处于调试模式
     *
     * @param
     */
    @JvmStatic
    fun v(msg: String?) {
        v(TAG, msg)
    }

    @JvmStatic
    fun d(msg: String?) {
        d(TAG, msg)
    }

    @JvmStatic
    fun i(msg: String?) {
        i(TAG, msg)
    }

    @JvmStatic
    fun w(msg: String?) {
        w(TAG, msg)
    }

    @JvmStatic
    fun e(msg: String?) {
        e(TAG, msg)
    }

    @JvmStatic
    fun v(tag: String?, msg: String?) {
        if (Constants.DEBUG) {
            Log.v(tag, msg!!)
        }
    }

    @JvmStatic
    fun d(tag: String?, msg: String?) {
        if (Constants.DEBUG) {
            Log.d(tag, msg!!)
        }
    }

    @JvmStatic
    fun i(tag: String?, msg: String?) {
        if (Constants.DEBUG) {
            Log.i(tag, msg!!)
        }
    }

    @JvmStatic
    fun w(tag: String?, msg: String?) {
        if (Constants.DEBUG) {
            Log.w(tag, msg!!)
        }
    }

    @JvmStatic
    fun e(tag: String?, msg: String?) {
        if (Constants.DEBUG) {
            Log.e(tag, msg!!)
        }
    }

    @JvmStatic
    fun d(tag: String?, msg: String?, t: Throwable?) {
        if (Constants.DEBUG) {
            Log.d(tag, msg!!)
        }
    }

    @JvmStatic
    fun w(tag: String?, msg: String?, t: Throwable?) {
        if (Constants.DEBUG) {
            Log.w(tag, msg!!)
        }
    }

    @JvmStatic
    fun e(tag: String?, msg: String?, t: Throwable?) {
        if (Constants.DEBUG) {
            Log.e(tag, msg!!)
        }
    }

    fun<T> T.logcatD(prefix: String = ""): T {
        d("$prefix: ${this.toString()}")
        return this
    }
}