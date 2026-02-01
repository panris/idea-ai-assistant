# 公网模型配置指南

本插件现已支持多个国内外主流AI模型服务商，包括OpenAI、通义千问、文心一言、智谱AI等。

---

## 🌐 支持的模型提供商

### 1. OpenAI

**适用场景**: 国际用户，需要科学上网

**配置步骤**:
1. 在设置中选择 `OpenAI`
2. 获取API Key: https://platform.openai.com/api-keys
3. API URL会自动填充为: `https://api.openai.com/v1/chat/completions`
4. 推荐模型: `gpt-4`, `gpt-4-turbo`, `gpt-3.5-turbo`

**示例配置**:
```
模型提供商: OpenAI
API Key: sk-proj-xxxxxxxxxxxxx
API URL: https://api.openai.com/v1/chat/completions
模型: gpt-4
```

---

### 2. 通义千问 (Qwen)

**适用场景**: 国内用户，阿里云服务

**配置步骤**:
1. 在设置中选择 `通义千问 (Qwen)`
2. 获取API Key: https://dashscope.console.aliyun.com/apiKey
3. API URL会自动填充为: `https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation`
4. 推荐模型: `qwen-max`, `qwen-plus`, `qwen-turbo`

**示例配置**:
```
模型提供商: 通义千问 (Qwen)
API Key: sk-xxxxxxxxxxxxxxxx
API URL: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
模型: qwen-max
```

**注意事项**:
- 通义千问的API Key格式为 `sk-` 开头
- 需要在阿里云控制台开通DashScope服务
- 支持按量付费和资源包两种计费方式

---

### 3. 文心一言 (Wenxin)

**适用场景**: 国内用户，百度云服务

**配置步骤**:
1. 在设置中选择 `文心一言 (Wenxin)`
2. 获取API Key和Secret Key: https://console.bce.baidu.com/qianfan/ais/console/applicationConsole/application
3. 使用API Key和Secret Key获取access_token
4. API URL会自动填充为: `https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions`
5. 推荐模型: `ernie-4.0-8k`, `ernie-3.5-8k`, `ernie-speed-8k`

**示例配置**:
```
模型提供商: 文心一言 (Wenxin)
API Key: [你的access_token]
API URL: https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions
模型: ernie-4.0-8k
```

**获取access_token**:
```bash
curl -X POST \
  'https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id=[API_KEY]&client_secret=[SECRET_KEY]'
```

**注意事项**:
- access_token有效期为30天，需要定期更新
- 不同模型对应不同的API端点，请参考官方文档

---

### 4. 智谱AI (Zhipu)

**适用场景**: 国内用户，清华系AI服务

**配置步骤**:
1. 在设置中选择 `智谱AI (Zhipu)`
2. 获取API Key: https://open.bigmodel.cn/usercenter/apikeys
3. API URL会自动填充为: `https://open.bigmodel.cn/api/paas/v4/chat/completions`
4. 推荐模型: `glm-4`, `glm-4-air`, `glm-3-turbo`

**示例配置**:
```
模型提供商: 智谱AI (Zhipu)
API Key: xxxxxxxxxxxxxxxx.xxxxxxxxxxxxxxxx
API URL: https://open.bigmodel.cn/api/paas/v4/chat/completions
模型: glm-4
```

**注意事项**:
- 智谱AI的API Key格式为两段字符串用点号连接
- 新用户注册可获得免费额度
- 支持多种计费方式

---

### 5. 自定义 (Custom)

**适用场景**: 使用其他兼容OpenAI格式的API服务

**配置步骤**:
1. 在设置中选择 `自定义 (Custom)`
2. 手动输入API Key
3. 手动输入API URL
4. 手动输入模型名称

**示例配置**:
```
模型提供商: 自定义 (Custom)
API Key: [你的API Key]
API URL: [你的API端点]
模型: [模型名称]
```

**适用服务**:
- Azure OpenAI Service
- 本地部署的LLM服务 (如Ollama, LocalAI)
- 其他兼容OpenAI API格式的服务
- 企业内部AI服务

---

## 🔧 高级配置

### 代理设置

如果你的网络环境需要代理访问AI服务:

1. 勾选 `使用代理`
2. 输入代理主机地址 (如: `127.0.0.1`)
3. 输入代理端口 (如: `7890`)

### 参数调优

| 参数 | 说明 | 推荐值 | 范围 |
|------|------|--------|------|
| Temperature | 控制输出随机性，值越低越确定 | 0.3 | 0.0-2.0 |
| Max Tokens | 最大响应长度 | 2000 | 100-4000 |
| 超时时间 | API请求超时时间(秒) | 60 | 10-300 |

---

## 💰 费用对比

| 提供商 | 模型 | 输入价格 | 输出价格 | 免费额度 |
|--------|------|----------|----------|----------|
| OpenAI | gpt-4 | $0.03/1K tokens | $0.06/1K tokens | $5 (新用户) |
| 通义千问 | qwen-max | ¥0.04/1K tokens | ¥0.12/1K tokens | 100万tokens |
| 文心一言 | ernie-4.0 | ¥0.12/1K tokens | ¥0.12/1K tokens | 免费试用 |
| 智谱AI | glm-4 | ¥0.10/1K tokens | ¥0.10/1K tokens | 25元体验金 |

*价格仅供参考，请以官方最新价格为准*

---

## 🚀 快速开始

### 国内用户推荐配置

**方案一: 通义千问 (性价比高)**
```
1. 访问 https://dashscope.console.aliyun.com/
2. 注册并获取API Key
3. 在插件中选择"通义千问"
4. 粘贴API Key
5. 选择模型 qwen-max
```

**方案二: 智谱AI (清华技术)**
```
1. 访问 https://open.bigmodel.cn/
2. 注册并获取API Key
3. 在插件中选择"智谱AI"
4. 粘贴API Key
5. 选择模型 glm-4
```

### 国际用户推荐配置

**OpenAI (最强性能)**
```
1. 访问 https://platform.openai.com/
2. 注册并获取API Key
3. 在插件中选择"OpenAI"
4. 粘贴API Key
5. 选择模型 gpt-4
```

---

## ❓ 常见问题

### Q1: 如何选择合适的模型?

**A**:
- **追求最佳效果**: OpenAI gpt-4 或 通义千问 qwen-max
- **平衡性能和成本**: 通义千问 qwen-plus 或 智谱AI glm-4
- **快速响应**: 通义千问 qwen-turbo 或 文心一言 ernie-speed

### Q2: API请求失败怎么办?

**A**: 检查以下几点:
1. API Key是否正确
2. API URL是否正确
3. 网络连接是否正常
4. 是否需要配置代理
5. 账户余额是否充足

### Q3: 如何获取更多免费额度?

**A**:
- **通义千问**: 新用户注册即送100万tokens
- **智谱AI**: 新用户注册送25元体验金
- **文心一言**: 提供免费试用额度
- **OpenAI**: 新用户送$5额度

### Q4: 支持本地部署的模型吗?

**A**: 支持！选择"自定义"提供商，然后配置本地服务的API地址，如:
- Ollama: `http://localhost:11434/v1/chat/completions`
- LocalAI: `http://localhost:8080/v1/chat/completions`

### Q5: 不同提供商的响应质量有差异吗?

**A**:
- **代码审查**: OpenAI gpt-4 > 通义千问 qwen-max > 智谱AI glm-4
- **中文理解**: 通义千问 qwen-max ≈ 文心一言 ernie-4.0 > OpenAI gpt-4
- **响应速度**: 通义千问 qwen-turbo > 智谱AI glm-4-air > OpenAI gpt-3.5-turbo

---

## 📞 技术支持

如果遇到配置问题，请:
1. 查看插件日志: `Help` > `Show Log in Finder/Explorer`
2. 提交Issue: https://github.com/company/ai-assistant/issues
3. 联系邮箱: support@company.com

---

## 🔄 更新日志

### v1.1.0 (2026-01-29)
- ✨ 新增支持通义千问 (Qwen)
- ✨ 新增支持文心一言 (Wenxin)
- ✨ 新增支持智谱AI (Zhipu)
- ✨ 新增自定义提供商选项
- 🎨 优化配置界面，添加提供商选择器
- 🐛 修复API请求超时问题

### v1.0.0 (2026-01-15)
- 🎉 首次发布
- ✨ 支持OpenAI API
- ✨ 代码审查功能
- ✨ 企业规范定制

---

**祝使用愉快！** 🎉
