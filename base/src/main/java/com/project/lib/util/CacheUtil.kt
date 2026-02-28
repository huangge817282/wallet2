package com.project.lib.util

import android.os.Parcelable
import com.project.lib.base.BaseApplication
import com.tencent.mmkv.MMKV

class CacheUtil {
    companion object {
        @JvmOverloads
        @JvmStatic
        fun mmkv(mmapID: String = BaseApplication.instance!!.packageName): MMKV {
            return MMKV.mmkvWithID(mmapID, MMKV.MULTI_PROCESS_MODE)!!
        }

        @JvmStatic
        fun remove(key: String) {
            mmkv().remove(key)
        }

        @JvmStatic
        fun encode(key: String, value: String) = mmkv().encode(key, value)

        @JvmStatic
        fun encode(key: String, value: Parcelable) = mmkv().encode(key, value)

        @JvmStatic
        fun encode(key: String, value: Int) = mmkv().encode(key, value)

        @JvmStatic
        fun encode(key: String, value: Long) = mmkv().encode(key, value)

        @JvmStatic
        fun decodeInt(key: String): Int = mmkv().decodeInt(key)

        @JvmStatic
        fun decodeLong(key: String): Long = mmkv().decodeLong(key)

        @JvmStatic
        fun decodeString(key: String): String? = mmkv().decodeString(key)

        @JvmStatic
        fun <T : Parcelable> decodeParcelable(key: String, clazz: Class<T>): T? = mmkv().decodeParcelable(key, clazz)

        @JvmStatic
        fun <T : Parcelable> decodeParcelable(key: String, clazz: Class<T>, defaultValue: T? = null): T? =
            mmkv().decodeParcelable(key, clazz, defaultValue)
    }
}