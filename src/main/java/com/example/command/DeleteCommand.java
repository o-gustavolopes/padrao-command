package com.example.command;

import java.util.Objects;

public class DeleteCommand implements Command {

    private final TextEditor editor;
    private final int start;
    private final int end;
    private String removed;

    public DeleteCommand(TextEditor editor, int start, int end) {
        this.editor = Objects.requireNonNull(editor);
        this.start = start;
        this.end = end;
    }

    @Override
    public void execute() {
        removed = editor.delete(start, end);
    }

    @Override
    public void undo() {
        if (removed == null) {
            throw new IllegalStateException("undo sem execute prévio");
        }
        editor.insert(start, removed);
    }

    @Override
    public String describe() {
        return "Delete(" + start + ".." + end + ")";
    }
}
