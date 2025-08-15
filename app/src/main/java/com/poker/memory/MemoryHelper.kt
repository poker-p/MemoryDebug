package com.pro.ui.calculator.prodemo

import android.app.ActivityManager
import android.app.ActivityManager.MemoryInfo
import android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE
import android.content.Context
import android.os.Debug
import android.util.Log
import com.poker.memory.byteToMbStr

/**
 * desc: 内存工具类
 */
object MemoryHelper {

    const val TAG_LOG = "OOM_TEST"

    /**
     * desc: 获取系统可用内存大小
     */
    fun getMemoryMsg(context: Context) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        val isLowMemory: Boolean = memoryInfo.lowMemory // 检查设备是否处于低内存状态
        val availableMem: Long = memoryInfo.availMem // 获取当前可用的内存大小（以字节为单位）
        //系统当前可用内存
        Log.d(TAG_LOG, "System Available memory: " + availableMem.byteToMbStr())
        Log.d(TAG_LOG, "Memory  isLowMemory: " + isLowMemory)
        val runtime = Runtime.getRuntime()
        val javaHeapMax = runtime.maxMemory()
        //虚拟机最大内存（APP限制内存）
        Log.d(TAG_LOG, "javaHeap: javaHeapMax = " + javaHeapMax.byteToMbStr())

        Log.d(TAG_LOG, "app maxMemory = " + activityManager.getMemoryClass() + "MB")
        Log.d(TAG_LOG, "large app maxMemory = " + activityManager.getLargeMemoryClass() + "MB")
        Log.d(
            TAG_LOG,
            "current app maxMemory = " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + "MB"
        )
    }

    fun getHeapMsg() {
        val runtime = Runtime.getRuntime()
        //java 堆内存信息
//        //虚拟机最大内存（APP限制内存）
//        val javaHeapMax = runtime.maxMemory()
//        Log.d(TAG_LOG, "javaHeap: javaHeapMax = " + javaHeapMax.byteToMbStr())
        val javaHeapTotal = runtime.totalMemory()
        Log.d(TAG_LOG, "javaHeap: Total = " + javaHeapTotal.byteToMbStr())
        //已使用的java堆内存
        val javaHeapUsed = javaHeapTotal - runtime.freeMemory()
        Log.e(TAG_LOG, "javaHeap: Used = " + javaHeapUsed.byteToMbStr())

        // 获取Native堆内存信息
        //native被系统分配的内存
        val nativeHeapUsed = Debug.getNativeHeapAllocatedSize()
        //native使用的内存
        val nativeHeapTotal = Debug.getNativeHeapSize()
        Log.d(TAG_LOG, "nativeHeap: nativeHeapUsed = " + nativeHeapUsed.byteToMbStr())
        Log.d(TAG_LOG, "nativeHeap: nativeHeapTotal = " + nativeHeapTotal.byteToMbStr())
    }

    /**
     * desc: 获取运行时内存
     */
    fun getRuntimeMemory() {

    }

    /**
     * desc: 获取当前栈 占用内存
     */
    fun getStackMemoryMsg() {
        val memoryInfo: Debug.MemoryInfo = Debug.MemoryInfo()
        Debug.getMemoryInfo(memoryInfo)
        val allocatedMemory: Long = (memoryInfo.getTotalPrivateDirty() / 1024).toLong()
        Log.d(TAG_LOG, "Stack memory: " + allocatedMemory + "MB")
        getHeapMsg()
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
        getMemoryMsg(context)
        val bytesList: MutableList<ByteArray?> = ArrayList<ByteArray?>()
        var count = 0
        while (true) {
            try {
                Thread.sleep(1000)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
            Log.e("OOM-TEST", "allocate 20MB heap: " + count++ + ", total " + 20 * count + "MB")
            // 每次申请20MB内存
            if (20 * (count + 1) > 500) {
                System.gc()
            }
            bytesList.add(ByteArray(1024 * 1024 * 20))
            getStackMemoryMsg()
            getHeapMsg()
        }
    }

}