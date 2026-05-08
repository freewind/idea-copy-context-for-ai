package com.pengli.idea.copycontext;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.SelectionModel;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import java.awt.datatransfer.StringSelection;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public final class CopyContextForAiAction extends DumbAwareAction {
    static final String ACTION_ID = "com.pengli.idea.copycontext.CopyContextForAiAction";
    private static final String NOTIFICATION_GROUP_ID = "Copy Context For AI";

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        VirtualFile virtualFile = event.getData(CommonDataKeys.VIRTUAL_FILE);
        Project project = event.getProject();
        if (editor == null || virtualFile == null) {
            return;
        }

        KeymapShortcutInstaller.ensureShortcutInstalled(ACTION_ID);

        Document document = editor.getDocument();
        if (document.getLineCount() == 0) {
            return;
        }

        ContextSnippetFormatter.Selection selection = resolveSelection(editor, document);
        List<String> allLines = readAllLines(document);
        CopyContextSettings settings = CopyContextSettings.getInstance();
        String snippet = ContextSnippetFormatter.format(
            toDisplayPath(project, virtualFile),
            MarkdownLanguageIdUtil.resolve(virtualFile),
            allLines,
            selection,
            settings.getBeforeLineCount(),
            settings.getAfterLineCount()
        );

        CopyPasteManager.getInstance().setContents(new StringSelection(snippet));
        NotificationGroupManager.getInstance()
            .getNotificationGroup(NOTIFICATION_GROUP_ID)
            .createNotification(
                "Copied AI context with "
                    + settings.getBeforeLineCount()
                    + " line(s) before and "
                    + settings.getAfterLineCount()
                    + " line(s) after.",
                NotificationType.INFORMATION
            )
            .notify(project);
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        boolean enabled = event.getData(CommonDataKeys.EDITOR) != null
            && event.getData(CommonDataKeys.VIRTUAL_FILE) != null;
        event.getPresentation().setEnabledAndVisible(enabled);
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    private static List<String> readAllLines(Document document) {
        int lineCount = document.getLineCount();
        List<String> lines = new ArrayList<>(lineCount);
        CharSequence documentText = document.getImmutableCharSequence();

        for (int lineIndex = 0; lineIndex < lineCount; lineIndex += 1) {
            int startOffset = document.getLineStartOffset(lineIndex);
            int endOffset = document.getLineEndOffset(lineIndex);
            lines.add(documentText.subSequence(startOffset, endOffset).toString());
        }

        return lines;
    }

    private static ContextSnippetFormatter.Selection resolveSelection(Editor editor, Document document) {
        SelectionModel selectionModel = editor.getSelectionModel();
        if (!selectionModel.hasSelection()) {
            int targetLineIndex = editor.getCaretModel().getPrimaryCaret().getLogicalPosition().line;
            return ContextSnippetFormatter.Selection.singleLine(targetLineIndex);
        }

        int selectionStart = selectionModel.getSelectionStart();
        int selectionEnd = selectionModel.getSelectionEnd();
        int lastSelectedOffset = Math.max(selectionStart, selectionEnd - 1);
        int startLineIndex = document.getLineNumber(selectionStart);
        int endLineIndex = document.getLineNumber(lastSelectedOffset);
        int startColumnIndex = selectionStart - document.getLineStartOffset(startLineIndex);
        int endColumnIndex = Math.min(
            selectionEnd - document.getLineStartOffset(endLineIndex),
            document.getLineEndOffset(endLineIndex) - document.getLineStartOffset(endLineIndex)
        );

        return new ContextSnippetFormatter.Selection(
            startLineIndex,
            startColumnIndex,
            endLineIndex,
            endColumnIndex
        );
    }

    private static String toDisplayPath(Project project, VirtualFile virtualFile) {
        if (project != null && project.getBasePath() != null) {
            Path projectPath = Path.of(project.getBasePath()).normalize();
            Path filePath = Path.of(virtualFile.getPath()).normalize();
            if (filePath.startsWith(projectPath)) {
                return projectPath.relativize(filePath).toString().replace('\\', '/');
            }
        }

        return virtualFile.getPath();
    }
}
