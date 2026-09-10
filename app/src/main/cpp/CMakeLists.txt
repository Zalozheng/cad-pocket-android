cmake_minimum_required(VERSION 3.22.1)
project(cadpocket_native C)

set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(LIBREDWG_LIBONLY ON CACHE BOOL "" FORCE)
set(LIBREDWG_DISABLE_JSON ON CACHE BOOL "" FORCE)
set(DISABLE_WERROR ON CACHE BOOL "" FORCE)
set(ENABLE_LTO OFF CACHE BOOL "" FORCE)

set(LIBREDWG_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/libredwg-0.13.4")
add_subdirectory("${LIBREDWG_ROOT}" "${CMAKE_CURRENT_BINARY_DIR}/libredwg" EXCLUDE_FROM_ALL)

add_library(cadpocket_dwg SHARED dwg_jni.c)
target_include_directories(cadpocket_dwg PRIVATE
    "${LIBREDWG_ROOT}/include"
    "${LIBREDWG_ROOT}/src"
    "${CMAKE_CURRENT_BINARY_DIR}/libredwg/src")
target_link_libraries(cadpocket_dwg PRIVATE redwg log)
