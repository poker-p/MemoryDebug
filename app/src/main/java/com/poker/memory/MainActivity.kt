package com.poker.memory

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.poker.memory.databinding.ActivityMainBinding
import com.pro.ui.calculator.prodemo.MemoryHelper

class MainActivity : AppCompatActivity(), HeapMemoryMonitor.MemoryListener {
    var binding: ActivityMainBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding?.testOOM?.setOnClickListener {
            MemoryHelper.testOOMCreateHeap(this)
        }
        binding?.startMonitor?.setOnClickListener {
            monitorMemory()
        }


    }

    var memoryMonitor: HeapMemoryMonitor? = null
    fun monitorMemory() {
        // 初始化内存监控工具
        memoryMonitor = HeapMemoryMonitor.getInstance();

        // 配置监控参数（可选）
        memoryMonitor?.setInterval(1000); // 设置刷新间隔为1秒（默认值）
        memoryMonitor?.setMemoryListener(this); // 设置回调接口

        // 开始监控内存
        memoryMonitor?.startMonitoring();
    }

    /**
     * 内存信息更新回调（运行在主线程，可直接更新UI）
     */
    override fun onMemoryUpdated(memoryInfo: HeapMemoryMonitor.MemoryInfo) {
        // 更新Java堆内存显示
        val javaHeapText = String.format(
            "Java堆内存：\n已使用: %s / 总可用: %.2f MB",
            memoryInfo.getJavaUsedMB(),
            memoryInfo.javaHeapMax * 1.0 / (1024 * 1024)
        )
        binding?.javaHeap?.setText(javaHeapText)
        Log.d("HeapMemoryMonitor","avaHeapText:"+javaHeapText)

        // 更新Native堆内存显示
        val nativeHeapText = String.format(
            "Native堆内存：\n已使用: %s / 总分配: %.2f MB",
            memoryInfo.getNativeUsedMB(),
            memoryInfo.nativeHeapTotal * 1.0 / (1024 * 1024)
        )
        Log.d("HeapMemoryMonitor","javaHeapText:"+nativeHeapText)
        binding?.nativeHeap?.setText(nativeHeapText)
    }

    override fun onDestroy() {
        super.onDestroy()
        // 停止监控并清理资源，避免内存泄漏
        if (memoryMonitor != null) {
            memoryMonitor!!.stopMonitoring()
            memoryMonitor!!.setMemoryListener(null) // 移除回调
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        MemoryHelper.onSystemLowMemory(level)
    }
}