cmake_minimum_required(VERSION 3.22.1)
project(verba LANGUAGES CXX)

add_library(verba SHARED
        jni_bridge.cpp
        sorted_lines.cpp
        word_pattern.cpp)

target_compile_features(verba PRIVATE cxx_std_17)
target_compile_options(verba PRIVATE
        -Wall -Wextra -Werror
        -fvisibility=hidden -ffunction-sections -fdata-sections
        -fno-exceptions -fno-rtti)
target_link_options(verba PRIVATE -Wl,--gc-sections)
