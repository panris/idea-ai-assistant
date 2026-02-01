#!/bin/bash

echo "=========================================="
echo "打包 IDEA AI 助手插件"
echo "=========================================="
echo ""

cd /Users/panris/project/idea-ai-assistant

# 检查是否有Gradle
if ! command -v gradle &> /dev/null; then
    echo "错误: 未找到Gradle"
    echo "请先安装Gradle: brew install gradle"
    exit 1
fi

echo "正在构建插件..."
gradle buildPlugin

if [ $? -eq 0 ]; then
    echo ""
    echo "=========================================="
    echo "构建成功！"
    echo "=========================================="
    echo ""

    # 复制到桌面
    if [ -f "build/distributions/idea-ai-assistant-1.0.0.zip" ]; then
        cp build/distributions/idea-ai-assistant-1.0.0.zip ~/Desktop/
        echo "✅ 插件已复制到桌面: ~/Desktop/idea-ai-assistant-1.0.0.zip"
        echo ""
        echo "安装方法:"
        echo "1. 打开 IntelliJ IDEA"
        echo "2. Settings > Plugins > ⚙️ > Install Plugin from Disk"
        echo "3. 选择桌面上的 idea-ai-assistant-1.0.0.zip"
        echo "4. 重启 IDEA"
    else
        echo "❌ 未找到构建的插件文件"
    fi
else
    echo ""
    echo "❌ 构建失败"
fi
