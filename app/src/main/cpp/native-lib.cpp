#include <jni.h>
#include <android/log.h>

#define TAG "GrowProxyNative"
extern "C" JNIEXPORT void JNICALL
Java_id_growproxy_vpn_NativeBridge_onPacketObserved(
    JNIEnv*, jobject, jint packetBytes) {
    __android_log_print(ANDROID_LOG_DEBUG, TAG,
                        "Diagnostic packet observed: %d bytes", packetBytes);
}
