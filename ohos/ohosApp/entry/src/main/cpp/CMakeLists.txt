cmake_minimum_required(VERSION 3.10)
project(DestinyOhos LANGUAGES C CXX)

set(NATIVERENDER_ROOT_PATH ${CMAKE_CURRENT_SOURCE_DIR})

find_package(render REQUIRED CONFIG)

# NAPI 桥接：initKuikly() 调起 libshared.so 中的 Kotlin/Native 入口
add_library(entry SHARED napi_init.cpp)
target_include_directories(entry PRIVATE ${NATIVERENDER_ROOT_PATH}/thirdparty/biz_entry)

# 业务产物：Gradle linkDebugSharedOhosArm64 生成并拷贝到 entry/libs/arm64-v8a
add_library(kuikly_shared SHARED IMPORTED)
set_target_properties(kuikly_shared PROPERTIES
    IMPORTED_LOCATION ${NATIVERENDER_ROOT_PATH}/../../../libs/${OHOS_ARCH}/libshared.so)

target_link_libraries(entry PUBLIC libace_napi.z.so kuikly_shared render::kuikly)
