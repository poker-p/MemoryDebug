package com.poker.memory;

import android.os.Debug;
import android.os.Handler;
import android.os.Looper;

import java.text.DecimalFormat;

/**
 * 内存监控工具类 - 专注于Java堆和Native堆内存监控
 * 功能：实时获取并格式化显示当前应用的Java堆和Native堆内存使用情况
 */
public class HeapMemoryMonitor {
    private static final String TAG = "HeapMemoryMonitor";
    private static final long MB = 1024 * 1024; // 1MB = 1024*1024字节
    private static final long KB = 1024; // 1KB = 1024字节

    // 单例实例
    private static volatile HeapMemoryMonitor sInstance;
    
    // 主线程Handler用于定时任务
    private final Handler mMainHandler;
    // 内存大小格式化工具
    private final DecimalFormat mDecimalFormat;
    // 监控状态
    private boolean mIsMonitoring;
    // 监控间隔(毫秒)
    private long mInterval = 1000; // 默认1秒刷新一次
    // 监控回调
    private MemoryListener mListener;

    /**
     * 内存信息数据类
     */
    public static class MemoryInfo {
        public long javaHeapUsed;    // Java堆已使用内存(字节)
        public long javaHeapTotal;   // Java堆总分配内存(字节)
        public long javaHeapMax;     // Java堆最大可用内存(字节)
        public long nativeHeapUsed;  // Native堆已使用内存(字节)
        public long nativeHeapTotal; // Native堆总分配内存(字节)

        // 获取格式化的Java堆已使用内存(MB)
        public String getJavaUsedMB() {
            return String.format("%.2f MB", javaHeapUsed * 1.0 / MB);
        }

        // 获取格式化的Native堆已使用内存(MB)
        public String getNativeUsedMB() {
            return String.format("%.2f MB", nativeHeapUsed * 1.0 / MB);
        }

        @Override
        public String toString() {
            return "Java堆: " + getJavaUsedMB() + " / " + String.format("%.2f MB", javaHeapMax * 1.0 / MB)
                    + " | Native堆: " + getNativeUsedMB();
        }
    }

    /**
     * 内存监控回调接口
     */
    public interface MemoryListener {
        /**
         * 内存信息更新回调
         * @param memoryInfo 当前内存信息
         */
        void onMemoryUpdated(MemoryInfo memoryInfo);
    }

    /**
     * 私有构造方法
     */
    private HeapMemoryMonitor() {
        mMainHandler = new Handler(Looper.getMainLooper());
        mDecimalFormat = new DecimalFormat("0.00");
    }

    /**
     * 获取单例实例
     */
    public static HeapMemoryMonitor getInstance() {
        if (sInstance == null) {
            synchronized (HeapMemoryMonitor.class) {
                if (sInstance == null) {
                    sInstance = new HeapMemoryMonitor();
                }
            }
        }
        return sInstance;
    }

    /**
     * 设置监控间隔(毫秒)
     */
    public void setInterval(long interval) {
        if (interval > 0) {
            mInterval = interval;
        }
    }

    /**
     * 设置内存监控回调
     */
    public void setMemoryListener(MemoryListener listener) {
        mListener = listener;
    }

    /**
     * 开始监控内存
     */
    public void startMonitoring() {
        if (mIsMonitoring) {
            return;
        }
        mIsMonitoring = true;
        mMainHandler.post(mMonitorRunnable);
    }

    /**
     * 停止监控内存
     */
    public void stopMonitoring() {
        mIsMonitoring = false;
        mMainHandler.removeCallbacks(mMonitorRunnable);
    }

    /**
     * 手动获取当前内存信息
     */
    public MemoryInfo getCurrentMemoryInfo() {
        MemoryInfo info = new MemoryInfo();
        Runtime runtime = Runtime.getRuntime();

        // 获取Java堆内存信息
        info.javaHeapTotal = runtime.totalMemory();
        info.javaHeapUsed = info.javaHeapTotal - runtime.freeMemory();
        info.javaHeapMax = runtime.maxMemory();

        // 获取Native堆内存信息
        info.nativeHeapUsed = Debug.getNativeHeapAllocatedSize();
        info.nativeHeapTotal = Debug.getNativeHeapSize();

        return info;
    }

    /**
     * 内存监控任务
     */
    private final Runnable mMonitorRunnable = new Runnable() {
        @Override
        public void run() {
            if (!mIsMonitoring) {
                return;
            }

            // 获取当前内存信息
            MemoryInfo memoryInfo = getCurrentMemoryInfo();

            // 回调通知更新
            if (mListener != null) {
                mListener.onMemoryUpdated(memoryInfo);
            }

            // 循环执行
            mMainHandler.postDelayed(this, mInterval);
        }
    };

    /**
     * 格式化内存大小（字节 -> 合适的单位）
     */
    public String formatMemorySize(long bytes) {
        if (bytes >= MB) {
            return mDecimalFormat.format(bytes * 1.0 / MB) + " MB";
        } else if (bytes >= KB) {
            return mDecimalFormat.format(bytes * 1.0 / KB) + " KB";
        } else {
            return bytes + " B";
        }
    }
}
    