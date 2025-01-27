package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.util.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ArrayModel<C extends StatComponent> implements Model<ArrayComponent<C>> {
    // TODO use linkedhashset?
    private final List<Pair<String, Model<?>>> models = new ArrayList<>();

    public List<Pair<String, Model<?>>> getKeyedModels() {
        return models;
    }

    public List<Model<?>> getModels() {
        return models.stream().map(Pair::getValue).collect(Collectors.toList());
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        for (Pair<String, Model<?>> pair : models)
            if (pair.getKey().equals(key))
                return pair.getValue();
        return null;
    }

    public String findNewKey() {
        AtomicInteger counter = new AtomicInteger(1);
        while (models.stream().anyMatch(pair -> pair.getKey().equals(String.valueOf(counter.get())))) {
            counter.incrementAndGet();
        }
        return String.valueOf(counter);
    }

    public ArrayComponent<C> randomize(ArrayComponentType<C> componentType, MMOItemBuilder builder) {
        ArrayComponent<C> randomized = new ArrayComponent<>();

        for (Pair<String, Model<?>> submodel : models) {
            C c = (C) ((ComponentType) componentType.getSubType()).randomize(submodel.getValue(), builder);
            randomized.asList().add(c);
        }

        // Allow for some sort of syntax to pick a random number of elements from
        // the list using weights just like drop tables. that would be a huge plus
        return randomized;
    }
}
