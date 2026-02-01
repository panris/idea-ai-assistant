# 开发指南

## 📋 目录

- [环境准备](#环境准备)
- [项目结构](#项目结构)
- [核心概念](#核心概念)
- [开发流程](#开发流程)
- [调试技巧](#调试技巧)
- [常见问题](#常见问题)

---

## 环境准备

### 必需软件

1. **JDK 17+**
```bash
# 检查Java版本
java -version

# 应该显示 17 或更高版本
```

2. **IntelliJ IDEA 2023.2+**
   - 下载地址: https://www.jetbrains.com/idea/download/
   - 推荐使用Ultimate版本（Community版本也可以）

3. **Gradle 8.0+**
   - 项目使用Gradle Wrapper，无需单独安装

### 克隆项目

```bash
git clone https://github.com/company/ai-assistant.git
cd idea-ai-assistant
```

### 导入IDEA

1. 打开IntelliJ IDEA
2. `File` > `Open`
3. 选择项目目录
4. 等待Gradle同步完成

---

## 项目结构

```
idea-ai-assistant/
├── src/
│   ├── main/
│   │   ├── java/com/company/ai/
│   │   │   ├── actions/              # Action类（用户交互入口）
│   │   │   │   └── AIRunnerAction.java
│   │   │   ├── services/             # 业务逻辑服务
│   │   │   │   └── AIService.java
│   │   │   ├── settings/             # 配置管理
│   │   │   │   ├── AIAssistantSettings.java
│   │   │   │   └── AIAssistantConfigurable.java
│   │   │   └── ui/                   # UI组件
│   │   │       └── AIResultDialog.java
│   │   └── resources/
│   │       └── META-INF/
│   │           └── plugin.xml        # 插件描述文件
│   └── test/
│       └── java/                     # 测试代码
├── build.gradle                      # Gradle构建配置
├── settings.gradle                   # Gradle设置
├── gradle.properties                 # Gradle属性
└── README.md                         # 项目说明
```

---

## 核心概念

### 1. AnAction

`AnAction` 是IntelliJ Platform中的核心概念，代表一个用户可以触发的动作。

```java
public class AIRunnerAction extends AnAction {
    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        // 当用户触发Action时执行
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        // 更新Action的可见性和可用性
    }
}
```

**关键方法**:
- `actionPerformed()`: 执行动作的逻辑
- `update()`: 更新Action状态（是否可见、是否可用）

### 2. PersistentStateComponent

用于持久化存储配置信息。

```java
@State(
    name = "AIAssistantSettings",
    storages = @Storage("AIAssistantSettings.xml")
)
public class AIAssistantSettings implements PersistentStateComponent<AIAssistantSettings> {
    // 配置字段
    private String apiKey = "";

    @Override
    public AIAssistantSettings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull AIAssistantSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
```

### 3. Configurable

用于创建设置页面。

```java
public class AIAssistantConfigurable implements Configurable {
    @Override
    public JComponent createComponent() {
        // 创建UI组件
    }

    @Override
    public boolean isModified() {
        // 检查是否有修改
    }

    @Override
    public void apply() {
        // 应用修改
    }
}
```

### 4. Task.Backgroundable

用于在后台线程执行耗时操作。

```java
ProgressManager.getInstance().run(new Task.Backgroundable(project, "任务描述", true) {
    @Override
    public void run(@NotNull ProgressIndicator indicator) {
        // 后台执行的逻辑
    }

    @Override
    public void onSuccess() {
        // 成功后的回调（在UI线程）
    }
});
```

---

## 开发流程

### 1. 运行插件

```bash
# 启动一个安装了插件的IDEA实例
./gradlew runIde
```

这会：
1. 编译项目
2. 启动一个新的IDEA实例
3. 自动安装插件
4. 可以在新实例中测试插件功能

### 2. 调试插件

#### 方式一：使用runIde调试

1. 在代码中设置断点
2. 运行 `./gradlew runIde --debug-jvm`
3. 在IDEA中创建Remote Debug配置：
   - `Run` > `Edit Configurations`
   - 点击 `+` > `Remote JVM Debug`
   - Host: `localhost`, Port: `5005`
4. 点击Debug按钮连接

#### 方式二：直接Debug

1. 在Gradle面板找到 `runIde` 任务
2. 右键 > `Debug 'runIde'`

### 3. 构建插件

```bash
# 构建插件ZIP文件
./gradlew buildPlugin

# 生成的文件在
build/distributions/idea-ai-assistant-1.0.0.zip
```

### 4. 测试插件

```bash
# 运行测试
./gradlew test

# 生成测试报告
./gradlew test jacocoTestReport
```

---

## 调试技巧

### 1. 查看日志

插件运行时的日志在：
- macOS: `~/Library/Logs/JetBrains/IdeaIC2023.2/idea.log`
- Windows: `%USERPROFILE%\AppData\Local\JetBrains\IdeaIC2023.2\log\idea.log`
- Linux: `~/.cache/JetBrains/IdeaIC2023.2/log/idea.log`

### 2. 使用Logger

```java
import com.intellij.openapi.diagnostic.Logger;

public class AIRunnerAction extends AnAction {
    private static final Logger LOG = Logger.getInstance(AIRunnerAction.class);

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        LOG.info("Action triggered");
        LOG.warn("Warning message");
        LOG.error("Error message", exception);
    }
}
```

### 3. 查看插件配置

配置文件位置：
- macOS: `~/Library/Application Support/JetBrains/IdeaIC2023.2/options/AIAssistantSettings.xml`
- Windows: `%APPDATA%\JetBrains\IdeaIC2023.2\options\AIAssistantSettings.xml`
- Linux: `~/.config/JetBrains/IdeaIC2023.2/options/AIAssistantSettings.xml`

### 4. 重新加载插件

在测试IDEA实例中：
1. `Help` > `Find Action` (Cmd+Shift+A / Ctrl+Shift+A)
2. 输入 "Registry"
3. 找到 `ide.plugins.snapshot.on.unload.fail` 并启用
4. 修改代码后，`File` > `Invalidate Caches / Restart`

---

## 常见问题

### Q1: Gradle同步失败

**问题**: 无法下载依赖

**解决**:
```bash
# 清理Gradle缓存
./gradlew clean

# 使用国内镜像（在build.gradle中添加）
repositories {
    maven { url 'https://maven.aliyun.com/repository/public/' }
    mavenCentral()
}
```

### Q2: runIde启动失败

**问题**: 启动IDEA实例时报错

**解决**:
1. 检查JDK版本是否为17+
2. 清理build目录: `./gradlew clean`
3. 重新构建: `./gradlew buildPlugin`

### Q3: 插件不显示

**问题**: 在测试IDEA中看不到插件

**解决**:
1. 检查 `plugin.xml` 配置是否正确
2. 查看 `idea.log` 中的错误信息
3. 确认Action的group-id是否正确

### Q4: API调用失败

**问题**: 调用OpenAI API时报错

**解决**:
1. 检查API Key是否正确
2. 检查网络连接
3. 查看是否需要配置代理
4. 检查API URL是否正确

### Q5: 配置不保存

**问题**: 修改配置后重启IDEA配置丢失

**解决**:
1. 检查 `AIAssistantSettings` 是否正确实现 `PersistentStateComponent`
2. 确认 `@State` 注解配置正确
3. 检查配置文件权限

---

## 扩展开发

### 添加新的Action

1. 创建Action类:
```java
public class MyNewAction extends AnAction {
    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        // 实现逻辑
    }
}
```

2. 在 `plugin.xml` 中注册:
```xml
<action id="com.company.ai.MyNewAction"
        class="com.company.ai.actions.MyNewAction"
        text="My New Action"
        description="Description">
    <add-to-group group-id="EditorPopupMenu" anchor="first"/>
</action>
```

### 添加新的配置项

1. 在 `AIAssistantSettings` 中添加字段:
```java
private String newSetting = "";

public String getNewSetting() {
    return newSetting;
}

public void setNewSetting(String newSetting) {
    this.newSetting = newSetting;
}
```

2. 在 `AIAssistantConfigurable` 中添加UI组件:
```java
private JBTextField newSettingField;

@Override
public JComponent createComponent() {
    newSettingField = new JBTextField();
    // 添加到表单
}
```

### 添加新的AI功能

1. 在 `AIService` 中添加方法:
```java
public String newAIFunction(String input, AIAssistantSettings settings) throws IOException {
    String prompt = buildNewPrompt(input);
    // 调用API
    return response;
}
```

2. 在Action中调用:
```java
AIService aiService = new AIService();
String result = aiService.newAIFunction(input, settings);
```

---

## 发布流程

### 1. 更新版本号

在 `build.gradle` 中:
```gradle
version = '1.1.0'
```

在 `plugin.xml` 中更新 `<change-notes>`:
```xml
<change-notes><![CDATA[
<h3>Version 1.1.0</h3>
<ul>
    <li>新增功能X</li>
    <li>修复Bug Y</li>
</ul>
]]></change-notes>
```

### 2. 构建插件

```bash
./gradlew buildPlugin
```

### 3. 测试

```bash
./gradlew test
./gradlew runIde
```

### 4. 发布到Marketplace

1. 登录 https://plugins.jetbrains.com/
2. 上传 `build/distributions/idea-ai-assistant-1.1.0.zip`
3. 填写更新说明
4. 提交审核

---

## 最佳实践

### 1. 代码规范

- 使用Java命名规范
- 添加必要的注释
- 保持方法简短（<50行）
- 使用有意义的变量名

### 2. 错误处理

```java
try {
    // 可能抛出异常的代码
} catch (Exception e) {
    LOG.error("Error message", e);
    Messages.showErrorDialog(project, "用户友好的错误信息", "错误");
}
```

### 3. UI线程安全

```java
// 后台线程
ProgressManager.getInstance().run(new Task.Backgroundable(...) {
    @Override
    public void run(@NotNull ProgressIndicator indicator) {
        // 耗时操作
    }

    @Override
    public void onSuccess() {
        // UI操作必须在这里执行
        ApplicationManager.getApplication().invokeLater(() -> {
            // 更新UI
        });
    }
});
```

### 4. 资源管理

```java
// 使用try-with-resources
try (Response response = client.newCall(request).execute()) {
    // 处理响应
}
```

---

## 参考资料

- [IntelliJ Platform SDK文档](https://plugins.jetbrains.com/docs/intellij/)
- [IntelliJ Platform插件开发指南](https://plugins.jetbrains.com/docs/intellij/welcome.html)
- [Gradle IntelliJ Plugin](https://github.com/JetBrains/gradle-intellij-plugin)
- [OpenAI API文档](https://platform.openai.com/docs/api-reference)

---

**祝开发顺利！** 🚀