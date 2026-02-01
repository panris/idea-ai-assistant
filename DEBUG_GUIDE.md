# 调试指南

## 已添加的日志

现在插件会打印详细的调试日志，包括：

### AIRunnerAction 日志
- Action 触发时机
- 选中代码长度
- 配置信息（提供商、URL、模型、API Key 状态）
- 后台任务执行状态
- 错误信息

### AIService 日志
- 请求开始标记
- 提供商和模型信息
- 完整的请求体（JSON 格式化）
- 请求头（API Key 已脱敏）
- 响应状态码和消息
- 完整的响应体
- 解析结果
- 异常堆栈

## 配置信息

### 通义千问配置
```
模型提供商: 通义千问 (Qwen)
API URL: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
模型: qwen-turbo (或 qwen-max)
API Key: sk-b86cbd6a830045309eee8c4dff29738d
```

## 查看日志的方法

### 方法 1: IDEA 控制台（推荐）
1. 在 IDEA 中打开 **Help > Show Log in Finder** (Mac) 或 **Help > Show Log in Explorer** (Windows)
2. 打开 `idea.log` 文件
3. 搜索 `AIRunnerAction` 或 `AIService` 查看日志

### 方法 2: 实时查看日志
在终端中运行：
```bash
tail -f ~/Library/Logs/JetBrains/IntelliJIdea*/idea.log | grep -E "AIRunnerAction|AIService"
```

### 方法 3: 开发模式运行
1. 在 IDEA 中打开插件项目
2. 点击 **Run > Run 'Plugin'** 启动开发实例
3. 在开发实例的控制台中直接查看日志输出

## 测试步骤

1. **配置插件**
   - 打开 Settings > Tools > AI Code Assistant
   - 选择 "通义千问 (Qwen)"
   - 输入 API URL 和 API Key
   - 点击 Apply 保存

2. **测试代码审查**
   - 在编辑器中选中一段代码
   - 右键点击 > AI Code Assistant > Review Code
   - 观察进度提示

3. **查看日志**
   - 打开 idea.log 文件
   - 查找最新的日志条目
   - 检查请求和响应详情

## 日志示例

### 成功的日志
```
INFO - AIRunnerAction - ========== AI代码审查Action触发 ==========
INFO - AIRunnerAction - 选中代码长度: 150 字符
INFO - AIRunnerAction - 配置信息:
INFO - AIRunnerAction -   提供商: 通义千问 (Qwen)
INFO - AIRunnerAction -   API URL: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
INFO - AIRunnerAction -   模型: qwen-turbo
INFO - AIRunnerAction -   API Key已配置: true
INFO - AIService - ========== 开始AI代码审查 ==========
INFO - AIService - 提供商: 通义千问 (Qwen)
INFO - AIService - 请求体:
{
  "model": "qwen-turbo",
  "input": {
    "messages": [...]
  },
  "parameters": {
    "result_format": "message"
  }
}
INFO - AIService - 响应状态码: 200
INFO - AIService - 解析成功，返回内容长度: 500 字符
```

### 失败的日志
```
ERROR - AIService - API请求失败: 401 - Unauthorized
ERROR - AIService - 响应内容: {"error": {"message": "Invalid API key"}}
```

## 常见问题排查

### 401 错误
- 检查 API Key 是否正确
- 确认 API Key 是否有效（未过期）
- 查看日志中的请求头，确认 Authorization 头格式正确

### 400 错误
- 检查请求体格式
- 确认模型名称正确
- 查看响应体中的错误详情

### 超时错误
- 检查网络连接
- 确认 API URL 可访问
- 考虑增加超时时间

## API Key 验证

已验证你的 API Key 可以正常工作：
```bash
curl -X POST 'https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation' \
-H "Authorization: Bearer sk-b86cbd6a830045309eee8c4dff29738d" \
-H "Content-Type: application/json" \
-H "X-DashScope-SSE: disable" \
-d '{
  "model": "qwen-turbo",
  "input": {
    "messages": [{"role": "user", "content": "你好"}]
  },
  "parameters": {
    "result_format": "message"
  }
}'
```

返回成功响应，说明 API Key 有效。

## 下一步

1. 重新编译插件
2. 在 IDEA 中测试
3. 查看日志文件
4. 根据日志内容定位问题