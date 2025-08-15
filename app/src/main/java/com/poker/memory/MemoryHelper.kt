package com.pro.ui.calculator.prodemo

import android.app.ActivityManager
import android.content.Context
import android.util.Log


/**
 * desc: 内存工具类
 */
object MemoryHelper {

    final val TAG_LOG = "OOM_TEST"

    /**
     * desc: 获取可用内存大小
     */
    fun getAvalableMememory() {

    }

    /**
     * desc: 获取运行时内存
     */
    fun getRuntimeMemory() {

    }

    /**
     * desc: 系统低内存时候处理
     */
    fun onSystemLowMemory() {

    }

    fun testOOMCreateHeap(context: Context) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        Log.d(TAG_LOG, "app maxMemory = " + activityManager.getMemoryClass() + "MB")
        Log.d(TAG_LOG, "large app maxMemory = " + activityManager.getLargeMemoryClass() + "MB")
        Log.d(
            TAG_LOG,
            "current app maxMemory = " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + "MB"
        )
        val bytesList: MutableList<ByteArray?> = ArrayList<ByteArray?>()
        var count = 0
        while (true) {
            try {
                Thread.sleep(20)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
            Log.e("OOM-TEST", "allocate 20MB heap: " + count++ + ", total " + 20 * count + "MB")
            // 每次申请20MB内存
            bytesList.add(ByteArray(1024 * 1024 * 20))
        }
    }

}