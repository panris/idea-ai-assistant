package com.company.ai.ui;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.ex.EditorEx;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTabbedPane;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

/**
 * AI审查结果对话框
 */
public class AIResultDialog extends DialogWrapper {

    private final Project project;
    private final String originalCode;
    private final String aiResponse;

    public AIResultDialog(Project project, String originalCode, String aiResponse) {
        super(project);
        this.project = project;
        this.originalCode = originalCode;
        this.aiResponse = aiResponse;

        setTitle("AI Code Review 结果");
        setSize(900, 700);
        init();
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        JBTabbedPane tabbedPane = new JBTabbedPane();

        // Tab 1: AI建议
        JTextArea adviceArea = new JTextArea(aiResponse);
        adviceArea.setEditable(false);
        adviceArea.setLineWrap(true);
        adviceArea.setWrapStyleWord(true);
        adviceArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JBScrollPane adviceScrollPane = new JBScrollPane(adviceArea);
        tabbedPane.addTab("AI 建议", adviceScrollPane);

        // Tab 2: 原始代码
        Editor originalEditor = createCodeEditor(originalCode);
        tabbedPane.addTab("原始代码", originalEditor.getComponent());

        // Tab 3: 优化后的代码（从AI响应中提取）
        String optimizedCode = extractOptimizedCode(aiResponse);
        if (optimizedCode != null && !optimizedCode.isEmpty()) {
            Editor optimizedEditor = createCodeEditor(optimizedCode);
            tabbedPane.addTab("优化后的代码", optimizedEditor.getComponent());
        }

        return tabbedPane;
    }

    /**
     * 创建代码编辑器
     */
    private Editor createCodeEditor(String code) {
        FileType javaFileType = FileTypeManager.getInstance().getFileTypeByExtension("java");
        Editor editor = EditorFactory.getInstance().createEditor(
            EditorFactory.getInstance().createDocument(code),
            project,
            javaFileType,
            true
        );

        return editor;
    }

    /**
     * 从AI响应中提取优化后的代码
     */
    private String extractOptimizedCode(String response) {
        // 查找代码块
        int startIndex = response.indexOf("```java");
        if (startIndex == -1) {
            startIndex = response.indexOf("```");
        }

        if (startIndex != -1) {
            int endIndex = response.indexOf("```", startIndex + 3);
            if (endIndex != -1) {
                String codeBlock = response.substring(startIndex, endIndex);
                // 移除开头的 ```java 或 ```
                codeBlock = codeBlock.replaceFirst("```java\\s*", "");
                codeBlock = codeBlock.replaceFirst("```\\s*", "");
                return codeBlock.trim();
            }
        }

        return null;
    }

    @Override
    protected Action[] createActions() {
        return new Action[]{
            new DialogWrapperAction("复制建议") {
                @Override
                protected void doAction(java.awt.event.ActionEvent e) {
                    java.awt.datatransfer.StringSelection selection =
                        new java.awt.datatransfer.StringSelection(aiResponse);
                    java.awt.Toolkit.getDefaultToolkit()
                        .getSystemClipboard()
                        .setContents(selection, selection);
                }
            },
            getOKAction()
        };
    }
}