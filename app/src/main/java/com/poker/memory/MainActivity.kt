package com.poker.memory

import android.os.Bundle
import android.util.Log
import android.widget.Toast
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
        binding?.jni?.setOnClickListener {
            native()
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
        Log.d("HeapMemoryMonitor", "avaHeapText:" + javaHeapText)

        // 更新Native堆内存显示
        val nativeHeapText = String.format(
            "Native堆内存：\n已使用: %s / 总分配: %.2f MB",
            memoryInfo.getNativeUsedMB(),
            memoryInfo.nativeHeapTotal * 1.0 / (1024 * 1024)
        )
        Log.d("HeapMemoryMonitor", "javaHeapText:" + nativeHeapText)
        binding?.nativeHeap?.setText(nativeHeapText)
    }

    override fun onDestroy() {
        super.onDestroy()
        // 停止监控并清理资源，避免内存泄漏
        if (memoryMonitor != null) {
            memoryMonitor!!.stopMonitoring()
            memoryMonitor!!.setMemoryListener(null) // 移除回调
        }
        // 确保在Activity销毁时释放内存
        memoryHelper.release()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        MemoryHelper.onSystemLowMemory(level)
    }


    fun native() {

//        // 在Activity或其他组件中使用
//        val memoryManager = NativeMemoryManager()
//
//
//// 申请内存
//        val memoryPtr = memoryManager.allocate500MB()
//        if (memoryPtr == 0L) {
//            // 处理内存分配失败
//        }
//
//
//// 写入数据
//        val data = "Hello Native Memory".toByteArray()
//        memoryManager.writeToMemory(memoryPtr, 0, data)
//
//
//// 读取数据
//        val readData = memoryManager.readFromMemory(memoryPtr, 0, data.size)
//
//
//// 使用数据...
//
//// 最后一定要释放内存，避免内存泄漏
//        memoryManager.freeMemory(memoryPtr)


//        var memoryManager = NativeMemoryManager()
//
//        // 分配500MB内存
//        val size = 500L * 1024L * 1024L
//        val success: Boolean = memoryManager.allocateNativeMemory(size)
//
//        if (success) {
//            Log.d("MemoryTest", "Allocated 500MB successfully")
//
//
//            // 测试读写
//            memoryManager.setValue(0, 42)
//            val value: Int = memoryManager.getValue(0)
//            Log.d("MemoryTest", "Value at index 0: " + value)
//        } else {
//            Log.e("MemoryTest", "Failed to allocate memory")
//        }

        memoryHelper = NativeMemoryHelper()

        binding?.allocateBtn?.setOnClickListener({ v -> allocateMemory() })
        binding?.writeBtn?.setOnClickListener({ v -> writeToMemory() })
        binding?.readBtn?.setOnClickListener({ v -> readFromMemory() })
        binding?.freeBtn?.setOnClickListener({ v -> freeMemory() })

        updateStatus("请点击'分配内存'按钮开始")
    }

    lateinit var memoryHelper: NativeMemoryHelper
    private fun allocateMemory() {
        if (memoryHelper.isAllocated()) {
            updateStatus("内存已分配")
            return
        }

        updateStatus("正在分配500MB内存...")

        Thread(Runnable {
            val success: Boolean = memoryHelper.init()
            runOnUiThread(Runnable {
                if (success) {
                    val size: Long = memoryHelper.getSize()
                    updateStatus(
                        String.format(
                            "内存分配成功，大小: %.2f MB",
                            size / (1024.0 * 1024.0)
                        )
                    )
                } else {
                    updateStatus("内存分配失败")
                }
            })
        }).start()
    }

    private fun writeToMemory() {
        if (!memoryHelper.isAllocated()) {
            Toast.makeText(this, "请先分配内存", Toast.LENGTH_SHORT).show()
            return
        }

        Thread(Runnable {
            // 创建测试数据
            val testData = "这是一段测试数据，将被写入到Native内存中"
            val data = testData.toByteArray()


            // 写入到内存偏移量100的位置
            val success: Boolean = memoryHelper.writeData(100, data)
            runOnUiThread(Runnable {
                if (success) {
                    updateStatus("数据写入成功，长度: " + data.size + " 字节")
                } else {
                    updateStatus("数据写入失败")
                }
            })
        }).start()
    }



    private fun readFromMemory() {
        memoryHelper = NativeMemoryHelper()
        if (!memoryHelper.isAllocated()) {
            Toast.makeText(this, "请先分配内存", Toast.LENGTH_SHORT).show()
            return
        }

        Thread(Runnable {
            // 从偏移量100的位置读取数据
            val data: ByteArray? = memoryHelper.readData(100, 30)
            runOnUiThread(Runnable {
                if (data != null) {
                    val content = String(data)
                    updateStatus("数据读取成功: " + content)
                } else {
                    updateStatus("数据读取失败")
                }
            })
        }).start()
    }

    private fun freeMemory() {
        if (!memoryHelper.isAllocated()) {
            Toast.makeText(this, "没有已分配的内存", Toast.LENGTH_SHORT).show()
            return
        }

        memoryHelper.release()
        updateStatus("内存已释放")
    }

    private fun updateStatus(message: String?) {
        binding?.statusText?.setText(message)
    }
}