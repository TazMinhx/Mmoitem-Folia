package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;

public class StringModel implements Model<StringComponent> {
    private final String format;
    // TODO add string expression

    public StringModel(String format) {
        this.format = format;
    }

    public String getFormat() {
        return format;
    }

    public String getValue() {
        return format;
    }
}
