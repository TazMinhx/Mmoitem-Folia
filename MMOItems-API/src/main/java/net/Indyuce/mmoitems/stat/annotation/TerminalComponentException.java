package net.Indyuce.mmoitems.stat.annotation;

public class TerminalComponentException extends RuntimeException {
    public TerminalComponentException(Object callerObject) {
        super(String.format("Terminal component type. No subcomponent for %s", callerObject.getClass().getSimpleName()));
    }
}
