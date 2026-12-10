
package hotelhub.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class CommandHistory {

    private final Deque<Command> undoStack =
            new ArrayDeque<>();

    private final Deque<Command> redoStack =
            new ArrayDeque<>();

    public void execute(Command command) {

        Objects.requireNonNull(command);

        command.execute();

        undoStack.push(command);

        redoStack.clear();
    }

    public void undo() {

        if (!canUndo()) {
            return;
        }

        Command command = undoStack.peek();

        command.undo();

        undoStack.pop();

        redoStack.push(command);
    }

    public void redo() {

        if (!canRedo()) {
            return;
        }

        Command command = redoStack.peek();

        command.execute();

        redoStack.pop();

        undoStack.push(command);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
