package com.pengli.idea.copycontext;

import java.util.ArrayList;
import java.util.List;

final class ContextSnippetFormatter {
    static final String VOLATILITY_NOTICE =
        "May change";

    private ContextSnippetFormatter() {
    }

    static String format(
        String displayPath,
        String languageId,
        List<String> allLines,
        int targetLineIndex,
        int beforeLineCount,
        int afterLineCount
    ) {
        return format(
            displayPath,
            languageId,
            allLines,
            Selection.singleLine(targetLineIndex),
            beforeLineCount,
            afterLineCount
        );
    }

    static String format(
        String displayPath,
        String languageId,
        List<String> allLines,
        Selection selection,
        int beforeLineCount,
        int afterLineCount
    ) {
        if (allLines.isEmpty()) {
            throw new IllegalArgumentException("allLines must not be empty");
        }
        if (selection.startLineIndex() < 0 || selection.endLineIndex() >= allLines.size()) {
            throw new IllegalArgumentException("selection is out of range");
        }
        if (selection.endLineIndex() < selection.startLineIndex()
            || selection.startLineIndex() == selection.endLineIndex()
            && selection.endColumnIndex() < selection.startColumnIndex()
        ) {
            throw new IllegalArgumentException("selection end must not be before selection start");
        }
        if (beforeLineCount < 0 || afterLineCount < 0) {
            throw new IllegalArgumentException("context line count must not be negative");
        }

        int contextStart = Math.max(0, selection.startLineIndex() - beforeLineCount);
        int contextEnd = Math.min(allLines.size() - 1, selection.endLineIndex() + afterLineCount);
        int lineNumberWidth = Integer.toString(contextEnd + 1).length();
        List<String> snippetLines = new ArrayList<>();

        for (int lineIndex = contextStart; lineIndex <= contextEnd; lineIndex += 1) {
            String marker = selection.includesLine(lineIndex) ? ">" : " ";
            String lineNumber = String.format("%" + lineNumberWidth + "d", lineIndex + 1);
            String lineText = allLines.get(lineIndex);
            snippetLines.add(marker + " " + lineNumber + " | " + lineText);
        }

        return String.join(
            "\n\n",
            VOLATILITY_NOTICE,
            header(displayPath, selection),
            String.join("\n", "```", String.join("\n", snippetLines), "```")
        );
    }

    private static String header(String displayPath, Selection selection) {
        return selection.isSinglePoint()
            ? displayPath + ":" + (selection.startLineIndex() + 1)
            : displayPath + ":"
                + (selection.startLineIndex() + 1) + ":" + (selection.startColumnIndex() + 1)
                + "-"
                + (selection.endLineIndex() + 1) + ":" + (selection.endColumnIndex() + 1)
                + " (selection)";
    }

    record Selection(int startLineIndex, int startColumnIndex, int endLineIndex, int endColumnIndex) {
        static Selection singleLine(int lineIndex) {
            return new Selection(lineIndex, 0, lineIndex, 0);
        }

        boolean isSinglePoint() {
            return startLineIndex == endLineIndex && startColumnIndex == endColumnIndex;
        }

        boolean includesLine(int lineIndex) {
            return startLineIndex <= lineIndex && lineIndex <= endLineIndex;
        }
    }
}
