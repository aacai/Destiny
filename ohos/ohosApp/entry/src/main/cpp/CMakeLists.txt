set(NATIVERENDER_ROOT_PATH ${CMAKE_CURRENT_SOURCE_DIR})

# Kuikly 渲染层（由 @kuikly-open/render 提供）
add_library(kuikly_render ALIAS render::kuikly)

# 业务产物：由 Gradle linkOhosArm64 生成并拷贝到 libs/${OHOS_ARCH}/
add_library(kuikly_shared SHARED IMPORTED)
set_target_properties(kuikly_shared
    PROPERTIES
    IMPORTED_LOCATION ${NATIVERENDER_ROOT_PATH}/../../../libs/${OHOS_ARCH}/libshared.so)

target_link_libraries(entry PUBLIC libace_napi.z.so kuikly_shared kuikly_render)
