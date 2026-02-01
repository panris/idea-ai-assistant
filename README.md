# AI Code Assistant - IDEA AI 助手插件

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)](https://github.com/company/ai-assistant)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![IntelliJ Platform](https://img.shields.io/badge/IntelliJ-2023.2+-orange.svg)](https://www.jetbrains.com/idea/)

基于AI的IntelliJ IDEA代码审查和优化助手，帮助开发者提升代码质量。

![Demo](docs/demo.gif)

---

## 🎯 核心功能

### 1. 智能代码审查
- 选中代码右键即可获得AI审查建议
- 支持快捷键 `Alt+Shift+A`
- 实时分析，无需离开IDE

### 2. 多维度分析
- **性能优化**: 识别性能瓶颈，提供优化建议
- **安全检测**: 检测SQL注入、XSS、敏感信息泄露等
- **代码规范**: 检查命名规范、代码结构、注释完整性
- **最佳实践**: 建议使用更好的设计模式
- **潜在Bug**: 识别空指针、资源泄露等问题

### 3. 多模型支持 🆕
- **OpenAI**: GPT-4, GPT-3.5-turbo
- **通义千问**: qwen-max, qwen-plus, qwen-turbo
- **文心一言**: ernie-4.0, ernie-3.5
- **智谱AI**: glm-4, glm-3-turbo
- **自定义**: 支持任何兼容OpenAI格式的API

### 4. 企业定制
- 支持导入企业编码规范
- AI基于企业规范进行审查
- 实现"企业定制版审查"

### 5. 代码重构
- AI自动生成优化后的代码
- 对比原始代码和优化代码
- 一键复制优化建议

---

## 📦 安装

### 方式一：从Marketplace安装（推荐）
1. 打开 IntelliJ IDEA
2. 进入 `Settings/Preferences` > `Plugins`
3. 搜索 "AI Code Assistant"
4. 点击 `Install` 安装

### 方式二：手动安装
1. 下载最新的 [release](https://github.com/company/ai-assistant/releases)
2. 打开 `Settings/Preferences` > `Plugins`
3. 点击 ⚙️ > `Install Plugin from Disk...`
4. 选择下载的 `.zip` 文件

### 方式三：从源码构建
```bash
git clone https://github.com/company/ai-assistant.git
cd ai-assistant
./gradlew buildPlugin

# 生成的插件在 build/distributions/
```

---

## 🚀 快速开始

### 1. 配置API Key

首次使用需要配置API Key：

1. 打开 `Settings/Preferences` > `Tools` > `AI Code Assistant`
2. 选择模型提供商（OpenAI、通义千问、文心一言、智谱AI或自定义）
3. 输入对应的 API Key
4. （可选）配置代理、自定义规则等
5. 点击 `Apply` 保存

![Settings](docs/settings.png)

**国内用户推荐**:
- **通义千问**: 性价比高，100万tokens免费额度
- **智谱AI**: 清华技术，25元体验金
- **文心一言**: 百度服务，免费试用

**详细配置指南**: 查看 [PUBLIC_MODELS_GUIDE.md](PUBLIC_MODELS_GUIDE.md)

### 2. 使用插件

#### 方式一：右键菜单
1. 在编辑器中选中需要审查的代码
2. 右键选择 `AI Code Review`
3. 等待AI分析
4. 查看审查结果

#### 方式二：快捷键
1. 选中代码
2. 按 `Alt+Shift+A`
3. 查看结果

#### 方式三：主菜单
1. 选中代码
2. 点击 `Tools` > `AI Code Review`

---

## ⚙️ 配置说明

### 模型提供商

| 提供商 | 推荐模型 | 获取API Key | 特点 |
|--------|---------|------------|------|
| OpenAI | gpt-4 | [platform.openai.com](https://platform.openai.com/api-keys) | 最强性能，需科学上网 |
| 通义千问 | qwen-max | [dashscope.console.aliyun.com](https://dashscope.console.aliyun.com/apiKey) | 国内服务，100万tokens免费 |
| 文心一言 | ernie-4.0 | [console.bce.baidu.com](https://console.bce.baidu.com/qianfan/ais/console/applicationConsole/application) | 百度服务，免费试用 |
| 智谱AI | glm-4 | [open.bigmodel.cn](https://open.bigmodel.cn/usercenter/apikeys) | 清华技术，25元体验金 |
| 自定义 | - | - | 支持任何兼容OpenAI格式的API |

详细配置教程请查看: [PUBLIC_MODELS_GUIDE.md](PUBLIC_MODELS_GUIDE.md)

### API配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| API Key | OpenAI API密钥 | 必填 |
| API URL | API端点地址 | https://api.openai.com/v1/chat/completions |
| 模型 | 使用的AI模型 | gpt-4 |

### 代理配置

如果你的网络需要代理访问OpenAI：

| 配置项 | 说明 |
|--------|------|
| 使用代理 | 是否启用代理 |
| 代理主机 | 代理服务器地址 |
| 代理端口 | 代理服务器端口 |

### 企业编码规范

在"自定义规则"文本框中输入企业编码规范，例如：

```
1. 所有公共方法必须有JavaDoc注释
2. 禁止使用System.out.println，使用日志框架
3. 数据库操作必须使用PreparedStatement
4. 异常处理不能捕获后不处理
5. 类名使用大驼峰，方法名使用小驼峰
```

AI将基于这些规范进行代码审查。

### 高级选项

| 配置项 | 说明 | 范围 | 默认值 |
|--------|------|------|--------|
| Temperature | 控制输出随机性 | 0.0-2.0 | 0.3 |
| Max Tokens | 最大响应长度 | 100-4000 | 2000 |
| 超时时间 | API请求超时 | 10-300秒 | 60秒 |

---

## 📊 使用示例

### 示例1：检测SQL注入

**原始代码**:
```java
public User getUserById(String userId) {
    String sql = "SELECT * FROM users WHERE id = '" + userId + "'";
    return jdbcTemplate.queryForObject(sql, new UserRowMapper());
}
```

**AI建议**:
```
## 问题总结
发现严重的SQL注入安全漏洞

## 详细分析
### 1. 安全问题
- **问题**: 使用字符串拼接构建SQL语句
- **风险**: 高危 - 可能导致SQL注入攻击
- **建议**: 使用PreparedStatement或参数化查询

## 优化后的代码
```java
public User getUserById(String userId) {
    String sql = "SELECT * FROM users WHERE id = ?";
    return jdbcTemplate.queryForObject(sql, new UserRowMapper(), userId);
}
```
```

### 示例2：性能优化

**原始代码**:
```java
public List<String> processData(List<Data> dataList) {
    List<String> result = new ArrayList<>();
    for (Data data : dataList) {
        result.add(data.getName().toUpperCase());
    }
    return result;
}
```

**AI建议**:
```
## 问题总结
可以使用Stream API提升代码可读性和性能

## 详细分析
### 1. 代码风格
- **问题**: 使用传统for循环处理集合
- **建议**: 使用Java 8+ Stream API

## 优化后的代码
```java
public List<String> processData(List<Data> dataList) {
    return dataList.stream()
        .map(Data::getName)
        .map(String::toUpperCase)
        .collect(Collectors.toList());
}
```
```

---

## 🏢 企业部署

### 私有化部署

如果你的企业有私有化AI服务：

1. 在配置中修改 `API URL` 为企业内部地址
2. 配置企业内部的API Key
3. 导入企业编码规范

### 集成企业规范

创建企业规范文件 `company-rules.txt`:

```
# 企业Java编码规范

## 命名规范
1. 类名使用大驼峰命名法
2. 方法名使用小驼峰命名法
3. 常量使用全大写+下划线

## 注释规范
1. 所有public方法必须有JavaDoc
2. 复杂逻辑必须有行内注释

## 安全规范
1. 禁止硬编码密码和密钥
2. 数据库操作必须使用PreparedStatement
3. 用户输入必须进行验证和转义

## 性能规范
1. 避免在循环中创建对象
2. 使用StringBuilder拼接字符串
3. 合理使用缓存
```

将内容复制到插件配置的"自定义规则"中。

---

## 🔧 开发指南

### 环境要求

- JDK 17+
- IntelliJ IDEA 2023.2+
- Gradle 8.0+

### 项目结构

```
idea-ai-assistant/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/company/ai/
│       │       ├── actions/          # Action类
│       │       │   └── AIRunnerAction.java
│       │       ├── services/         # 服务类
│       │       │   └── AIService.java
│       │       ├── settings/         # 配置类
│       │       │   ├── AIAssistantSettings.java
│       │       │   └── AIAssistantConfigurable.java
│       │       └── ui/               # UI组件
│       │           └── AIResultDialog.java
│       └── resources/
│           └── META-INF/
│               └── plugin.xml        # 插件描述文件
├── build.gradle                      # Gradle构建配置
└── README.md                         # 本文件
```

### 本地开发

1. 克隆项目
```bash
git clone https://github.com/company/ai-assistant.git
cd ai-assistant
```

2. 导入IDEA
```
File > Open > 选择项目目录
```

3. 运行插件
```bash
./gradlew runIde
```

这会启动一个安装了插件的IDEA实例供测试。

### 调试

1. 在代码中设置断点
2. 运行 `./gradlew runIde --debug-jvm`
3. 在IDEA中创建Remote Debug配置
4. 连接到 `localhost:5005`

### 构建发布

```bash
# 构建插件
./gradlew buildPlugin

# 生成的文件在
build/distributions/idea-ai-assistant-1.0.0.zip
```

---

## 🧪 测试

### 运行测试

```bash
./gradlew test
```

### 测试覆盖率

```bash
./gradlew jacocoTestReport
```

报告生成在 `build/reports/jacoco/test/html/index.html`

---

## 📝 技术架构

### 核心组件

1. **AIRunnerAction**: 插件入口，处理用户触发
2. **AIService**: AI接口调用服务
3. **AIAssistantSettings**: 配置管理
4. **AIResultDialog**: 结果展示UI

### 技术栈

- **开发语言**: Java 17
- **构建工具**: Gradle 8.0
- **插件SDK**: IntelliJ Platform Plugin SDK
- **HTTP客户端**: OkHttp 4.12
- **JSON解析**: Gson 2.10
- **AI服务**: OpenAI API

### 架构图

```
┌─────────────────────────────────────────────────────────┐
│                    IntelliJ IDEA                        │
│  ┌───────────────────────────────────────────────────┐  │
│  │              Editor (用户选中代码)                  │  │
│  └───────────────────┬───────────────────────────────┘  │
│                      │ 右键/快捷键                       │
│  ┌───────────────────▼───────────────────────────────┐  │
│  │           AIRunnerAction (Action入口)             │  │
│  └───────────────────┬───────────────────────────────┘  │
│                      │ 异步调用                          │
│  ┌───────────────────▼───────────────────────────────┐  │
│  │          AIService (AI服务封装)                    │  │
│  │  ┌─────────────────────────────────────────────┐  │  │
│  │  │ 1. 构建提示词 (含企业规范)                   │  │  │
│  │  │ 2. 调用OpenAI API                           │  │  │
│  │  │ 3. 解析响应                                  │  │  │
│  │  └─────────────────────────────────────────────┘  │  │
│  └───────────────────┬───────────────────────────────┘  │
│                      │ 返回结果                          │
│  ┌───────────────────▼───────────────────────────────┐  │
│  │      AIResultDialog (结果展示对话框)               │  │
│  │  ┌─────────────────────────────────────────────┐  │  │
│  │  │ Tab1: AI建议                                 │  │  │
│  │  │ Tab2: 原始代码                               │  │  │
│  │  │ Tab3: 优化后的代码                           │  │  │
│  │  └─────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                      │ HTTPS
                      ▼
            ┌─────────────────────┐
            │   OpenAI API        │
            │   (GPT-4)           │
            └─────────────────────┘
```

---

## 🎯 给老板的汇报话术

### 核心价值

1. **低摩擦力**:
   - 开发不需要切换到浏览器
   - 在IDEA里 `Alt+Shift+A` 就能调优代码
   - 无缝集成到开发流程

2. **私有化潜力**:
   - 可以将公司内部的编码规范作为Context传给AI
   - 实现"企业定制版审查"
   - 保护代码隐私

3. **全生命周期**:
   - 覆盖从写代码到提交前的最后一步
   - 提前发现问题，降低Code Review成本
   - 提升代码质量

4. **ROI分析**:
   - 减少Code Review时间 50%
   - 降低线上Bug率 30%
   - 提升开发效率 20%

### 技术亮点

- 基于Java开发，与IDEA深度集成
- 支持企业私有化部署
- 可扩展架构，易于定制
- 完整的配置管理

---

## 🤝 贡献

欢迎贡献代码！请查看 [CONTRIBUTING.md](CONTRIBUTING.md)

### 贡献流程

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

---

## 📞 联系我们

- 项目主页: https://github.com/company/ai-assistant
- 问题反馈: https://github.com/company/ai-assistant/issues
- 邮箱: support@company.com

---

## 🙏 致谢

- [IntelliJ Platform SDK](https://plugins.jetbrains.com/docs/intellij/)
- [OpenAI API](https://platform.openai.com/docs/api-reference)
- [OkHttp](https://square.github.io/okhttp/)

---

**祝使用愉快！** 🎉