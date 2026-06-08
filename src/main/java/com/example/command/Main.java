package com.example.command;

public class Main {

    private static void show(String label, TextEditor e, CommandHistory h) {
        System.out.printf("  [%s] texto=\"%s\"  | undo=%d redo=%d%n",
                label, e.getText(), h.undoDepth(), h.redoDepth());
    }

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        CommandHistory history = new CommandHistory();

        history.run(new InsertCommand(editor, 0, "Olá, mundo"));
        show("após insert 1", editor, history);

        history.run(new InsertCommand(editor, 10, "!"));
        show("após insert 2", editor, history);

        history.run(new ReplaceCommand(editor, 0, 4, "Oi,"));
        show("após replace ", editor, history);

        history.undo();
        show("após 1º undo ", editor, history);
        history.undo();
        show("após 2º undo ", editor, history);

        history.redo();
        show("após 1º redo ", editor, history);

        MacroCommand macro = new MacroCommand("addEnvelope")
                .add(new InsertCommand(editor, 0, ">>> "))
                .add(new InsertCommand(editor, editor.length() + 4, " <<<"));

        history.run(macro);
        show("após macro  ", editor, history);

        history.undo();
        show("após undo do macro", editor, history);
    }
}
