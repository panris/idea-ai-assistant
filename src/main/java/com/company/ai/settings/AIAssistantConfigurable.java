package com.company.ai.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPasswordField;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

/**
 * AI助手配置界面
 */
public class AIAssistantConfigurable implements Configurable {

    private JBPasswordField apiKeyField;
    private JBTextField apiUrlField;
    private JBTextField modelField;
    private JComboBox<String> modelProviderComboBox;
    private JCheckBox useProxyCheckBox;
    private JBTextField proxyHostField;
    private JSpinner proxyPortSpinner;
    private JTextArea customRulesArea;
    private JSpinner temperatureSpinner;
    private JSpinner maxTokensSpinner;
    private JSpinner timeoutSpinner;

    private JPanel mainPanel;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "AI Code Assistant";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        // API配置
        apiKeyField = new JBPasswordField();
        apiKeyField.setColumns(40);

        // 模型提供商选择
        String[] providers = {"OpenAI", "通义千问 (Qwen)", "文心一言 (Wenxin)", "智谱AI (Zhipu)", "自定义 (Custom)"};
        modelProviderComboBox = new JComboBox<>(providers);

        apiUrlField = new JBTextField();
        apiUrlField.setColumns(40);

        modelField = new JBTextField();
        modelField.setColumns(20);

        // 代理配置
        useProxyCheckBox = new JCheckBox("使用代理");
        proxyHostField = new JBTextField();
        proxyHostField.setColumns(30);
        proxyPortSpinner = new JSpinner(new SpinnerNumberModel(8080, 1, 65535, 1));

        // 自定义规则
        customRulesArea = new JTextArea(10, 40);
        customRulesArea.setLineWrap(true);
        customRulesArea.setWrapStyleWord(true);
        JBScrollPane rulesScrollPane = new JBScrollPane(customRulesArea);

        // 高级选项
        temperatureSpinner = new JSpinner(new SpinnerNumberModel(0.3, 0.0, 2.0, 0.1));
        maxTokensSpinner = new JSpinner(new SpinnerNumberModel(2000, 100, 4000, 100));
        timeoutSpinner = new JSpinner(new SpinnerNumberModel(60, 10, 300, 10));

        // 构建表单
        mainPanel = FormBuilder.createFormBuilder()
            .addComponent(new JBLabel("<html><h2>API配置</h2></html>"))
            .addLabeledComponent("模型提供商:", modelProviderComboBox, 1, false)
            .addComponentToRightColumn(new JBLabel("<html><i>选择AI服务提供商</i></html>"))
            .addLabeledComponent("API Key:", apiKeyField, 1, false)
            .addLabeledComponent("API URL:", apiUrlField, 1, false)
            .addComponentToRightColumn(new JBLabel("<html><i>切换提供商会自动更新URL</i></html>"))
            .addLabeledComponent("模型:", modelField, 1, false)
            .addVerticalGap(10)

            .addComponent(new JBLabel("<html><h2>代理配置</h2></html>"))
            .addComponent(useProxyCheckBox)
            .addLabeledComponent("代理主机:", proxyHostField, 1, false)
            .addLabeledComponent("代理端口:", proxyPortSpinner, 1, false)
            .addVerticalGap(10)

            .addComponent(new JBLabel("<html><h2>企业编码规范</h2></html>"))
            .addLabeledComponent("自定义规则:", rulesScrollPane, 1, false)
            .addComponentToRightColumn(new JBLabel("<html><i>在此输入企业编码规范，AI将基于这些规范进行审查</i></html>"))
            .addVerticalGap(10)

            .addComponent(new JBLabel("<html><h2>高级选项</h2></html>"))
            .addLabeledComponent("Temperature (0-2):", temperatureSpinner, 1, false)
            .addComponentToRightColumn(new JBLabel("<html><i>值越低，输出越确定；值越高，输出越随机</i></html>"))
            .addLabeledComponent("Max Tokens:", maxTokensSpinner, 1, false)
            .addLabeledComponent("超时时间 (秒):", timeoutSpinner, 1, false)

            .addComponentFillVertically(new JPanel(), 0)
            .getPanel();

        // 代理配置联动
        useProxyCheckBox.addActionListener(e -> {
            boolean enabled = useProxyCheckBox.isSelected();
            proxyHostField.setEnabled(enabled);
            proxyPortSpinner.setEnabled(enabled);
        });

        // 模型提供商切换联动
        modelProviderComboBox.addActionListener(e -> {
            String selected = (String) modelProviderComboBox.getSelectedItem();
            updateProviderDefaults(selected);
        });

        return mainPanel;
    }

    /**
     * 根据选择的提供商更新默认配置
     */
    private void updateProviderDefaults(String provider) {
        if (provider == null) return;

        switch (provider) {
            case "OpenAI":
                apiUrlField.setText("https://api.openai.com/v1/chat/completions");
                modelField.setText("gpt-4");
                break;
            case "通义千问 (Qwen)":
                apiUrlField.setText("https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation");
                modelField.setText("qwen-max");
                break;
            case "文心一言 (Wenxin)":
                apiUrlField.setText("https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions");
                modelField.setText("ernie-4.0-8k");
                break;
            case "智谱AI (Zhipu)":
                apiUrlField.setText("https://open.bigmodel.cn/api/paas/v4/chat/completions");
                modelField.setText("glm-4");
                break;
            case "自定义 (Custom)":
                // 保持当前配置不变
                break;
        }
    }

    @Override
    public boolean isModified() {
        AIAssistantSettings settings = AIAssistantSettings.getInstance();

        String selectedProvider = (String) modelProviderComboBox.getSelectedItem();
        String currentProvider = settings.getModelProvider();

        return !apiKeyField.getText().equals(settings.getApiKey())
            || !apiUrlField.getText().equals(settings.getApiUrl())
            || !modelField.getText().equals(settings.getModel())
            || !selectedProvider.equals(currentProvider)
            || useProxyCheckBox.isSelected() != settings.isUseProxy()
            || !proxyHostField.getText().equals(settings.getProxyHost())
            || (Integer) proxyPortSpinner.getValue() != settings.getProxyPort()
            || !customRulesArea.getText().equals(settings.getCustomRules())
            || (Double) temperatureSpinner.getValue() != settings.getTemperature()
            || (Integer) maxTokensSpinner.getValue() != settings.getMaxTokens()
            || (Integer) timeoutSpinner.getValue() != settings.getTimeout();
    }

    @Override
    public void apply() throws ConfigurationException {
        // 验证配置
        if (apiKeyField.getText().trim().isEmpty()) {
            throw new ConfigurationException("API Key不能为空");
        }

        if (apiUrlField.getText().trim().isEmpty()) {
            throw new ConfigurationException("API URL不能为空");
        }

        if (modelField.getText().trim().isEmpty()) {
            throw new ConfigurationException("模型不能为空");
        }

        // 保存配置
        AIAssistantSettings settings = AIAssistantSettings.getInstance();
        settings.setApiKey(apiKeyField.getText());
        settings.setApiUrl(apiUrlField.getText());
        settings.setModel(modelField.getText());
        settings.setModelProvider((String) modelProviderComboBox.getSelectedItem());
        settings.setUseProxy(useProxyCheckBox.isSelected());
        settings.setProxyHost(proxyHostField.getText());
        settings.setProxyPort((Integer) proxyPortSpinner.getValue());
        settings.setCustomRules(customRulesArea.getText());
        settings.setTemperature((Double) temperatureSpinner.getValue());
        settings.setMaxTokens((Integer) maxTokensSpinner.getValue());
        settings.setTimeout((Integer) timeoutSpinner.getValue());

        Messages.showInfoMessage("配置已保存", "成功");
    }

    @Override
    public void reset() {
        AIAssistantSettings settings = AIAssistantSettings.getInstance();

        apiKeyField.setText(settings.getApiKey());
        apiUrlField.setText(settings.getApiUrl());
        modelField.setText(settings.getModel());
        modelProviderComboBox.setSelectedItem(settings.getModelProvider());
        useProxyCheckBox.setSelected(settings.isUseProxy());
        proxyHostField.setText(settings.getProxyHost());
        proxyPortSpinner.setValue(settings.getProxyPort());
        customRulesArea.setText(settings.getCustomRules());
        temperatureSpinner.setValue(settings.getTemperature());
        maxTokensSpinner.setValue(settings.getMaxTokens());
        timeoutSpinner.setValue(settings.getTimeout());

        // 更新代理字段状态
        proxyHostField.setEnabled(settings.isUseProxy());
        proxyPortSpinner.setEnabled(settings.isUseProxy());
    }
}