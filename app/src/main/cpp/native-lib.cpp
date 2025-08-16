#include <jni.h>
#include <string>
#include <cstdlib>
#include <cstring>
#include <android/log.h>

#define LOG_TAG "NativeMemory"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// 500MB = 500 * 1024 * 1024 字节
#define MEMORY_SIZE 524288000LL

extern "C" JNIEXPORT jlong JNICALL
Java_com_example_jnimemorydemo_NativeMemoryHelper_allocateMemory(JNIEnv *env, jobject thiz) {
    // 分配内存 - 使用malloc绕过JVM内存限制
    void* memory = malloc(MEMORY_SIZE);
    if (memory == nullptr) {
        LOGE("无法分配500MB内存， malloc失败");
        return 0;
    }

    // 初始化内存为0
    memset(memory, 0, MEMORY_SIZE);
    LOGI("成功分配500MB内存，地址: %p", memory);

    // 返回内存地址作为long值
    return (jlong)(uintptr_t)memory;
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_jnimemorydemo_NativeMemoryHelper_freeMemory(JNIEnv *env, jobject thiz, jlong ptr) {
    if (ptr == 0) {
        LOGE("尝试释放空指针");
        return;
    }

    void* memory = (void*)(uintptr_t)ptr;
    free(memory);
    LOGI("已释放内存，地址: %p", memory);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_jnimemorydemo_NativeMemoryHelper_writeMemory(
        JNIEnv *env, jobject thiz,
        jlong ptr, jint offset, jbyteArray data) {

    if (ptr == 0) {
        LOGE("内存指针为空");
        return JNI_FALSE;
    }

    if (data == nullptr) {
        LOGE("写入的数据为空");
        return JNI_FALSE;
    }

    void* memory = (void*)(uintptr_t)ptr;
    jsize dataLength = env->GetArrayLength(data);

    // 检查边界，防止内存溢出
    if (offset < 0 || offset + dataLength > MEMORY_SIZE) {
        LOGE("写入操作越界，偏移量: %d, 长度: %d, 内存大小: %lld",
             offset, dataLength, MEMORY_SIZE);
        return JNI_FALSE;
    }

    // 获取数据并写入内存
    jbyte* dataPtr = env->GetByteArrayElements(data, nullptr);
    memcpy((char*)memory + offset, dataPtr, dataLength);
    env->ReleaseByteArrayElements(data, dataPtr, 0);

    LOGI("已写入 %d 字节到内存，偏移量: %d", dataLength, offset);
    return JNI_TRUE;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_example_jnimemorydemo_NativeMemoryHelper_readMemory(
        JNIEnv *env, jobject thiz,
        jlong ptr, jint offset, jint length) {

    if (ptr == 0) {
        LOGE("内存指针为空");
        return nullptr;
    }

    if (length <= 0) {
        LOGE("无效的读取长度: %d", length);
        return nullptr;
    }

    void* memory = (void*)(uintptr_t)ptr;

    // 检查边界
    if (offset < 0 || offset + length > MEMORY_SIZE) {
        LOGE("读取操作越界，偏移量: %d, 长度: %d, 内存大小: %lld",
             offset, length, MEMORY_SIZE);
        return nullptr;
    }

    // 从内存读取数据
    jbyteArray result = env->NewByteArray(length);
    jbyte* resultPtr = env->GetByteArrayElements(result, nullptr);
    memcpy(resultPtr, (char*)memory + offset, length);
    env->ReleaseByteArrayElements(result, resultPtr, 0);

    LOGI("已从内存读取 %d 字节，偏移量: %d", length, offset);
    return result;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_example_jnimemorydemo_NativeMemoryHelper_getMemorySize(
        JNIEnv *env, jobject thiz, jlong ptr) {
    // 返回内存大小
    return MEMORY_SIZE;
}
#include <jni.h>
#include <string>
#include <cstdlib>
#include <cstring>
#include <android/log.h>

#define LOG_TAG "NativeMemory"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// 500MB = 500 * 1024 * 1024 字节
#define MEMORY_SIZE 524288000LL

