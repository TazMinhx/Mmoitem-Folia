package net.Indyuce.mmoitems.stat.component.builtin.composite;

import com.sun.tools.javac.util.List;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.function.BiConsumer;

public class CommandComponent extends ObjectComponent {
    private StringComponent command;
    private DoubleComponent delay;
    private BooleanComponent console, op;

    public CommandComponent() {
        // Nothing
    }

    private static final String COMMAND = "Command";
    private static final String DELAY = "Delay";
    private static final String CONSOLE = "Console";
    private static final String OP = "Op";

    //region API

    @Nullable
    public String getCommand() {
        return command == null ? null : command.getValue();
    }

    public double getDelay() {
        return delay == null ? 0 : delay.getValue();
    }

    public boolean isConsoleCommand() {
        return console != null && console.getValue();
    }

    public boolean hasOpPerms() {
        return op != null && op.getValue();
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case COMMAND:
                command = (StringComponent) component;
                return;
            case DELAY:
                delay = (DoubleComponent) component;
                return;
            case CONSOLE:
                console = (BooleanComponent) component;
                return;
            case OP:
                op = (BooleanComponent) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case COMMAND:
                return command;
            case DELAY:
                return delay;
            case CONSOLE:
                return console;
            case OP:
                return op;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (command != null) action.accept(COMMAND, command);
        if (delay != null) action.accept(DELAY, delay);
        if (console != null) action.accept(CONSOLE, console);
        if (op != null) action.accept(OP, op);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(COMMAND, DELAY, CONSOLE, OP);
    }

    @Override
    public StatComponent clone() {
        CommandComponent clone = new CommandComponent();

        clone.command = StatComponent.clone(command);
        clone.delay = StatComponent.clone(delay);
        clone.console = StatComponent.clone(console);
        clone.op = StatComponent.clone(op);

        return clone;
    }

    //endregion
}
