package net.Indyuce.mmoitems.stat.yaml;

import net.Indyuce.mmoitems.api.item.template.MMOItemTemplate;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public class SyntaxAdapter {
    private final String key;
    private final BiConsumer<MMOItemTemplate, Object> adapter;

    public SyntaxAdapter(String key, BiConsumer<MMOItemTemplate, Object> adapter) {
        this.key = key;
        this.adapter = adapter;
    }

    public String getKey() {
        return key;
    }

    public void adapt(@NotNull MMOItemTemplate template, @NotNull Object obj) {
        adapter.accept(template, obj);
    }
}
