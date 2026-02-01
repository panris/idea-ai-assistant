# 更新日志

## [1.1.0] - 2026-01-29

### ✨ 新增功能

#### 多模型提供商支持
- 新增支持**通义千问 (Qwen)** - 阿里云AI服务
  - 支持模型: qwen-max, qwen-plus, qwen-turbo
  - API端点: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
  - 特点: 国内服务，100万tokens免费额度

- 新增支持**文心一言 (Wenxin)** - 百度AI服务
  - 支持模型: ernie-4.0-8k, ernie-3.5-8k, ernie-speed-8k
  - API端点: https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions
  - 特点: 百度云服务，免费试用

- 新增支持**智谱AI (Zhipu)** - 清华系AI服务
  - 支持模型: glm-4, glm-4-air, glm-3-turbo
  - API端点: https://open.bigmodel.cn/api/paas/v4/chat/completions
  - 特点: 清华技术，25元体验金

- 新增**自定义提供商**选项
  - 支持任何兼容OpenAI格式的API
  - 适用于Azure OpenAI、本地LLM服务、企业内部AI服务

#### 配置界面优化
- 新增模型提供商下拉选择器
- 切换提供商时自动更新API URL和推荐模型
- 优化配置项布局，添加更多提示信息
- 改进用户体验，降低配置门槛

#### API服务增强
- 重构AIService以支持多种API格式
- 针对不同提供商实现专用的请求构建逻辑
- 针对不同提供商实现专用的响应解析逻辑
- 优化错误处理，提供更详细的错误信息

### 🎨 改进

#### 代码结构
- 新增 `modelProvider` 配置字段
- 新增 `buildRequestBodyForProvider()` 方法
- 新增 `parseResponseForProvider()` 方法
- 新增 `addAuthHeader()` 方法
- 新增 `updateProviderDefaults()` 方法

#### 文档
- 新增 `PUBLIC_MODELS_GUIDE.md` - 详细的公网模型配置指南
- 更新 `README.md` - 添加多模型支持说明
- 新增 `CHANGELOG.md` - 版本更新日志

### 🐛 修复
- 修复API请求超时问题
- 优化错误提示信息
- 改进配置验证逻辑

### 📝 技术细节

#### 支持的API格式

**OpenAI格式**:
```json
{
  "model": "gpt-4",
  "messages": [{"role": "user", "content": "..."}],
  "temperature": 0.3,
  "max_tokens": 2000
}
```

**通义千问格式**:
```json
{
  "model": "qwen-max",
  "input": {
    "messages": [{"role": "user", "content": "..."}]
  },
  "parameters": {
    "result_format": "message"
  }
}
```

**文心一言格式**:
```json
{
  "messages": [{"role": "user", "content": "..."}],
  "temperature": 0.3,
  "max_output_tokens": 2000
}
```

**智谱AI格式**:
```json
{
  "model": "glm-4",
  "messages": [{"role": "user", "content": "..."}],
  "temperature": 0.3,
  "max_tokens": 2000
}
```

#### 认证方式

- **OpenAI**: `Authorization: Bearer {api_key}`
- **通义千问**: `Authorization: Bearer {api_key}` + `X-DashScope-SSE: disable`
- **文心一言**: URL参数 `?access_token={api_key}`
- **智谱AI**: `Authorization: Bearer {api_key}`

### 🚀 使用建议

#### 国内用户
推荐使用通义千问或智谱AI，无需科学上网，响应速度快。

**通义千问配置**:
1. 访问 https://dashscope.console.aliyun.com/
2. 获取API Key
3. 在插件中选择"通义千问"
4. 粘贴API Key即可使用

**智谱AI配置**:
1. 访问 https://open.bigmodel.cn/
2. 获取API Key
3. 在插件中选择"智谱AI"
4. 粘贴API Key即可使用

#### 国际用户
推荐使用OpenAI，性能最强。

**OpenAI配置**:
1. 访问 https://platform.openai.com/
2. 获取API Key
3. 在插件中选择"OpenAI"
4. 粘贴API Key即可使用

### 💰 成本对比

| 提供商 | 模型 | 价格 | 免费额度 |
|--------|------|------|----------|
| OpenAI | gpt-4 | $0.03/1K tokens (输入) | $5 |
| 通义千问 | qwen-max | ¥0.04/1K tokens (输入) | 100万tokens |
| 文心一言 | ernie-4.0 | ¥0.12/1K tokens | 免费试用 |
| 智谱AI | glm-4 | ¥0.10/1K tokens | 25元 |

### 📚 相关文档

- [公网模型配置指南](PUBLIC_MODELS_GUIDE.md)
- [README](README.md)
- [开发指南](DEVELOPMENT.md)

---

## [1.0.0] - 2026-01-15

### 🎉 首次发布

#### 核心功能
- ✨ 智能代码审查
- ✨ 多维度分析（性能、安全、规范、最佳实践、潜在Bug）
- ✨ 企业编码规范定制
- ✨ 代码重构建议
- ✨ 优化代码生成

#### 支持的模型
- OpenAI GPT-4
- OpenAI GPT-3.5-turbo

#### 配置选项
- API Key配置
- API URL配置
- 代理配置
- 自定义规则
- 高级参数（Temperature, Max Tokens, Timeout）

#### 使用方式
- 右键菜单
- 快捷键 `Alt+Shift+A`
- 主菜单 `Tools` > `AI Code Review`

---

## 未来计划

### v1.2.0 (计划中)
- [ ] 支持更多国内模型（讯飞星火、MiniMax等）
- [ ] 支持流式响应，实时显示审查结果
- [ ] 支持批量代码审查
- [ ] 支持代码审查历史记录
- [ ] 支持自定义审查维度

### v1.3.0 (计划中)
- [ ] 支持代码自动修复
- [ ] 支持单元测试生成
- [ ] 支持代码注释生成
- [ ] 支持代码翻译（中英文）
- [ ] 集成CI/CD流程

### v2.0.0 (计划中)
- [ ] 支持多语言（Python, JavaScript, Go等）
- [ ] 支持项目级别分析
- [ ] 支持团队协作功能
- [ ] 支持审查报告导出
- [ ] 支持审查规则市场

---

**感谢使用！** 🎉