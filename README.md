# Copy Context For AI

IntelliJ IDEA plugin that copies the current line, or selected lines when text is selected, with two lines of surrounding context, the file path, exact line/column range, and a Markdown code block for AI prompts.

## Shortcut

- macOS: `Cmd+Option+Shift+C`
- Windows/Linux: `Ctrl+Alt+Shift+C`

## Output example

````text
Note: these line numbers and contents may have changed by the time you read this if other edits landed in the file later.

web/src/App.tsx:337 (context 335-339)

```typescriptreact
  335 |       render: (_value, row) => (
  336 |         <Typography.Text style={{ fontSize: 13, lineHeight: 1.35 }}>
> 337 |           {getRowContent(row) || "-"}
  338 |         </Typography.Text>
  339 |       ),
```
````

When text is selected, selected lines are prefixed with `>` and selected columns are marked with `^`.

## Run locally

```bash
./gradlew runIde
```

Then open a file in the Development Instance and press the shortcut in the editor.
