cmake_minimum_required(VERSION 3.22.1)

project("meetnote_native")

add_library(
    meetnote_native
    SHARED
    rnnoise/rnnoise_c.c
    whisper_jni.cpp
)

find_library(
    log-lib
    log
)

target_link_libraries(
    meetnote_native
    ${log-lib}
)
