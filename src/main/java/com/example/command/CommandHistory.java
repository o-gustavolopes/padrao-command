package com.example.command;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void run(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    public Command undo() {
        if (undoStack.isEmpty()) return null;
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
        return c;
    }

    public Command redo() {
        if (redoStack.isEmpty()) return null;
        Command c = redoStack.pop();
        c.execute();
        undoStack.push(c);
        return c;
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
    public int undoDepth()   { return undoStack.size(); }
    public int redoDepth()   { return redoStack.size(); }

    public List<String> undoStackDescriptions() {
        return Collections.unmodifiableList(
                undoStack.stream().map(Command::describe).collect(Collectors.toList()));
    }
}
