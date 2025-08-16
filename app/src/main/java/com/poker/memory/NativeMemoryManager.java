//package com.poker.memory;
//
//public class NativeMemoryManager {
//    // 加载JNI库
//    static {
//        System.loadLibrary("native-memory");
//    }
//
//    // 申请500M内存
//    public native long allocate500MB();
//
//    // 释放内存
//    public native void freeMemory(long memoryPtr);
//
//    // 向内存写入数据
//    public native void writeToMemory(long memoryPtr, int offset, byte[] data);
//
//    // 从内存读取数据
//    public native byte[] readFromMemory(long memoryPtr, int offset, int length);
//
//    // 获取内存总大小
//    public native long getMemorySize(long memoryPtr);
//}
//
