package net.Indyuce.mmoitems.stat.yaml;

import io.lumine.mythic.lib.UtilityMethods;
import net.Indyuce.mmoitems.api.item.template.ModelContainer;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public class SyntaxAdapter {
    private final String key;
    private final BiConsumer<ModelContainer, Object> adapter;

    public SyntaxAdapter(String key, BiConsumer<ModelContainer, Object> adapter) {
        this.key = UtilityMethods.enumName(key);
        this.adapter = adapter;
    }

    public String getKey() {
        return key;
    }

    public void adapt(@NotNull ModelContainer template, @NotNull Object obj) {
        adapter.accept(template, obj);
    }
}
