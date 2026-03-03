cmake_minimum_required(VERSION 3.22.1)
project("fclient")

# === 1. СНАЧАЛА создаём вашу библиотеку ===
add_library(fclient SHARED
    native-lib.cpp)

# === 2. Находим системные библиотеки ===
find_library(log-lib log)

# === 3. Подключаем mbedtls (IMPORTED) ===
add_library(mbedcrypto SHARED IMPORTED)
set_target_properties(mbedcrypto PROPERTIES IMPORTED_LOCATION
    ${CMAKE_CURRENT_SOURCE_DIR}/../nativeLibs/${ANDROID_ABI}/libmbedcrypto.so)

# === 4. ТЕПЕРЬ настраиваем include directories (после add_library!) ===
target_include_directories(fclient PUBLIC
    ${CMAKE_SOURCE_DIR}/../../../../../libs/spdlog/include
    ${CMAKE_SOURCE_DIR}/../../../../../libs/mbedtls/mbedtls/include)

# === 5. И только потом линкуем ===
target_link_libraries(fclient
    mbedcrypto
    ${log-lib})