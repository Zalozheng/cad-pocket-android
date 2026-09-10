cmake_minimum_required(VERSION 3.20)
project(dwg_smoke C)

set(LIBREDWG_ROOT "${CMAKE_CURRENT_LIST_DIR}/../../third_party/libredwg-0.13.4")
add_executable(dwg_smoke main.c)
target_include_directories(dwg_smoke PRIVATE
    "${LIBREDWG_ROOT}/include"
    "${LIBREDWG_ROOT}/src"
    "${LIBREDWG_ROOT}/build-win/src")
target_link_libraries(dwg_smoke PRIVATE
    "${LIBREDWG_ROOT}/build-win/Release/libredwg.lib")
