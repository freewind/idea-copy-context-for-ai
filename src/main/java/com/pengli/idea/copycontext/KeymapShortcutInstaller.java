package com.pengli.idea.copycontext;

import com.intellij.openapi.actionSystem.KeyboardShortcut;
import com.intellij.openapi.actionSystem.Shortcut;
import com.intellij.openapi.keymap.Keymap;
import com.intellij.openapi.keymap.KeymapManager;
import com.intellij.openapi.util.SystemInfo;
import java.util.Arrays;

final class KeymapShortcutInstaller {
    private static final String CONFLICTING_ACTION_ID = "CopyReference";
    private static final Shortcut MAC_SHORTCUT = KeyboardShortcut.fromString("meta alt shift C");
    private static final Shortcut DEFAULT_SHORTCUT = KeyboardShortcut.fromString("ctrl alt shift C");

    private KeymapShortcutInstaller() {
    }

    static void ensureShortcutInstalled(String actionId) {
        KeymapManager keymapManager = KeymapManager.getInstance();
        if (keymapManager == null) {
            return;
        }

        Keymap activeKeymap = keymapManager.getActiveKeymap();
        if (activeKeymap == null || !activeKeymap.canModify()) {
            return;
        }

        Shortcut shortcut = SystemInfo.isMac ? MAC_SHORTCUT : DEFAULT_SHORTCUT;
        removeShortcutIfPresent(activeKeymap, CONFLICTING_ACTION_ID, shortcut);
        addShortcutIfMissing(activeKeymap, actionId, shortcut);
    }

    private static void removeShortcutIfPresent(Keymap keymap, String actionId, Shortcut shortcut) {
        if (Arrays.asList(keymap.getShortcuts(actionId)).contains(shortcut)) {
            keymap.removeShortcut(actionId, shortcut);
        }
    }

    private static void addShortcutIfMissing(Keymap keymap, String actionId, Shortcut shortcut) {
        if (!Arrays.asList(keymap.getShortcuts(actionId)).contains(shortcut)) {
            keymap.addShortcut(actionId, shortcut);
        }
    }
}
