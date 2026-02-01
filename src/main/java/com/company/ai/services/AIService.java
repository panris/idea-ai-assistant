package com.company.ai.services;

import com.company.ai.settings.AIAssistantSettings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.intellij.openapi.diagnostic.Logger;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * AI服务类
 * 负责与OpenAI API通信
 */
public class AIService {

    private static final Logger LOG = Logger.getInstance(AIService.class);
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final Gson gson;
    private final Gson prettyGson;

    public AIService() {
        this.gson = new Gson();
        this.prettyGson = new GsonBuilder().setPrettyPrinting().create();
        this.client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    }

    /**
     * 审查代码
     *
     * @param code     要审查的代码
     * @param settings 配置信息
     * @return AI的审查建议
     * @throws IOException 网络异常
     */
    public String reviewCode(String code, AIAssistantSettings settings) throws IOException {
        LOG.info("========== 开始AI代码审查 ==========");
        LOG.info("提供商: " + settings.getModelProvider());
        LOG.info("模型: " + settings.getModel());
        LOG.info("API URL: " + settings.getApiUrl());

        // 构建提示词
        String prompt = buildPrompt(code, settings);
        LOG.info("提示词长度: " + prompt.length() + " 字符");

        // 根据提供商构建不同的请求体
        JsonObject requestBody = buildRequestBodyForProvider(prompt, settings);
        String requestJson = prettyGson.toJson(requestBody);
        LOG.info("请求体:\n" + requestJson);

        // 发送请求
        String apiUrl = settings.getApiUrl() != null && !settings.getApiUrl().isEmpty()
            ? settings.getApiUrl()
            : OPENAI_API_URL;

        Request.Builder requestBuilder = new Request.Builder()
            .url(apiUrl)
            .addHeader("Content-Type", "application/json");

        // 根据提供商添加不同的认证头
        addAuthHeader(requestBuilder, settings);

        // 记录请求头（脱敏API Key）
        String maskedApiKey = maskApiKey(settings.getApiKey());
        LOG.info("API Key (脱敏): " + maskedApiKey);

        requestBuilder.post(RequestBody.create(gson.toJson(requestBody), JSON));
        Request request = requestBuilder.build();

        LOG.info("请求头:");
        request.headers().names().forEach(name -> {
            String value = request.headers().get(name);
            if (name.equalsIgnoreCase("Authorization")) {
                value = "Bearer " + maskApiKey(value.replace("Bearer ", ""));
            }
            LOG.info("  " + name + ": " + value);
        });

        // 执行请求
        LOG.info("发送请求到: " + apiUrl);
        try (Response response = client.newCall(request).execute()) {
            LOG.info("响应状态码: " + response.code());
            LOG.info("响应消息: " + response.message());

            String responseBody = response.body().string();
            LOG.info("响应体:\n" + responseBody);

            if (!response.isSuccessful()) {
                LOG.error("API请求失败: " + response.code() + " - " + response.message());
                LOG.error("响应内容: " + responseBody);
                throw new IOException("API请求失败: " + response.code() + " - " + response.message() + "\n响应: " + responseBody);
            }

            String result = parseResponseForProvider(responseBody, settings);
            LOG.info("解析成功，返回内容长度: " + result.length() + " 字符");
            LOG.info("========== AI代码审查完成 ==========");
            return result;
        } catch (Exception e) {
            LOG.error("请求异常", e);
            throw e;
        }
    }

    /**
     * 脱敏API Key，只显示前后几位
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() < 8) {
            return "***";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String code, AIAssistantSettings settings) {
        StringBuilder prompt = new StringBuilder();

        // 基础提示词
        prompt.append("你是一个资深的Java代码审查专家。请仔细审查以下代码，并提供详细的改进建议。\n\n");

        // 审查维度
        prompt.append("请从以下维度进行审查：\n");
        prompt.append("1. **性能优化**: 识别性能瓶颈，提供优化建议\n");
        prompt.append("2. **安全问题**: 检测SQL注入、XSS、敏感信息泄露等安全漏洞\n");
        prompt.append("3. **代码规范**: 检查命名规范、代码结构、注释完整性\n");
        prompt.append("4. **最佳实践**: 建议使用更好的设计模式或编程范式\n");
        prompt.append("5. **潜在Bug**: 识别可能的空指针、资源泄露等问题\n\n");

        // 企业规范（如果配置了）
        if (settings.getCustomRules() != null && !settings.getCustomRules().isEmpty()) {
            prompt.append("**企业编码规范**:\n");
            prompt.append(settings.getCustomRules()).append("\n\n");
        }

        // 待审查的代码
        prompt.append("**待审查代码**:\n");
        prompt.append("```java\n");
        prompt.append(code);
        prompt.append("\n```\n\n");

        // 输出格式要求
        prompt.append("请按以下格式输出：\n");
        prompt.append("## 问题总结\n");
        prompt.append("[简要说明发现的主要问题]\n\n");
        prompt.append("## 详细分析\n");
        prompt.append("### 1. [问题类型]\n");
        prompt.append("- **问题**: [具体问题描述]\n");
        prompt.append("- **风险**: [风险等级和影响]\n");
        prompt.append("- **建议**: [改进建议]\n\n");
        prompt.append("## 优化后的代码\n");
        prompt.append("```java\n");
        prompt.append("[优化后的完整代码]\n");
        prompt.append("```\n");

        return prompt.toString();
    }

    /**
     * 构建请求体
     */
    private JsonObject buildRequestBody(String prompt, AIAssistantSettings settings) {
        JsonObject requestBody = new JsonObject();

        // 模型
        String model = settings.getModel() != null && !settings.getModel().isEmpty()
            ? settings.getModel()
            : "gpt-4";
        requestBody.addProperty("model", model);

        // 消息
        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);
        messages.add(message);
        requestBody.add("messages", messages);

        // 参数
        requestBody.addProperty("temperature", 0.3); // 降低随机性，提高准确性
        requestBody.addProperty("max_tokens", 2000);

        return requestBody;
    }

    /**
     * 根据提供商构建请求体
     */
    private JsonObject buildRequestBodyForProvider(String prompt, AIAssistantSettings settings) {
        String provider = settings.getModelProvider();
        if (provider == null) {
            provider = "OpenAI";
        }

        JsonObject requestBody = new JsonObject();
        String model = settings.getModel() != null && !settings.getModel().isEmpty()
            ? settings.getModel()
            : "gpt-4";

        if (provider.contains("Qwen")) {
            // 通义千问格式
            requestBody.addProperty("model", model);
            JsonObject input = new JsonObject();
            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            messages.add(message);
            input.add("messages", messages);
            requestBody.add("input", input);

            JsonObject parameters = new JsonObject();
            parameters.addProperty("result_format", "message");
            requestBody.add("parameters", parameters);

        } else if (provider.contains("Wenxin")) {
            // 文心一言格式
            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            messages.add(message);
            requestBody.add("messages", messages);
            requestBody.addProperty("temperature", settings.getTemperature());
            requestBody.addProperty("max_output_tokens", settings.getMaxTokens());

        } else if (provider.contains("Zhipu")) {
            // 智谱AI格式
            requestBody.addProperty("model", model);
            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            messages.add(message);
            requestBody.add("messages", messages);
            requestBody.addProperty("temperature", settings.getTemperature());
            requestBody.addProperty("max_tokens", settings.getMaxTokens());

        } else {
            // OpenAI 和自定义格式（默认）
            requestBody.addProperty("model", model);
            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            messages.add(message);
            requestBody.add("messages", messages);
            requestBody.addProperty("temperature", settings.getTemperature());
            requestBody.addProperty("max_tokens", settings.getMaxTokens());
        }

        return requestBody;
    }

    /**
     * 添加认证头
     */
    private void addAuthHeader(Request.Builder requestBuilder, AIAssistantSettings settings) {
        String provider = settings.getModelProvider();
        if (provider == null) {
            provider = "OpenAI";
        }

        if (provider.contains("Qwen")) {
            // 通义千问使用 X-DashScope-SSE 和 Authorization
            requestBuilder.addHeader("Authorization", "Bearer " + settings.getApiKey());
            requestBuilder.addHeader("X-DashScope-SSE", "disable");
        } else if (provider.contains("Wenxin")) {
            // 文心一言的API Key通常在URL中，或使用access_token
            // 这里假设API Key就是access_token
            String url = settings.getApiUrl();
            if (!url.contains("access_token")) {
                url += (url.contains("?") ? "&" : "?") + "access_token=" + settings.getApiKey();
                requestBuilder.url(url);
            }
        } else if (provider.contains("Zhipu")) {
            // 智谱AI使用 Authorization Bearer
            requestBuilder.addHeader("Authorization", "Bearer " + settings.getApiKey());
        } else {
            // OpenAI 和自定义格式（默认）
            requestBuilder.addHeader("Authorization", "Bearer " + settings.getApiKey());
        }
    }

    /**
     * 解析响应
     */
    private String parseResponse(String responseBody) {
        try {
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            // 检查错误
            if (jsonResponse.has("error")) {
                JsonObject error = jsonResponse.getAsJsonObject("error");
                throw new RuntimeException("API错误: " + error.get("message").getAsString());
            }

            // 提取内容
            JsonArray choices = jsonResponse.getAsJsonArray("choices");
            if (choices != null && choices.size() > 0) {
                JsonObject firstChoice = choices.get(0).getAsJsonObject();
                JsonObject message = firstChoice.getAsJsonObject("message");
                return message.get("content").getAsString();
            }

            throw new RuntimeException("无法解析AI响应");
        } catch (Exception e) {
            throw new RuntimeException("解析响应失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据提供商解析响应
     */
    private String parseResponseForProvider(String responseBody, AIAssistantSettings settings) {
        try {
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            String provider = settings.getModelProvider();
            if (provider == null) {
                provider = "OpenAI";
            }

            // 检查错误
            if (jsonResponse.has("error")) {
                JsonObject error = jsonResponse.getAsJsonObject("error");
                throw new RuntimeException("API错误: " + error.get("message").getAsString());
            }

            if (provider.contains("Qwen")) {
                // 通义千问响应格式
                if (jsonResponse.has("output")) {
                    JsonObject output = jsonResponse.getAsJsonObject("output");
                    if (output.has("choices")) {
                        JsonArray choices = output.getAsJsonArray("choices");
                        if (choices.size() > 0) {
                            JsonObject firstChoice = choices.get(0).getAsJsonObject();
                            JsonObject message = firstChoice.getAsJsonObject("message");
                            return message.get("content").getAsString();
                        }
                    }
                    // 兼容旧格式
                    if (output.has("text")) {
                        return output.get("text").getAsString();
                    }
                }
            } else if (provider.contains("Wenxin")) {
                // 文心一言响应格式
                if (jsonResponse.has("result")) {
                    return jsonResponse.get("result").getAsString();
                }
            } else if (provider.contains("Zhipu")) {
                // 智谱AI响应格式
                if (jsonResponse.has("choices")) {
                    JsonArray choices = jsonResponse.getAsJsonArray("choices");
                    if (choices.size() > 0) {
                        JsonObject firstChoice = choices.get(0).getAsJsonObject();
                        JsonObject message = firstChoice.getAsJsonObject("message");
                        return message.get("content").getAsString();
                    }
                }
            } else {
                // OpenAI 和自定义格式（默认）
                JsonArray choices = jsonResponse.getAsJsonArray("choices");
                if (choices != null && choices.size() > 0) {
                    JsonObject firstChoice = choices.get(0).getAsJsonObject();
                    JsonObject message = firstChoice.getAsJsonObject("message");
                    return message.get("content").getAsString();
                }
            }

            throw new RuntimeException("无法解析AI响应，响应内容: " + responseBody);
        } catch (Exception e) {
            throw new RuntimeException("解析响应失败: " + e.getMessage() + ", 响应: " + responseBody, e);
        }
    }
}