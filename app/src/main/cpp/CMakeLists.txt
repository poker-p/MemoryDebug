cmake_minimum_required(VERSION 3.18.1)

project("jnimemory")

# 添加库
add_library(
        jnimemory
        SHARED
        native-lib.cpp)

# 查找系统库
find_library(
        log-lib
        log)

# 链接库
target_link_libraries(
        jnimemory
        ${log-lib})
