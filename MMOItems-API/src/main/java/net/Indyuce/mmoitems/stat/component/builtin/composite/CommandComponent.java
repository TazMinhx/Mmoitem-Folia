package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public class CommandComponent extends ObjectComponent {
    private StringComponent command;
    private DoubleComponent delay;
    private BooleanComponent console, op;

    private static final String COMMAND = "Command";
    private static final String DELAY = "Delay";
    private static final String CONSOLE = "Console";
    private static final String OP = "Op";

    public CommandComponent() {
        // Nothing
    }

    //region API

    @Nullable
    public String getCommand() {
        return StringComponent.getValue(command);
    }

    public void setCommand(@Nullable String command) {
        this.command = StringComponent.fromString(command);
    }

    public double getDelay() {
        return DoubleComponent.getValue(delay);
    }

    public void setDelay(double delay) {
        this.delay = DoubleComponent.from(delay);
    }

    public boolean isConsoleCommand() {
        return BooleanComponent.getValue(console);
    }

    public void setConsole(boolean console) {
        this.console = BooleanComponent.from(console);
    }

    public boolean hasOpPerms() {
        return BooleanComponent.getValue(op);
    }

    public void setOp(boolean op) {
        this.op = BooleanComponent.from(op);
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @Nullable StatComponent component) {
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

    @Override
    public StatComponent clone() {
        CommandComponent clone = new CommandComponent();

        clone.command = clone(command);
        clone.delay = clone(delay);
        clone.console = clone(console);
        clone.op = clone(op);

        return clone;
    }

    //endregion
}
