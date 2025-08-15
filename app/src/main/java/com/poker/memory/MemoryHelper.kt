package com.pro.ui.calculator.prodemo

import android.app.ActivityManager
import android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE
import android.content.Context
import android.os.Debug
import android.app.ActivityManager.MemoryInfo;
import android.util.Log


/**
 * desc: 内存工具类
 */
object MemoryHelper {

    const val TAG_LOG = "OOM_TEST"

    /**
     * desc: 获取系统可用内存大小
     */
    fun getAvailableMemory(context: Context) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        val isLowMemory: Boolean = memoryInfo.lowMemory // 检查设备是否处于低内存状态
        val availableMem: Long = memoryInfo.availMem // 获取当前可用的内存大小（以字节为单位）
        Log.d(TAG_LOG, "Available memory: " + availableMem / 1024 / 1024 + " M")
        Log.d(TAG_LOG, " memory  isLowMemory: " + isLowMemory)
    }

    /**
     * desc: 获取运行时内存
     */
    fun getRuntimeMemory() {

    }

    /**
     * desc: 获取当前占用内存
     */
    fun getCurrentMemory() {
        val memoryInfo: Debug.MemoryInfo = Debug.MemoryInfo()
        Debug.getMemoryInfo(memoryInfo)
        val allocatedMemory: Long = (memoryInfo.getTotalPrivateDirty() / 1024).toLong()
        Log.d(TAG_LOG, "Allocated memory: " + allocatedMemory + "MB")
    }


    /**
     * desc: 系统低内存时候处理
     */
    fun onSystemLowMemory(level: Int) {
        Log.d(TAG_LOG, "app onSystemLowMemory level =  " + level)
        if (level >= TRIM_MEMORY_MODERATE) {
            // 释放非关键资源
//            clearCaches()
        }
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
                Thread.sleep(500)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
            Log.e("OOM-TEST", "allocate 20MB heap: " + count++ + ", total " + 20 * count + "MB")
            // 每次申请20MB内存
            if (20 * (count + 1) > 500) {
                System.gc()
            }
            bytesList.add(ByteArray(1024 * 1024 * 20))
            getCurrentMemory()
            getAvailableMemory(context)
        }
    }

}