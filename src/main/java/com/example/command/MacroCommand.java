package com.example.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MacroCommand implements Command {

    private final String name;
    private final List<Command> commands = new ArrayList<>();

    public MacroCommand(String name) {
        this.name = name;
    }

    public MacroCommand add(Command command) {
        commands.add(command);
        return this;
    }

    public List<Command> getCommands() {
        return Collections.unmodifiableList(commands);
    }

    @Override
    public void execute() {
        for (Command c : commands) c.execute();
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }

    @Override
    public String describe() {
        StringBuilder sb = new StringBuilder("Macro[").append(name).append(":");
        for (int i = 0; i < commands.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(commands.get(i).describe());
        }
        return sb.append("]").toString();
    }
}
