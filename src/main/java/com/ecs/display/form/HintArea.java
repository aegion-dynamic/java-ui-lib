package com.ecs.display.form;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JTextArea;

/**
 * A white comment box with grey hint text. Same idea as HintField.
 */
public class HintArea extends JTextArea {

    private static final long serialVersionUID = 1L;

    private final String hint;
    private boolean showingHint;

    public HintArea(final String hint, int rows, int columns) {
        super(rows, columns);
        this.hint = hint;
        Mono.styleField(this);
        setLineWrap(true);
        setWrapStyleWord(true);
        showHint();
        addFocusListener(new FocusAdapter() {
            /** Clears the hint while this field is being edited. */
            public void focusGained(FocusEvent event) {
                if (showingHint) {
                    setText("");
                    setForeground(Mono.FIELD_TEXT);
                    showingHint = false;
                }
            }

            /** Restores the hint when the field is left empty. */
            public void focusLost(FocusEvent event) {
                if (getText().trim().length() == 0) {
                    showHint();
                }
            }
        });
    }

    /** The typed text. The hint is not a value. */
    public String getValue() {
        if (showingHint) {
            return "";
        }
        return getText();
    }

    /** Show a saved value. An empty value puts the hint back. */
    public void setValue(String value) {
        if (value == null || value.trim().length() == 0) {
            showHint();
            return;
        }
        showingHint = false;
        setText(value);
        setForeground(Mono.FIELD_TEXT);
    }

    /** Shows the grey hint when the area is empty. */
    private void showHint() {
        showingHint = true;
        setText(hint);
        setForeground(Mono.MUTED);
    }
}
