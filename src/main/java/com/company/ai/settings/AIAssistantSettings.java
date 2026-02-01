package com.company.ai.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * AI助手配置
 * 持久化存储用户配置
 */
@State(
    name = "AIAssistantSettings",
    storages = @Storage("AIAssistantSettings.xml")
)
public class AIAssistantSettings implements PersistentStateComponent<AIAssistantSettings> {

    // API配置
    private String apiKey = "";
    private String apiUrl = "https://api.openai.com/v1/chat/completions";
    private String model = "gpt-4";
    private String modelProvider = "OpenAI"; // 模型提供商：OpenAI, Qwen, Wenxin, Zhipu, Custom

    // 代理配置
    private boolean useProxy = false;
    private String proxyHost = "";
    private int proxyPort = 8080;

    // 自定义规则
    private String customRules = "";

    // 高级选项
    private double temperature = 0.3;
    private int maxTokens = 2000;
    private int timeout = 60;

    public static AIAssistantSettings getInstance() {
        return ApplicationManager.getApplication().getService(AIAssistantSettings.class);
    }

    @Nullable
    @Override
    public AIAssistantSettings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull AIAssistantSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    // Getters and Setters

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public boolean isUseProxy() {
        return useProxy;
    }

    public void setUseProxy(boolean useProxy) {
        this.useProxy = useProxy;
    }

    public String getProxyHost() {
        return proxyHost;
    }

    public void setProxyHost(String proxyHost) {
        this.proxyHost = proxyHost;
    }

    public int getProxyPort() {
        return proxyPort;
    }

    public void setProxyPort(int proxyPort) {
        this.proxyPort = proxyPort;
    }

    public String getCustomRules() {
        return customRules;
    }

    public void setCustomRules(String customRules) {
        this.customRules = customRules;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public String getModelProvider() {
        return modelProvider;
    }

    public void setModelProvider(String modelProvider) {
        this.modelProvider = modelProvider;
    }
}