#!/bin/bash
# RootTerminal 一键编译脚本
# 使用方法：在Android Studio中打开项目，或执行此脚本

echo "======================================"
echo "    RootTerminal 一键编译脚本"
echo "======================================"
echo ""

# 检查Java
if ! command -v java &> /dev/null; then
    echo "❌ 请先安装 JDK 17+"
    echo "   下载地址: https://adoptium.net/"
    exit 1
fi

# 检查Android SDK
if [ -z "$ANDROID_HOME" ]; then
    echo "⚠️  未找到 ANDROID_HOME 环境变量"
    echo ""
    echo "👉 推荐使用 Android Studio 编译（最简单）："
    echo "   1. 下载安装 Android Studio: https://developer.android.com/studio"
    echo "   2. 用 Android Studio 打开此项目文件夹"
    echo "   3. 等待 Gradle 同步完成"
    echo "   4. 菜单: Build → Build APK(s)"
    echo "   5. APK输出位置: app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "👉 或手动配置环境后执行："
    echo "   chmod +x gradlew"
    echo "   ./gradlew assembleDebug"
    echo ""
    read -p "按回车退出..."
    exit 0
fi

echo "✅ 环境检查通过"
echo ""
echo "开始编译..."
chmod +x gradlew
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ 编译成功！"
    echo "📦 APK位置: app/build/outputs/apk/debug/app-debug.apk"
else
    echo ""
    echo "❌ 编译失败，请检查错误信息"
fi
echo ""
read -p "按回车退出..."
