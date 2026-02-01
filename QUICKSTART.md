# AI Code Assistant - 快速开始指南

## 🚀 5分钟快速上手

### 步骤1: 安装插件

#### 方式一：从源码运行（开发者）
```bash
# 克隆项目
git clone https://github.com/company/ai-assistant.git
cd idea-ai-assistant

# 运行插件
./gradlew runIde
```

#### 方式二：安装到现有IDEA
```bash
# 构建插件
./gradlew buildPlugin

# 在IDEA中安装
# Settings > Plugins > ⚙️ > Install Plugin from Disk
# 选择 build/distributions/idea-ai-assistant-1.0.0.zip
```

### 步骤2: 配置API Key

#### 国内用户推荐：通义千问 ⭐

1. 访问 https://dashscope.console.aliyun.com/ 获取API Key
2. 打开 `Settings/Preferences` (Cmd+, / Ctrl+Alt+S)
3. 导航到 `Tools` > `AI Code Assistant`
4. 在"模型提供商"下拉框中选择 **通义千问 (Qwen)**
5. 粘贴你的API Key
6. 点击 `Apply` 保存

**优势**: 100万tokens免费额度，无需科学上网

#### 国际用户：OpenAI

1. 访问 https://platform.openai.com/api-keys 获取API Key
2. 打开 `Settings/Preferences` (Cmd+, / Ctrl+Alt+S)
3. 导航到 `Tools` > `AI Code Assistant`
4. 在"模型提供商"下拉框中选择 **OpenAI**
5. 粘贴你的API Key
6. 点击 `Apply` 保存

**更多配置选项**: 查看 [PUBLIC_MODELS_GUIDE.md](PUBLIC_MODELS_GUIDE.md)

![配置界面](docs/settings-screenshot.png)

### 步骤3: 使用插件

#### 示例：审查一段代码

1. 在编辑器中输入以下代码：

```java
public class UserService {
    public User getUserById(String userId) {
        String sql = "SELECT * FROM users WHERE id = '" + userId + "'";
        return jdbcTemplate.queryForObject(sql, new UserRowMapper());
    }
}
```

2. 选中这段代码
3. 右键选择 `AI Code Review` 或按 `Alt+Shift+A`
4. 等待AI分析（约5-10秒）
5. 查看审查结果

#### 预期结果

AI会指出：
- ❌ **安全问题**: SQL注入漏洞
- ✅ **建议**: 使用PreparedStatement
- 📝 **优化后的代码**:

```java
public class UserService {
    public User getUserById(String userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, new UserRowMapper(), userId);
    }
}
```

---

## 📚 常见使用场景

### 场景1: 性能优化

**原始代码**:
```java
public List<String> getNames(List<User> users) {
    List<String> names = new ArrayList<>();
    for (User user : users) {
        names.add(user.getName());
    }
    return names;
}
```

**AI建议**: 使用Stream API提升性能和可读性

**优化后**:
```java
public List<String> getNames(List<User> users) {
    return users.stream()
        .map(User::getName)
        .collect(Collectors.toList());
}
```

### 场景2: 异常处理

**原始代码**:
```java
public void processFile(String path) {
    try {
        FileInputStream fis = new FileInputStream(path);
        // 处理文件
    } catch (Exception e) {
        e.printStackTrace();
    }
}
```

**AI建议**:
- 使用try-with-resources
- 不要使用printStackTrace
- 添加日志记录

**优化后**:
```java
public void processFile(String path) {
    try (FileInputStream fis = new FileInputStream(path)) {
        // 处理文件
    } catch (IOException e) {
        logger.error("Failed to process file: " + path, e);
        throw new RuntimeException("File processing failed", e);
    }
}
```

### 场景3: 代码规范

**原始代码**:
```java
public class user {
    private String NAME;

    public void setname(String n) {
        this.NAME = n;
    }
}
```

**AI建议**:
- 类名应使用大驼峰
- 常量应全大写
- 方法名应使用小驼峰
- 参数名应有意义

**优化后**:
```java
public class User {
    private String name;

    public void setName(String name) {
        this.name = name;
    }
}
```

---

## ⚙️ 高级配置

### 配置企业编码规范

在 `Settings` > `Tools` > `AI Code Assistant` > `企业编码规范` 中输入：

```
# 我们公司的Java编码规范

## 命名规范
1. 类名使用大驼峰命名法（PascalCase）
2. 方法名和变量名使用小驼峰命名法（camelCase）
3. 常量使用全大写+下划线（UPPER_SNAKE_CASE）
4. 包名全小写

## 注释规范
1. 所有public方法必须有JavaDoc注释
2. 复杂逻辑必须有行内注释
3. 注释要说明"为什么"而不是"是什么"

## 安全规范
1. 禁止硬编码密码、密钥、Token
2. 数据库操作必须使用PreparedStatement
3. 用户输入必须进行验证和转义
4. 敏感信息必须加密存储

## 性能规范
1. 避免在循环中创建对象
2. 使用StringBuilder拼接字符串
3. 合理使用缓存
4. 数据库查询要添加索引

## 异常处理
1. 不要捕获Exception，要捕获具体异常
2. 不要使用printStackTrace，使用日志框架
3. 异常要包含足够的上下文信息
4. 不要吞掉异常
```

配置后，AI会基于这些规范进行代码审查。

### 配置代理

如果你的网络需要代理访问OpenAI：

1. 勾选 `使用代理`
2. 输入代理主机: `proxy.company.com`
3. 输入代理端口: `8080`
4. 点击 `Apply`

### 调整AI参数

- **Temperature** (0-2):
  - 0.0: 最确定的输出
  - 0.3: 推荐值（平衡准确性和创造性）
  - 2.0: 最随机的输出

- **Max Tokens** (100-4000):
  - 控制AI响应的最大长度
  - 推荐值: 2000

- **超时时间** (10-300秒):
  - API请求的超时时间
  - 推荐值: 60秒

---

## 🎯 使用技巧

### 技巧1: 选择合适的代码范围

- ✅ **推荐**: 选择一个完整的方法或类
- ❌ **不推荐**: 选择半个方法或不完整的代码块

### 技巧2: 结合企业规范

- 在配置中添加企业编码规范
- AI会基于规范给出更符合公司要求的建议

### 技巧3: 多次审查

- 对于复杂代码，可以分段审查
- 先审查核心逻辑，再审查边界情况

### 技巧4: 学习AI建议

- 不要盲目接受AI建议
- 理解AI为什么这样建议
- 学习其中的最佳实践

### 技巧5: 快捷键

- `Alt+Shift+A`: 快速触发AI审查
- `Cmd+C` / `Ctrl+C`: 复制AI建议
- `Esc`: 关闭结果对话框

---

## 🔧 故障排查

### 问题1: API调用失败

**症状**: 显示"API请求失败"

**解决方案**:
1. 检查API Key是否正确
2. 检查网络连接
3. 检查是否需要配置代理
4. 查看IDEA日志: `Help` > `Show Log in Finder/Explorer`

### 问题2: 插件不显示

**症状**: 右键菜单中没有"AI Code Review"

**解决方案**:
1. 确认插件已安装: `Settings` > `Plugins`
2. 确认插件已启用
3. 重启IDEA
4. 检查是否选中了代码

### 问题3: 响应太慢

**症状**: AI分析时间超过30秒

**解决方案**:
1. 检查网络速度
2. 减少选中的代码量
3. 调整超时时间配置
4. 考虑使用更快的模型（如gpt-3.5-turbo）

### 问题4: 配置不保存

**症状**: 重启IDEA后配置丢失

**解决方案**:
1. 确认点击了 `Apply` 按钮
2. 检查IDEA配置目录权限
3. 查看是否有错误日志

---

## 📞 获取帮助

### 文档

- [README](README.md) - 项目概述
- [开发指南](DEVELOPMENT.md) - 开发者文档
- [快速开始](QUICKSTART.md) - 本文档

### 支持

- 问题反馈: https://github.com/company/ai-assistant/issues
- 邮箱: support@company.com
- 企业微信群: [扫码加入]

### 常见问题

查看 [FAQ](FAQ.md) 了解更多常见问题和解决方案。

---

## 🎉 开始使用

现在你已经准备好使用AI Code Assistant了！

1. ✅ 安装插件
2. ✅ 配置API Key
3. ✅ 选中代码
4. ✅ 按 `Alt+Shift+A`
5. ✅ 查看AI建议

**祝编码愉快！** 🚀