package com.example.command;

import java.util.Objects;

public class InsertCommand implements Command {

    private final TextEditor editor;
    private final int position;
    private final String text;

    public InsertCommand(TextEditor editor, int position, String text) {
        this.editor = Objects.requireNonNull(editor);
        this.position = position;
        this.text = Objects.requireNonNull(text);
    }

    @Override
    public void execute() {
        editor.insert(position, text);
    }

    @Override
    public void undo() {
        editor.delete(position, position + text.length());
    }

    @Override
    public String describe() {
        return "Insert(pos=" + position + ", \"" + text + "\")";
    }
}
