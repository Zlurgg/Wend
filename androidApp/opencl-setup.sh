#!/usr/bin/env bash
# S74 — one-time setup for the Adreno OpenCL (GPU) tier of the Bonsai spike.
#
# Cross-compiles the Khronos OpenCL ICD loader + headers for Android arm64 with the NDK, into a
# sibling `opencl-android/opencl` prefix that androidApp/build.gradle.kts points CMake at. Run this
# ONCE, then build the GPU APK with:  ./gradlew :androidApp:assembleDebug -PwendOpencl
#
# Verified on macOS (the NDK cross-compiles cleanly — no Linux host needed, contrary to llama.cpp's
# OPENCL.md which just documents their test env). Idempotent: re-running skips work already done.
# Throwaway spike infra ([[feedback-engineering-bar]]) — not the Track-B production build.
set -euo pipefail

SDK="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
NDK_VER="28.2.13676358"          # must match androidApp ndkVersion
CMAKE_VER="3.31.6"
NDK="$SDK/ndk/$NDK_VER"
export PATH="$SDK/cmake/$CMAKE_VER/bin:$PATH"

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"   # the Wend repo root
BUILD="$(dirname "$REPO_ROOT")/opencl-android"                 # sibling of the repo
PREFIX="$BUILD/opencl"

[ -d "$NDK" ] || { echo "NDK $NDK_VER not found at $NDK — install via sdkmanager 'ndk;$NDK_VER'"; exit 1; }
command -v cmake >/dev/null || { echo "cmake $CMAKE_VER not found under $SDK/cmake"; exit 1; }

if [ -f "$PREFIX/lib/libOpenCL.so" ]; then
  echo "✅ already set up: $PREFIX/lib/libOpenCL.so"
  exit 0
fi

mkdir -p "$BUILD" && cd "$BUILD"

# --- OpenCL headers (arch-independent; install to prefix) ---
[ -d OpenCL-Headers ] || git clone --depth 1 https://github.com/KhronosGroup/OpenCL-Headers
cd OpenCL-Headers && rm -rf build && mkdir build && cd build
cmake .. -G Ninja \
  -DBUILD_TESTING=OFF -DOPENCL_HEADERS_BUILD_TESTING=OFF -DOPENCL_HEADERS_BUILD_CXX_TESTS=OFF \
  -DCMAKE_INSTALL_PREFIX="$PREFIX"
cmake --build . --target install
cd "$BUILD"

# --- OpenCL ICD loader (cross-compiled for arm64 with the NDK toolchain) ---
[ -d OpenCL-ICD-Loader ] || git clone --depth 1 https://github.com/KhronosGroup/OpenCL-ICD-Loader
cd OpenCL-ICD-Loader && rm -rf build && mkdir build && cd build
cmake .. -G Ninja -DCMAKE_BUILD_TYPE=Release \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DOPENCL_ICD_LOADER_HEADERS_DIR="$PREFIX/include" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-28 -DANDROID_STL=c++_shared \
  -DCMAKE_PREFIX_PATH="$PREFIX" -DCMAKE_INSTALL_PREFIX="$PREFIX"
ninja && cmake --build . --target install

echo
echo "✅ done → $PREFIX/lib/libOpenCL.so"
echo "   now build the GPU APK:  ./gradlew :androidApp:assembleDebug -PwendOpencl"
