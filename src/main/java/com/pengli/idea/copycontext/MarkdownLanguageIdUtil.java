package com.pengli.idea.copycontext;

import com.intellij.openapi.vfs.VirtualFile;
import java.util.Locale;
import java.util.Map;

final class MarkdownLanguageIdUtil {
    private static final Map<String, String> EXTENSION_TO_LANGUAGE = Map.ofEntries(
        Map.entry("c", "c"),
        Map.entry("cc", "cpp"),
        Map.entry("cpp", "cpp"),
        Map.entry("cs", "csharp"),
        Map.entry("css", "css"),
        Map.entry("go", "go"),
        Map.entry("h", "c"),
        Map.entry("hh", "cpp"),
        Map.entry("hpp", "cpp"),
        Map.entry("html", "html"),
        Map.entry("java", "java"),
        Map.entry("js", "javascript"),
        Map.entry("json", "json"),
        Map.entry("jsx", "javascriptreact"),
        Map.entry("kt", "kotlin"),
        Map.entry("kts", "kotlin"),
        Map.entry("less", "less"),
        Map.entry("md", "markdown"),
        Map.entry("mjs", "javascript"),
        Map.entry("php", "php"),
        Map.entry("py", "python"),
        Map.entry("rb", "ruby"),
        Map.entry("rs", "rust"),
        Map.entry("scss", "scss"),
        Map.entry("sh", "bash"),
        Map.entry("sql", "sql"),
        Map.entry("swift", "swift"),
        Map.entry("ts", "typescript"),
        Map.entry("tsx", "typescriptreact"),
        Map.entry("vue", "vue"),
        Map.entry("xml", "xml"),
        Map.entry("yaml", "yaml"),
        Map.entry("yml", "yaml"),
        Map.entry("zsh", "bash")
    );

    private MarkdownLanguageIdUtil() {
    }

    static String resolve(VirtualFile file) {
        return resolveFromName(file == null ? null : file.getName());
    }

    static String resolveFromName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "";
        }

        int extensionIndex = fileName.lastIndexOf('.');
        if (extensionIndex < 0 || extensionIndex == fileName.length() - 1) {
            return "";
        }

        String extension = fileName.substring(extensionIndex + 1).toLowerCase(Locale.ROOT);
        return EXTENSION_TO_LANGUAGE.getOrDefault(extension, extension);
    }
}
