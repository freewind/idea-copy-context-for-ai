package com.pengli.idea.copycontext;

import com.intellij.openapi.options.Configurable;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

public final class CopyContextConfigurable implements Configurable {
    private static final int MAX_CONTEXT_LINE_COUNT = 10_000;

    private JSpinner beforeLineCountInput;
    private JSpinner afterLineCountInput;

    @Override
    public @Nls String getDisplayName() {
        return "Copy Context For AI";
    }

    @Override
    public @Nullable JComponent createComponent() {
        CopyContextSettings settings = CopyContextSettings.getInstance();
        beforeLineCountInput = new JSpinner(new SpinnerNumberModel(
            settings.getBeforeLineCount(),
            0,
            MAX_CONTEXT_LINE_COUNT,
            1
        ));
        afterLineCountInput = new JSpinner(new SpinnerNumberModel(
            settings.getAfterLineCount(),
            0,
            MAX_CONTEXT_LINE_COUNT,
            1
        ));

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets.set(0, 0, 8, 8);

        GridBagConstraints inputConstraints = new GridBagConstraints();
        inputConstraints.gridx = 1;
        inputConstraints.weightx = 1;
        inputConstraints.anchor = GridBagConstraints.WEST;
        inputConstraints.fill = GridBagConstraints.HORIZONTAL;
        inputConstraints.insets.set(0, 0, 8, 0);

        labelConstraints.gridy = 0;
        inputConstraints.gridy = 0;
        panel.add(new JLabel("Lines before"), labelConstraints);
        panel.add(beforeLineCountInput, inputConstraints);

        labelConstraints.gridy = 1;
        inputConstraints.gridy = 1;
        panel.add(new JLabel("Lines after"), labelConstraints);
        panel.add(afterLineCountInput, inputConstraints);

        GridBagConstraints spacerConstraints = new GridBagConstraints();
        spacerConstraints.gridy = 2;
        spacerConstraints.weighty = 1;
        panel.add(new JPanel(), spacerConstraints);

        return panel;
    }

    @Override
    public boolean isModified() {
        CopyContextSettings settings = CopyContextSettings.getInstance();
        return beforeLineCountInput != null
            && afterLineCountInput != null
            && (settings.getBeforeLineCount() != getInputValue(beforeLineCountInput)
            || settings.getAfterLineCount() != getInputValue(afterLineCountInput));
    }

    @Override
    public void apply() {
        CopyContextSettings settings = CopyContextSettings.getInstance();
        settings.setBeforeLineCount(getInputValue(beforeLineCountInput));
        settings.setAfterLineCount(getInputValue(afterLineCountInput));
    }

    @Override
    public void reset() {
        CopyContextSettings settings = CopyContextSettings.getInstance();
        beforeLineCountInput.setValue(settings.getBeforeLineCount());
        afterLineCountInput.setValue(settings.getAfterLineCount());
    }

    private static int getInputValue(JSpinner input) {
        return ((Number) input.getValue()).intValue();
    }
}
