package com.example.command;

import java.util.Objects;

public class ReplaceCommand implements Command {

    private final TextEditor editor;
    private final int start;
    private final int end;
    private final String replacement;
    private String removed;

    public ReplaceCommand(TextEditor editor, int start, int end, String replacement) {
        this.editor = Objects.requireNonNull(editor);
        this.start = start;
        this.end = end;
        this.replacement = Objects.requireNonNull(replacement);
    }

    @Override
    public void execute() {
        removed = editor.replace(start, end, replacement);
    }

    @Override
    public void undo() {
        if (removed == null) {
            throw new IllegalStateException("undo sem execute prévio");
        }
        editor.replace(start, start + replacement.length(), removed);
    }

    @Override
    public String describe() {
        return "Replace(" + start + ".." + end + ", \"" + replacement + "\")";
    }
}
