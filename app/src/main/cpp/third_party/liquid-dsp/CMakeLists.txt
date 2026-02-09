# cmake build file for liquid-dsp
cmake_minimum_required(VERSION 3.10)

# parse version number from include/liquid.h
include(cmake/version.cmake)
get_liquid_version("${CMAKE_CURRENT_SOURCE_DIR}/include/liquid.h" LIQUID_VERSION)

# project definition
project(liquid VERSION ${LIQUID_VERSION} LANGUAGES C CXX)

# ---------------------------------------- options ----------------------------------------

# МОДИФИКАЦИЯ ДЛЯ ANDROID: Отключаем все по умолчанию, так как мы не собираем для хост-машины
option(BUILD_EXAMPLES    "Set to ON to build examples"               OFF)
option(BUILD_AUTOTESTS   "Set to ON to build autotest program"       OFF)
option(BUILD_BENCHMARKS  "Set to ON to build benchmark program"      OFF)
option(BUILD_SHARED_LIBS "Set to ON to build shared object library"  ON)
option(ENABLE_SIMD       "Set to ON to build SIMD extensions"        ON)
option(FIND_SIMD         "Set to ON to find SIMD extensions"         ON)
option(FIND_FFTW         "Set to ON to find FFTW library"            OFF)
option(BUILD_SANDBOX     "Set to ON to build sandbox programs"       OFF)
option(BUILD_DOC         "Set to ON to build documentation"          OFF)
option(COVERAGE          "Set to ON to build with code coverage"     OFF)

if(COVERAGE)
    set(CMAKE_BUILD_TYPE "Debug")
endif(COVERAGE)

# add 'cmake' subdirectory available for custom scripts
list(APPEND CMAKE_MODULE_PATH "${CMAKE_CURRENT_LIST_DIR}/cmake")

# target_sources() command converts relative paths to absolute.
cmake_policy(SET CMP0076 NEW)

# main library name
set(LIBNAME liquid)
set(NAMESPACE liquid)

# require a C99 compiler for all targets
set(CMAKE_C_STANDARD 99)
set(CMAKE_C_STANDARD_REQUIRED ON)

set(CMAKE_CXX_STANDARD 14 CACHE STRING "C++ version selection")
set(CMAKE_CXX_STANDARD_REQUIRED ON)

include (CheckIncludeFile)
include (CheckFunctionExists)
include (CheckLibraryExists)
include (CheckSymbolExists)

# МОДИФИКАЦИЯ ДЛЯ ANDROID: Отключаем проверку SIMD и FFTW при кросс-компиляции
if (NOT ANDROID)
    # check for hardware acceleration
    if (ENABLE_SIMD AND FIND_SIMD)
        find_package(SIMD)
    endif()

    # check external libraries
    if (FIND_FFTW)
        find_package(fftw3f)
    endif()
endif()


# global flags
if (MSVC)
    # warning level 4
    add_compile_options(/W4)
else()
    # additional warnings
    add_compile_options(-Wall -fPIC -O3 -Wno-deprecated -Wno-deprecated-declarations)
endif()

include (CheckTypeSize)
check_type_size(int SIZEOF_INT LANGUAGE C)

configure_file(cmake/config.h.cmake ${CMAKE_CURRENT_BINARY_DIR}/config.h)

# enable testing always
enable_testing()

# ... (содержимое файла без изменений) ...

# ---------------------------------------- main sources ----------------------------------------

add_library(agc OBJECT
    src/agc/src/agc_crcf.c
    src/agc/src/agc_rrrf.c)

add_library(audio OBJECT
    src/audio/src/cvsd.c)

add_library(buffer OBJECT
    src/buffer/src/bufferf.c
    src/buffer/src/buffercf.c)

add_library(channel OBJECT
    src/channel/src/channel_cccf.c)

add_library(dotprod OBJECT)

add_library(equalization OBJECT
    src/equalization/src/equalizer_cccf.c
    src/equalization/src/equalizer_rrrf.c)

add_library(fec OBJECT
    src/fec/src/crc.c
    src/fec/src/fec.c
    src/fec/src/fec_conv.c
    src/fec/src/fec_conv_poly.c
    src/fec/src/fec_conv_pmatrix.c
    src/fec/src/fec_conv_punctured.c
    src/fec/src/fec_golay2412.c
    src/fec/src/fec_hamming74.c
    src/fec/src/fec_hamming84.c
    src/fec/src/fec_hamming128.c
    src/fec/src/fec_hamming1511.c
    src/fec/src/fec_hamming3126.c
    src/fec/src/fec_hamming128_gentab.c
    src/fec/src/fec_pass.c
    src/fec/src/fec_rep3.c
    src/fec/src/fec_rep5.c
    src/fec/src/fec_rs.c
    src/fec/src/fec_secded2216.c
    src/fec/src/fec_secded3932.c
    src/fec/src/fec_secded7264.c
    src/fec/src/interleaver.c
    src/fec/src/packetizer.c
    src/fec/src/sumproduct.c)

add_library(fft OBJECT
    src/fft/src/fftf.c
    src/fft/src/spgramcf.c
    src/fft/src/spgramf.c
    src/fft/src/fft_utilities.c)

add_library(filter OBJECT
    src/filter/src/bessel.c
    src/filter/src/butter.c
    src/filter/src/cheby1.c
    src/filter/src/cheby2.c
    src/filter/src/ellip.c
    src/filter/src/filter_rrrf.c
    src/filter/src/filter_crcf.c
    src/filter/src/filter_cccf.c
    src/filter/src/firdes.c
    src/filter/src/firdespm.c
    src/filter/src/firdespm_halfband.c
    src/filter/src/fnyquist.c
    src/filter/src/gmsk.c
    src/filter/src/group_delay.c
    src/filter/src/hM3.c
    src/filter/src/iirdes.pll.c
    src/filter/src/iirdes.c
    src/filter/src/lpc.c
    src/filter/src/rcos.c
    src/filter/src/rkaiser.c
    src/filter/src/rrcos.c)

add_library(framing OBJECT
    src/framing/src/bpacketgen.c
    src/framing/src/bpacketsync.c
    src/framing/src/detector_cccf.c
    src/framing/src/dsssframe64gen.c
    src/framing/src/dsssframe64sync.c
    src/framing/src/dsssframegen.c
    src/framing/src/dsssframesync.c
    src/framing/src/framedatastats.c
    src/framing/src/framesyncstats.c
    src/framing/src/framegen64.c
    src/framing/src/framesync64.c
    src/framing/src/framingcf.c
    src/framing/src/framing_rrrf.c
    src/framing/src/framing_crcf.c
    src/framing/src/framing_cccf.c
    src/framing/src/flexframegen.c
    src/framing/src/flexframesync.c
    src/framing/src/fskframegen.c
    src/framing/src/fskframesync.c
    src/framing/src/gmskframegen.c
    src/framing/src/gmskframesync.c
    src/framing/src/ofdmflexframegen.c
    src/framing/src/ofdmflexframesync.c
    src/framing/src/qpilotgen.c
    src/framing/src/qpilotsync.c)

add_library(math OBJECT
    src/math/src/poly.c
    src/math/src/polyc.c
    src/math/src/polyf.c
    src/math/src/polycf.c
    src/math/src/math.c
    src/math/src/math.bessel.c
    src/math/src/math.gamma.c
    src/math/src/math.complex.c
    src/math/src/math.trig.c
    src/math/src/modular_arithmetic.c
    src/math/src/poly.findroots.c
    src/math/src/windows.c)

add_library(matrix OBJECT
    src/matrix/src/matrix.c
    src/matrix/src/matrixf.c
    src/matrix/src/matrixc.c
    src/matrix/src/matrixcf.c
    src/matrix/src/smatrix.common.c
    src/matrix/src/smatrixb.c
    src/matrix/src/smatrixf.c
    src/matrix/src/smatrixi.c)

add_library(modem OBJECT
    src/modem/src/ampmodem.c
    src/modem/src/fskdem.c
    src/modem/src/fskmod.c
    src/modem/src/gmskdem.c
    src/modem/src/gmskmod.c
    src/modem/src/modem.shim.c
    src/modem/src/modemcf.c
    src/modem/src/modem_utilities.c
    src/modem/src/modem_apsk_const.c
    src/modem/src/modem_arb_const.c)

add_library(multichannel OBJECT
    src/multichannel/src/firpfbch_crcf.c
    src/multichannel/src/firpfbch_cccf.c
    src/multichannel/src/ofdmframe.common.c
    src/multichannel/src/ofdmframegen.c
    src/multichannel/src/ofdmframesync.c)

add_library(nco OBJECT
    src/nco/src/nco_crcf.c
    src/nco/src/nco.utilities.c)

add_library(optim OBJECT
    src/optim/src/chromosome.c
    src/optim/src/gasearch.c
    src/optim/src/gradsearch.c
    src/optim/src/optim.common.c
    src/optim/src/qnsearch.c
    src/optim/src/qs1dsearch.c
    src/optim/src/utilities.c)

add_library(quantization OBJECT
    src/quantization/src/compand.c
    src/quantization/src/quantizercf.c
    src/quantization/src/quantizerf.c
    src/quantization/src/quantizer.inline.c)

add_library(random OBJECT
    src/random/src/rand.c
    src/random/src/randn.c
    src/random/src/randexp.c
    src/random/src/randweib.c
    src/random/src/randgamma.c
    src/random/src/randnakm.c
    src/random/src/randricek.c
    src/random/src/scramble.c)

add_library(sequence OBJECT
    src/sequence/src/bsequence.c
    src/sequence/src/msequence.c)

add_library(utility OBJECT
    src/utility/src/bshift_array.c
    src/utility/src/byte_utilities.c
    src/utility/src/count_ones.c
    src/utility/src/memory.c
    src/utility/src/msb_index.c
    src/utility/src/pack_bytes.c
    src/utility/src/shift_array.c
    src/utility/src/utility.c)

add_library(vector OBJECT)

foreach(lib
    agc audio buffer channel dotprod equalization fec fft filter framing math
    matrix modem multichannel nco optim quantization random sequence utility
    vector)
    target_include_directories(${lib}
        PUBLIC
            "$<BUILD_INTERFACE:${PROJECT_SOURCE_DIR}/include;${CMAKE_CURRENT_BINARY_DIR}>"
            $<INSTALL_INTERFACE:${CMAKE_INSTALL_INCLUDEDIR}>)
endforeach()

# ---------------------------------------- SIMD extensions ----------------------------------------
# МОДИФИКАЦИЯ ДЛЯ ANDROID: Используем CMAKE_ANDROID_ARCH_ABI для выбора SIMD
if (CMAKE_ANDROID_ARCH_ABI STREQUAL "arm64-v8a" AND ENABLE_SIMD)
    set(C_NEON_FOUND ON)
    message(STATUS "Forcing NEON for arm64-v8a build")
elseif (CMAKE_ANDROID_ARCH_ABI STREQUAL "armeabi-v7a" AND CMAKE_ANDROID_ARM_NEON AND ENABLE_SIMD)
    set(C_NEON_FOUND ON)
    message(STATUS "Forcing NEON for armeabi-v7a build")
endif()

if (C_NEON_FOUND AND ENABLE_SIMD)
    target_sources(dotprod PUBLIC
        src/dotprod/src/dotprod_cccf.neon.c
        src/dotprod/src/dotprod_crcf.neon.c
        src/dotprod/src/dotprod_rrrf.neon.c
        src/dotprod/src/sumsq.c)
    target_sources(vector PUBLIC
        src/vector/src/vectorf.port.c
        src/vector/src/vectorcf.neon.c)
    target_compile_options(dotprod PUBLIC ${C_NEON_FLAGS})
    target_compile_options(vector PUBLIC ${C_NEON_FLAGS})
else()
    # portable C version (для x86 эмуляторов и других архитектур)
    target_sources(dotprod PUBLIC
        src/dotprod/src/dotprod_cccf.c
        src/dotprod/src/dotprod_crcf.c
        src/dotprod/src/dotprod_rrrf.c
        src/dotprod/src/sumsq.c)
    target_sources(vector PUBLIC
        src/vector/src/vectorf.port.c
        src/vector/src/vectorcf.port.c)
endif()

# ---------------------------------------- main library ----------------------------------------

add_library(${LIBNAME} SHARED
    src/libliquid.c
    $<TARGET_OBJECTS:agc>
    $<TARGET_OBJECTS:audio>
    $<TARGET_OBJECTS:buffer>
    $<TARGET_OBJECTS:channel>
    $<TARGET_OBJECTS:dotprod>
    $<TARGET_OBJECTS:equalization>
    $<TARGET_OBJECTS:fec>
    $<TARGET_OBJECTS:fft>
    $<TARGET_OBJECTS:filter>
    $<TARGET_OBJECTS:framing>
    $<TARGET_OBJECTS:math>
    $<TARGET_OBJECTS:matrix>
    $<TARGET_OBJECTS:modem>
    $<TARGET_OBJECTS:multichannel>
    $<TARGET_OBJECTS:nco>
    $<TARGET_OBJECTS:optim>
    $<TARGET_OBJECTS:quantization>
    $<TARGET_OBJECTS:random>
    $<TARGET_OBJECTS:sequence>
    $<TARGET_OBJECTS:utility>
    $<TARGET_OBJECTS:vector>)
add_library(${NAMESPACE}::${LIBNAME} ALIAS ${LIBNAME})

include(GNUInstallDirs)

target_include_directories(${LIBNAME}
    PUBLIC
        "$<BUILD_INTERFACE:${PROJECT_SOURCE_DIR}/include;${CMAKE_CURRENT_BINARY_DIR}>"
        $<INSTALL_INTERFACE:${CMAKE_INSTALL_INCLUDEDIR}>)
configure_file(include/liquid.h ${CMAKE_CURRENT_BINARY_DIR}/liquid/liquid.h COPYONLY)
target_sources(${LIBNAME}
    PUBLIC
        $<BUILD_INTERFACE:${PROJECT_SOURCE_DIR}/include/liquid.h>
        $<INSTALL_INTERFACE:${CMAKE_INSTALL_INCLUDEDIR}/liquid/liquid.h>
    INTERFACE
        $<BUILD_INTERFACE:${CMAKE_CURRENT_BINARY_DIR}/liquid/liquid.h>)

set_target_properties(${LIBNAME}
    PROPERTIES
        PUBLIC_HEADER include/liquid.h)

target_link_libraries(${LIBNAME} c m)

# МОДИФИКАЦИЯ ДЛЯ ANDROID: Отключаем сборку примеров, тестов и всего остального
if(NOT ANDROID)
    if(BUILD_SHARED_LIBS)
      set_target_properties(${LIBNAME} PROPERTIES VERSION ${LIQUID_VERSION} SOVERSION 1)
    endif()

    install(TARGETS ${LIBNAME}
        EXPORT
            ${LIBNAME}Targets
        RUNTIME
            COMPONENT Runtime
            DESTINATION bin
        LIBRARY
            COMPONENT Runtime
            NAMELINK_COMPONENT Development
            DESTINATION lib
        ARCHIVE
            COMPONENT Runtime
            DESTINATION lib
        PUBLIC_HEADER
            COMPONENT Development
            DESTINATION ${CMAKE_INSTALL_INCLUDEDIR}/liquid
    )

    export(EXPORT ${LIBNAME}Targets
        FILE ${CMAKE_CURRENT_BINARY_DIR}/${LIBNAME}Targets.cmake
        NAMESPACE ${NAMESPACE}::
    )

    install(EXPORT ${LIBNAME}Targets
        FILE ${LIBNAME}Targets.cmake
        NAMESPACE ${NAMESPACE}::
        DESTINATION ${CMAKE_INSTALL_LIBDIR}/cmake/${LIBNAME}
    )

    include(CMakePackageConfigHelpers)
    write_basic_package_version_file(
        ${CMAKE_CURRENT_BINARY_DIR}/${LIBNAME}ConfigVersion.cmake
        COMPATIBILITY SameMinorVersion
    )

    set(INCLUDE_INSTALL_DIR ${CMAKE_INSTALL_INCLUDEDIR}/${LIBNAME})
    configure_package_config_file(
        ${CMAKE_CURRENT_SOURCE_DIR}/cmake/Config.cmake.in
        ${CMAKE_CURRENT_BINARY_DIR}/${LIBNAME}Config.cmake
        INSTALL_DESTINATION
            ${CMAKE_INSTALL_LIBDIR}/cmake/${LIBNAME}
        PATH_VARS
            INCLUDE_INSTALL_DIR
    )

    install(FILES
        ${CMAKE_CURRENT_BINARY_DIR}/${LIBNAME}Config.cmake
        ${CMAKE_CURRENT_BINARY_DIR}/${LIBNAME}ConfigVersion.cmake
        DESTINATION ${CMAKE_INSTALL_LIBDIR}/cmake/${LIBNAME}
    )

    if(BUILD_EXAMPLES)
        add_subdirectory(examples)
    endif(BUILD_EXAMPLES)

    if(BUILD_SANDBOX)
        add_subdirectory(sandbox)
    endif(BUILD_SANDBOX)

    add_executable(autoscript scripts/autoscript.c scripts/main.c scripts/autoscript.h)

    if(BUILD_AUTOTESTS)
        add_custom_command( ... )
        add_executable(xautotest ...)
        add_test(NAME autotest COMMAND xautotest)
    endif(BUILD_AUTOTESTS)

    if(BUILD_BENCHMARKS)
        add_custom_command( ... )
        add_executable(benchmark ...)
    endif(BUILD_BENCHMARKS)

    if(BUILD_DOC)
        add_subdirectory(doc)
    endif(BUILD_DOC)

    set(CPACK_PACKAGE_NAME liquid)
    include(CPack)
endif()


# ---------------------------------------- summary ----------------------------------------

include(cmake/summary.cmake)
liquid_print_config_summary()
