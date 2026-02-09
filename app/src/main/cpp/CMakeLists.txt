# Основной CMakeLists.txt

cmake_minimum_required(VERSION 3.22.1)

project("radio_modem_v01")

# 1. Добавляем исходный код liquid-dsp как под-проект.
#    Все исправления теперь находятся внутри его собственного CMakeLists.txt.
add_subdirectory(third_party/liquid-dsp)

# 2. Создаем основную библиотеку приложения.
add_library(${CMAKE_PROJECT_NAME} SHARED
        native-lib.cpp)

# 3. Линкуем нашу библиотеку с liquid-dsp и стандартными логами Android.
#    Пути к заголовочным файлам подтянутся автоматически.
target_link_libraries(${CMAKE_PROJECT_NAME}
        liquid
        android
        log)
