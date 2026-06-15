# 📱 RootTerminal - Android终端模拟器

类似MT管理器的Android终端APK，支持Root权限执行命令和Shell脚本。

**✅ 图标已替换为你提供的自定义图标**

## 功能特性
- ✅ 终端模拟器界面，支持命令输入输出
- ✅ 支持执行su命令获取Root权限
- ✅ 支持执行带Root权限的sh脚本文件
- ✅ 普通模式/Root模式切换
- ✅ 终端输出实时显示
- ✅ 支持选择并运行外部sh脚本文件

## 项目结构
```
RootTerminal/
├── app/
│   ├── src/main/
│   │   ├── java/com/root/terminal/
│   │   │   ├── MainActivity.kt          # 主界面
│   │   │   └── RootExecutor.kt          # Root执行工具
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml # 界面布局
│   │   │   ├── values/strings.xml       # 字符串资源
│   │   │   ├── values/colors.xml        # 颜色资源
│   │   │   └── values/themes.xml        # 主题配置
│   │   └── AndroidManifest.xml          # 清单文件
│   └── build.gradle                     # 模块构建配置
├── build.gradle                         # 项目构建配置
├── settings.gradle                      # 项目设置
└── gradle.properties                    # Gradle属性
```

## 核心实现
### Root执行 (RootExecutor.kt)
- 使用Runtime.exec("su")获取Root权限
- 通过DataOutputStream向su进程写入命令
- 实时捕获标准输出和错误输出
- 支持执行单个命令或Shell脚本

### 终端界面 (MainActivity.kt)
- ScrollView + TextView实现终端输出显示
- EditText用于命令输入
- ToggleButton切换Root/普通模式
- 支持文件选择器选择sh脚本执行

## 编译方法

### 方法1: 使用Android Studio (推荐)
1. 下载并解压项目源代码
2. 用Android Studio打开项目目录
3. 等待Gradle同步完成
4. 点击 Build -> Build Bundle(s) / APK(s) -> Build APK(s)
5. APK生成位置: `app/build/outputs/apk/debug/app-debug.apk`

### 方法2: 命令行编译
```bash
cd RootTerminal
./gradlew assembleDebug
```

## 使用说明
1. 安装APK到已Root的Android设备
2. 打开应用，自动检测Root权限
3. 点击顶部按钮切换"普通模式/ROOT模式"
4. 在底部输入框输入命令，点击"执行"
5. 点击"运行脚本"可选择外部sh文件执行

## 支持的命令示例
```bash
# 普通命令
ls -la
pwd
whoami

# Root命令 (需要切换到Root模式)
su
cd /data/data
ls -la /system
cat /proc/cpuinfo
```

## 注意事项
- 需要在已Root的Android设备上才能使用Root功能
- 最低支持Android 7.0 (API 24)
- 目标SDK: Android 14 (API 34)
