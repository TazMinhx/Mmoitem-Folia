package net.Indyuce.mmoitems.stat.legacy;

import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.BiConsumer;

public class LegacyConfigAdapter {
    private final String key;
    private final BiConsumer<Map<ItemStat<?, ?>, Model<?>>, Object> adapter;

    public LegacyConfigAdapter(String key, BiConsumer<Map<ItemStat<?, ?>, Model<?>>, Object> adapter) {
        this.key = key;
        this.adapter = adapter;
    }

    public String getKey() {
        return key;
    }

    public void adapt(@NotNull Map<ItemStat<?, ?>, Model<?>> template, @NotNull Object obj) {
        adapter.accept(template, obj);
    }
}
