# S73 on-device Bonsai viability spike — THROWAWAY. Builds a thin JNI wrapper (wend_llama.cpp)
# over mainline llama.cpp (CPU-only, arm64-v8a) so the bench androidApp can run Bonsai-4B-Q1_0.
# NOT the Track-B build ([[feedback-engineering-bar]]): no seam, no niceties, one measurement path.
#
# llama.cpp source is a sibling clone; its path comes from Gradle as -DLLAMA_DIR=... .
cmake_minimum_required(VERSION 3.22.1)
project("wendllama" LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

if(NOT DEFINED LLAMA_DIR)
    message(FATAL_ERROR "LLAMA_DIR not set — pass -DLLAMA_DIR=/path/to/llama.cpp from Gradle")
endif()

# CPU-only, shared libs, runtime CPU-variant selection so the SAME apk runs a fair kernel on
# both the SD8 Gen 3 (i8mm+dotprod) and a mid-range arm64 (baseline) — matches upstream
# llama.android. GGML_CPU_ALL_VARIANTS needs BACKEND_DL + GGML_SYSTEM_ARCH=ARM.
if(ANDROID_ABI STREQUAL "arm64-v8a")
    set(GGML_SYSTEM_ARCH "ARM" CACHE STRING "" FORCE)
endif()
set(BUILD_SHARED_LIBS     ON  CACHE BOOL "" FORCE)
set(GGML_BACKEND_DL       ON  CACHE BOOL "" FORCE)
set(GGML_CPU_ALL_VARIANTS ON  CACHE BOOL "" FORCE)
set(GGML_NATIVE           OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP           OFF CACHE BOOL "" FORCE)  # avoid libomp packaging; ggml pthread pool is fine
set(GGML_CPU_KLEIDIAI     OFF CACHE BOOL "" FORCE)  # optimization lever for later, avoids a FetchContent
set(GGML_LLAMAFILE        OFF CACHE BOOL "" FORCE)
set(GGML_VULKAN           OFF CACHE BOOL "" FORCE)

# S74 — Adreno OpenCL GPU tier. Gated on WEND_OPENCL (passed from Gradle) so the CPU-only build
# still stands if the OpenCL deps aren't present. Needs OpenCL_INCLUDE_DIR + OpenCL_LIBRARY passed
# in (the NDK-cross-compiled ICD loader from ~/StudioProjects/opencl-android). With GGML_BACKEND_DL
# ON, ggml-opencl builds as its own loadable libggml-opencl.so, dlopened at runtime alongside the
# CPU variants; its NEEDED libOpenCL.so resolves to the device's vendor Adreno driver (manifest
# <uses-native-library libOpenCL.so>). Q1_0 runs via the general (un-optimized) MUL_MAT kernel (S72).
option(WEND_OPENCL "Build the Adreno OpenCL backend" OFF)
if(WEND_OPENCL AND ANDROID_ABI STREQUAL "arm64-v8a")
    set(GGML_OPENCL                    ON CACHE BOOL "" FORCE)
    set(GGML_OPENCL_USE_ADRENO_KERNELS ON CACHE BOOL "" FORCE)
    set(GGML_OPENCL_EMBED_KERNELS      ON CACHE BOOL "" FORCE)
else()
    set(GGML_OPENCL           OFF CACHE BOOL "" FORCE)
endif()
set(LLAMA_BUILD_COMMON    ON  CACHE BOOL "" FORCE)  # chat templates + common_sampler
set(LLAMA_BUILD_TESTS     OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES  OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS     OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER    OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP       OFF CACHE BOOL "" FORCE)
set(LLAMA_CURL            OFF CACHE BOOL "" FORCE)

add_subdirectory(${LLAMA_DIR} ${CMAKE_BINARY_DIR}/llama.cpp)

add_library(wendllama SHARED wend_llama.cpp)

target_include_directories(wendllama PRIVATE
    ${LLAMA_DIR}
    ${LLAMA_DIR}/common
    ${LLAMA_DIR}/include
    ${LLAMA_DIR}/ggml/include)

target_link_libraries(wendllama llama llama-common android log)
