LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_MODULE    := gonuts
LOCAL_SRC_FILES := gonuts_native.cpp
LOCAL_LDLIBS    := -llog -landroid
LOCAL_CPPFLAGS  := -std=c++17 -fvisibility=hidden -fPIC

include $(BUILD_SHARED_LIBRARY)
