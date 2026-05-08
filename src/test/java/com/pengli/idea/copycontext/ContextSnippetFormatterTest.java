package com.pengli.idea.copycontext;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ContextSnippetFormatterTest {
    @Test
    void formatsSnippetLikePromptFriendlyMarkdown() {
        String snippet = ContextSnippetFormatter.format(
            "web/src/App.tsx",
            "typescriptreact",
            List.of(
                "      render: (_value, row) => (",
                "        <Typography.Text style={{ fontSize: 13, lineHeight: 1.35 }}>",
                "          {getRowContent(row) || \"-\"}",
                "        </Typography.Text>",
                "      ),"
            ),
            2,
            1,
            1
        );

        assertEquals(
            """
            May change

            web/src/App.tsx:3

            ```
              2 |         <Typography.Text style={{ fontSize: 13, lineHeight: 1.35 }}>
            > 3 |           {getRowContent(row) || "-"}
              4 |         </Typography.Text>
            ```
            """.stripTrailing(),
            snippet
        );
    }

    @Test
    void formatsSelectedTextWithTwoLinesOfContext() {
        String snippet = ContextSnippetFormatter.format(
            "src/Main.java",
            "java",
            List.of(
                "class Main {",
                "  void run() {",
                "    call(first,",
                "      second);",
                "  }",
                "}",
                ""
            ),
            new ContextSnippetFormatter.Selection(2, 9, 3, 12),
            1,
            1
        );

        assertEquals(
            """
            May change

            src/Main.java:3:10-4:13 (selection)

            ```
              2 |   void run() {
            > 3 |     call(first,
            > 4 |       second);
              5 |   }
            ```
            """.stripTrailing(),
            snippet
        );
    }
}
