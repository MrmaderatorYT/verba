// SPDX-License-Identifier: GPL-3.0-only
//
// The thin layer between com.ccs.verba.words.NativeWordIndex and the C++ engine. No logic here.
#include <jni.h>

#include <string>
#include <string_view>

#include "sorted_lines.h"
#include "word_pattern.h"

namespace {

using verba::SortedLines;
using verba::WordPattern;

const SortedLines& FromHandle(jlong handle) {
    return *reinterpret_cast<const SortedLines*>(handle);
}

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL
Java_com_ccs_verba_words_NativeWordIndex_open(JNIEnv* env, jclass, jobject buffer) {
    const auto* text = static_cast<const char*>(env->GetDirectBufferAddress(buffer));
    const auto length = static_cast<size_t>(env->GetDirectBufferCapacity(buffer));
    // The words are read right from the buffer. Without this reference it would be garbage
    // collected, and its memory unmapped. Indexes live as long as the process, and so does this.
    env->NewGlobalRef(buffer);
    return reinterpret_cast<jlong>(new SortedLines(std::string_view(text, length)));
}

JNIEXPORT jint JNICALL
Java_com_ccs_verba_words_NativeWordIndex_size(JNIEnv*, jclass, jlong handle) {
    return FromHandle(handle).Size();
}

JNIEXPORT jint JNICALL
Java_com_ccs_verba_words_NativeWordIndex_find(JNIEnv* env, jclass, jlong handle, jbyteArray word) {
    std::string key(static_cast<size_t>(env->GetArrayLength(word)), '\0');
    env->GetByteArrayRegion(word, 0, static_cast<jsize>(key.size()),
                            reinterpret_cast<jbyte*>(key.data()));
    return FromHandle(handle).Find(key);
}

JNIEXPORT jbyteArray JNICALL
Java_com_ccs_verba_words_NativeWordIndex_line(JNIEnv* env, jclass, jlong handle, jint index) {
    const std::string_view line = FromHandle(handle).Line(index);
    const auto length = static_cast<jsize>(line.size());
    jbyteArray bytes = env->NewByteArray(length);
    if (bytes != nullptr) {
        env->SetByteArrayRegion(bytes, 0, length, reinterpret_cast<const jbyte*>(line.data()));
    }
    return bytes;
}

JNIEXPORT jint JNICALL
Java_com_ccs_verba_words_NativeWordIndex_count(JNIEnv* env, jclass, jlong handle, jintArray allowed,
                                               jintArray at_least, jintArray at_most) {
    WordPattern pattern;
    pattern.allowed.resize(static_cast<size_t>(env->GetArrayLength(allowed)));
    env->GetIntArrayRegion(allowed, 0, env->GetArrayLength(allowed), pattern.allowed.data());
    env->GetIntArrayRegion(at_least, 0, verba::kAlphabetSize, pattern.at_least.data());
    env->GetIntArrayRegion(at_most, 0, verba::kAlphabetSize, pattern.at_most.data());
    return FromHandle(handle).Count(pattern);
}

}  // extern "C"
