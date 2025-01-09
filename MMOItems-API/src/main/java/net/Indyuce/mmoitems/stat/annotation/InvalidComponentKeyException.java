package net.Indyuce.mmoitems.stat.annotation;

public class InvalidComponentKeyException extends RuntimeException {
    public InvalidComponentKeyException(Object caller, String key) {
        super(String.format("Component %s has no key %s", caller.getClass().getSimpleName(), key));
    }
}
