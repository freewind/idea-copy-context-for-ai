package com.pengli.idea.copycontext;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

@State(name = "CopyContextForAiSettings", storages = @Storage("copyContextForAi.xml"))
public final class CopyContextSettings implements PersistentStateComponent<CopyContextSettings.State> {
    private State state = new State();

    public static CopyContextSettings getInstance() {
        return ApplicationManager.getApplication().getService(CopyContextSettings.class);
    }

    @Override
    public @NotNull State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }

    public int getBeforeLineCount() {
        return sanitize(state.beforeLineCount);
    }

    public int getAfterLineCount() {
        return sanitize(state.afterLineCount);
    }

    public void setBeforeLineCount(int beforeLineCount) {
        state.beforeLineCount = sanitize(beforeLineCount);
    }

    public void setAfterLineCount(int afterLineCount) {
        state.afterLineCount = sanitize(afterLineCount);
    }

    private static int sanitize(int lineCount) {
        return Math.max(0, lineCount);
    }

    public static final class State {
        public int beforeLineCount = 1;
        public int afterLineCount = 1;
    }
}
