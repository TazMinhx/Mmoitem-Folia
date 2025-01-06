package net.Indyuce.mmoitems.util;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Basically a fancy pair of strings
 */
public class HintedString {
    private final String id, hint;

    public HintedString(String id) {
        this(id, null);
    }

    public HintedString(String id, @Nullable String hint) {
        this.id = id;
        this.hint = hint;
    }

    public String getId() {
        return id;
    }

    @Nullable
    public String getHint() {
        return hint;
    }

    @Override
    public String toString() {
        return getId();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HintedString choice = (HintedString) o;
        return id.equals(choice.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
