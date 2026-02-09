#include <jni.h>
#include <string>
#include <vector>
#include <android/log.h>

// Включаем заголовочный файл liquid-dsp
#include <liquid/liquid.h>

#define APPNAME "RadioModem"

// --- Старая функция для проверки ---
extern "C" JNIEXPORT jstring JNICALL
Java_com_example_radio_1modem_1v01_MainActivity_runModemTest(
        JNIEnv* env,
        jobject /* this */) {

    __android_log_print(ANDROID_LOG_VERBOSE, APPNAME, "runModemTest called");
    std::string hello = "Modem test running!";
    return env->NewStringUTF(hello.c_str());
}

// --- Новые JNI-функции для AudioModem ---

const unsigned int BITS_PER_SYMBOL = 4; // M=16 (16-FSK)
const unsigned int SAMPLES_PER_SYMBOL = 16;
const float BANDWIDTH = 0.25f;

// Макрос для преобразования указателя в jlong и обратно
#define GET_NATIVE_HANDLE(handle_type, jni_handle) reinterpret_cast<handle_type>(jni_handle)
#define SET_NATIVE_HANDLE(jni_handle) reinterpret_cast<jlong>(jni_handle)

extern "C" JNIEXPORT jlong JNICALL
Java_com_example_radio_1modem_1v01_AudioModem_nativeInitModulator(JNIEnv *env, jobject thiz) {
    __android_log_print(ANDROID_LOG_INFO, APPNAME, "Initializing FSK Modulator");
    fskmod mod = fskmod_create(BITS_PER_SYMBOL, SAMPLES_PER_SYMBOL, BANDWIDTH);
    return SET_NATIVE_HANDLE(mod);
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_radio_1modem_1v01_AudioModem_nativeDestroyModulator(JNIEnv *env, jobject thiz, jlong handler) {
    if (handler != 0) {
        __android_log_print(ANDROID_LOG_INFO, APPNAME, "Destroying FSK Modulator");
        fskmod_destroy(GET_NATIVE_HANDLE(fskmod, handler));
    }
}


extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_example_radio_1modem_1v01_AudioModem_nativeModulate(JNIEnv *env, jobject thiz, jlong handler, jstring text) {
    fskmod mod = GET_NATIVE_HANDLE(fskmod, handler);
    if (mod == nullptr) {
        return env->NewByteArray(0);
    }

    const char *native_text = env->GetStringUTFChars(text, 0);
    size_t text_len = env->GetStringUTFLength(text);

    std::vector<liquid_float_complex> complex_samples(text_len * SAMPLES_PER_SYMBOL);

    for (size_t i = 0; i < text_len; ++i) {
        fskmod_modulate(mod, (unsigned char)native_text[i], &complex_samples[i * SAMPLES_PER_SYMBOL]);
    }

    env->ReleaseStringUTFChars(text, native_text);

    std::vector<int16_t> pcm_samples(complex_samples.size());
    for(size_t i = 0; i < complex_samples.size(); ++i) {
        // ИСПРАВЛЕНИЕ 1: Используем .real вместо crealf
        pcm_samples[i] = static_cast<int16_t>(complex_samples[i].real * 32767.0f);
    }

    jbyteArray result = env->NewByteArray(pcm_samples.size() * sizeof(int16_t));
    env->SetByteArrayRegion(result, 0, pcm_samples.size() * sizeof(int16_t), reinterpret_cast<const jbyte*>(pcm_samples.data()));

    return result;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_example_radio_1modem_1v01_AudioModem_nativeInitDemodulator(JNIEnv *env, jobject thiz) {
    __android_log_print(ANDROID_LOG_INFO, APPNAME, "Initializing FSK Demodulator");
    fskdem dem = fskdem_create(BITS_PER_SYMBOL, SAMPLES_PER_SYMBOL, BANDWIDTH);
    return SET_NATIVE_HANDLE(dem);
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_radio_1modem_1v01_AudioModem_nativeDestroyDemodulator(JNIEnv *env, jobject thiz, jlong handler) {
    if (handler != 0) {
        __android_log_print(ANDROID_LOG_INFO, APPNAME, "Destroying FSK Demodulator");
        fskdem_destroy(GET_NATIVE_HANDLE(fskdem, handler));
    }
}


extern "C" JNIEXPORT jstring JNICALL
Java_com_example_radio_1modem_1v01_AudioModem_nativeDemodulate(JNIEnv *env, jobject thiz, jlong handler, jbyteArray audio_samples) {
    fskdem dem = GET_NATIVE_HANDLE(fskdem, handler);
    if (dem == nullptr) {
        return env->NewStringUTF("");
    }

    // ИСПРАВЛЕНИЕ 2: Используем GetByteArrayElements и приводим указатель к int16_t*
    jbyte* audio_bytes = env->GetByteArrayElements(audio_samples, NULL);
    jsize num_bytes = env->GetArrayLength(audio_samples);
    jsize num_samples = num_bytes / 2; // 16 bit = 2 bytes
    auto* pcm_samples = reinterpret_cast<int16_t*>(audio_bytes);

    std::vector<liquid_float_complex> complex_samples(num_samples);
    for(jsize i=0; i < num_samples; ++i) {
        // ИСПРАВЛЕНИЕ 3: Создаем complex, а не присваиваем float
        complex_samples[i].real = static_cast<float>(pcm_samples[i]) / 32767.0f;
        complex_samples[i].imag = 0.0f;
    }

    env->ReleaseByteArrayElements(audio_samples, audio_bytes, JNI_ABORT);

    unsigned int symbols_in_chunk = num_samples / SAMPLES_PER_SYMBOL;
    std::string received_text;

    if (symbols_in_chunk > 0) {
        unsigned char received_symbol;
        for (unsigned int i=0; i < symbols_in_chunk; ++i) {
             // ИСПРАВЛЕНИЕ 4: fskdem_demodulate возвращает символ
             received_symbol = fskdem_demodulate(dem, &complex_samples[i*SAMPLES_PER_SYMBOL]);
             received_text += (char)received_symbol;
        }
    }

    return env->NewStringUTF(received_text.c_str());
}
