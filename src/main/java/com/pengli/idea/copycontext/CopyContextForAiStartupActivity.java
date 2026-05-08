package com.pengli.idea.copycontext;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import org.jetbrains.annotations.NotNull;

public final class CopyContextForAiStartupActivity implements StartupActivity.DumbAware {
    @Override
    public void runActivity(@NotNull Project project) {
        KeymapShortcutInstaller.ensureShortcutInstalled(CopyContextForAiAction.ACTION_ID);
    }
}
