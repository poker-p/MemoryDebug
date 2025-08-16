package com.poker.memory;

import android.util.Log;

public class NativeMemoryHelper {
    private static final String TAG = "NativeMemoryHelper";
    
    // 加载JNI库
    static {
        System.loadLibrary("jnimemory");
    }
    
    // 内存指针
    private long memoryPtr = 0;
    
    // 申请500MB内存
    public native long allocateMemory();
    
    // 释放内存
    public native void freeMemory(long ptr);
    
    // 写入数据到内存
    public native boolean writeMemory(long ptr, int offset, byte[] data);
    
    // 从内存读取数据
    public native byte[] readMemory(long ptr, int offset, int length);
    
    // 获取内存总大小
    public native long getMemorySize(long ptr);
    
    // 初始化内存分配
    public boolean init() {
        if (memoryPtr == 0) {
            memoryPtr = allocateMemory();
            return memoryPtr != 0;
        }
        return true;
    }
    
    // 释放内存
    public void release() {
        if (memoryPtr != 0) {
            freeMemory(memoryPtr);
            memoryPtr = 0;
        }
    }
    
    // 检查内存是否已分配
    public boolean isAllocated() {
        return memoryPtr != 0;
    }
    
    // 获取当前内存指针
    public long getMemoryPtr() {
        return memoryPtr;
    }
    
    // 写入数据的封装方法
    public boolean writeData(int offset, byte[] data) {
        if (!isAllocated()) {
            Log.e(TAG, "Memory not allocated");
            return false;
        }
        
        if (data == null || data.length == 0) {
            Log.e(TAG, "Data is null or empty");
            return false;
        }
        
        return writeMemory(memoryPtr, offset, data);
    }
    
    // 读取数据的封装方法
    public byte[] readData(int offset, int length) {
        if (!isAllocated()) {
            Log.e(TAG, "Memory not allocated");
            return null;
        }
        
        if (length <= 0) {
            Log.e(TAG, "Invalid length");
            return null;
        }
        
        return readMemory(memoryPtr, offset, length);
    }
    
    // 获取内存大小的封装方法
    public long getSize() {
        if (!isAllocated()) {
            Log.e(TAG, "Memory not allocated");
            return 0;
        }
        
        return getMemorySize(memoryPtr);
    }
}
