package com.company.ai.actions;

import com.company.ai.services.AIService;
import com.company.ai.settings.AIAssistantSettings;
import com.company.ai.ui.AIResultDialog;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

/**
 * AI代码审查Action
 * 当用户在编辑器中选中代码并右键点击时触发
 */
public class AIRunnerAction extends AnAction {

    private static final Logger LOG = Logger.getInstance(AIRunnerAction.class);

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        LOG.info("========== AI代码审查Action触发 ==========");

        // 1. 获取当前编辑器和项目
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        Project project = e.getProject();

        if (editor == null || project == null) {
            LOG.warn("编辑器或项目为空");
            return;
        }

        // 2. 获取选中的代码
        String selectedCode = editor.getSelectionModel().getSelectedText();
        LOG.info("选中代码长度: " + (selectedCode != null ? selectedCode.length() : 0) + " 字符");

        if (selectedCode == null || selectedCode.trim().isEmpty()) {
            LOG.warn("未选中代码");
            Messages.showInfoMessage(
                project,
                "请先选中需要审查的代码！",
                "AI Code Assistant"
            );
            return;
        }

        // 3. 检查API配置
        AIAssistantSettings settings = AIAssistantSettings.getInstance();
        LOG.info("配置信息:");
        LOG.info("  提供商: " + settings.getModelProvider());
        LOG.info("  API URL: " + settings.getApiUrl());
        LOG.info("  模型: " + settings.getModel());
        LOG.info("  API Key已配置: " + (settings.getApiKey() != null && !settings.getApiKey().trim().isEmpty()));

        if (settings.getApiKey() == null || settings.getApiKey().trim().isEmpty()) {
            LOG.error("API Key未配置");
            Messages.showWarningDialog(
                project,
                "请先在 Settings > Tools > AI Code Assistant 中配置 API Key",
                "配置缺失"
            );
            return;
        }

        // 4. 异步调用AI接口（避免阻塞UI线程）
        LOG.info("启动后台任务进行AI分析");
        ProgressManager.getInstance().run(new Task.Backgroundable(project, "AI正在分析代码...", true) {
            private String aiResponse;
            private Exception error;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                try {
                    LOG.info("后台任务开始执行");
                    indicator.setIndeterminate(true);
                    indicator.setText("正在连接AI服务...");

                    // 调用AI服务
                    AIService aiService = new AIService();
                    aiResponse = aiService.reviewCode(selectedCode, settings);

                    indicator.setText("分析完成");
                    LOG.info("AI分析成功完成");
                } catch (Exception ex) {
                    LOG.error("AI分析失败", ex);
                    error = ex;
                }
            }

            @Override
            public void onSuccess() {
                if (error != null) {
                    LOG.error("显示错误对话框: " + error.getMessage());
                    Messages.showErrorDialog(
                        project,
                        "AI分析失败: " + error.getMessage(),
                        "错误"
                    );
                    return;
                }

                LOG.info("显示结果对话框");
                // 显示结果对话框
                AIResultDialog dialog = new AIResultDialog(project, selectedCode, aiResponse);
                dialog.show();
            }

            @Override
            public void onCancel() {
                LOG.info("用户取消了AI分析");
                Messages.showInfoMessage(project, "已取消AI分析", "提示");
            }
        });
    }


}