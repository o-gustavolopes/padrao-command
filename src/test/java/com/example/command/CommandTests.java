package com.example.command;

import static com.example.command.TestRunner.assertEquals;
import static com.example.command.TestRunner.assertFalse;
import static com.example.command.TestRunner.assertNotNull;
import static com.example.command.TestRunner.assertNull;
import static com.example.command.TestRunner.assertThrows;
import static com.example.command.TestRunner.assertTrue;

public class CommandTests {

    public void testInsertExecutes() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "abc"));
        assertEquals("abc", e.getText(), "Texto após insert");
    }

    public void testInsertUndo() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "abc"));
        h.undo();
        assertEquals("", e.getText(), "Undo deve apagar a inserção");
        assertTrue(h.canRedo(), "Após undo, pode redo");
        assertFalse(h.canUndo(), "Sem mais undo após desfazer tudo");
    }

    public void testRedoReapplies() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "abc"));
        h.undo();
        h.redo();
        assertEquals("abc", e.getText(), "Redo restaura o estado");
        assertFalse(h.canRedo(), "Redo consumido");
        assertTrue(h.canUndo(), "Pode desfazer de novo");
    }

    public void testDeleteAndUndo() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "Hello World"));
        h.run(new DeleteCommand(e, 5, 11));
        assertEquals("Hello", e.getText(), "Após delete");
        h.undo();
        assertEquals("Hello World", e.getText(), "Undo restaura caractere por caractere");
    }

    public void testReplaceAndUndoDifferentSize() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "Hello World"));
        h.run(new ReplaceCommand(e, 6, 11, "Java"));
        assertEquals("Hello Java", e.getText(), "Após replace");
        h.undo();
        assertEquals("Hello World", e.getText(), "Undo lida com tamanhos diferentes");
    }

    public void testMultipleUndoRedoSequence() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "a"));
        h.run(new InsertCommand(e, 1, "b"));
        h.run(new InsertCommand(e, 2, "c"));
        assertEquals("abc", e.getText(), "Sequência aplicada");

        h.undo(); assertEquals("ab", e.getText(), "1º undo");
        h.undo(); assertEquals("a",  e.getText(), "2º undo");
        h.undo(); assertEquals("",   e.getText(), "3º undo");

        h.redo(); assertEquals("a",  e.getText(), "1º redo");
        h.redo(); assertEquals("ab", e.getText(), "2º redo");
        h.redo(); assertEquals("abc",e.getText(), "3º redo");
    }

    public void testRunClearsRedoStack() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "a"));
        h.run(new InsertCommand(e, 1, "b"));
        h.undo();
        assertTrue(h.canRedo(), "Redo disponível antes do novo run");

        h.run(new InsertCommand(e, 1, "X"));
        assertEquals("aX", e.getText(), "Novo run aplicado");
        assertFalse(h.canRedo(), "Redo limpo após nova ação");
    }

    public void testUndoRedoOnEmptyStacks() {
        CommandHistory h = new CommandHistory();
        assertNull(h.undo(), "undo vazio devolve null");
        assertNull(h.redo(), "redo vazio devolve null");
        assertFalse(h.canUndo(), "vazio");
        assertFalse(h.canRedo(), "vazio");
    }

    public void testMacroExecutesAndUndoesAll() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        h.run(new InsertCommand(e, 0, "Mundo"));

        MacroCommand macro = new MacroCommand("envelope")
                .add(new InsertCommand(e, 0, "Olá, "))
                .add(new InsertCommand(e, 10, "!"));
        h.run(macro);

        assertEquals("Olá, Mundo!", e.getText(), "Macro aplicado");
        assertEquals(2, h.undoDepth(), "História tem 2 itens: insert + macro");

        h.undo();
        assertEquals("Mundo", e.getText(), "Macro desfeito por completo");
    }

    public void testMacroIsSingleHistoryEntry() {
        TextEditor e = new TextEditor();
        CommandHistory h = new CommandHistory();
        MacroCommand macro = new MacroCommand("two")
                .add(new InsertCommand(e, 0, "a"))
                .add(new InsertCommand(e, 1, "b"));
        h.run(macro);
        assertEquals(1, h.undoDepth(), "Macro conta como 1 no histórico");
        assertEquals("ab", e.getText(), "Aplicou os 2 sub-comandos");
    }

    public void testDeleteUndoWithoutExecuteThrows() {
        TextEditor e = new TextEditor();
        e.insert(0, "hello");
        DeleteCommand cmd = new DeleteCommand(e, 0, 3);
        assertThrows(IllegalStateException.class, cmd::undo,
                "undo sem execute deve falhar");
    }

    public void testInvalidPositionThrows() {
        TextEditor e = new TextEditor();
        assertThrows(IndexOutOfBoundsException.class,
                () -> e.insert(5, "x"),
                "Inserir em posição 5 de buffer vazio deve falhar");
    }

    public void testDescribeIncludesArgs() {
        TextEditor e = new TextEditor();
        Command c1 = new InsertCommand(e, 3, "hi");
        Command c2 = new DeleteCommand(e, 1, 2);
        assertNotNull(c1.describe(), "describe insert");
        assertNotNull(c2.describe(), "describe delete");
        assertTrue(c1.describe().contains("3"),  "menciona posição");
        assertTrue(c1.describe().contains("hi"), "menciona texto");
    }

    public static void main(String[] args) {
        int code = TestRunner.run(CommandTests.class);
        System.exit(code);
    }
}
