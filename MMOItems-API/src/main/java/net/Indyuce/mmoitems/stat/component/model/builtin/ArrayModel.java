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
import java.util.stream.Collectors;

public class ArrayModel<C extends StatComponent> implements Model<ArrayComponent<C>> {
    private final List<Pair<String, Model<?>>> submodels = new ArrayList<>();

    public List<Pair<String, Model<?>>> getKeyedSubmodels() {
        return submodels;
    }

    public List<Model<?>> getSubmodels() {
        return submodels.stream().map(Pair::getValue).collect(Collectors.toList());
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        int index = Integer.parseInt(key); // Return exception if keying is wrong
        Pair<String, Model<?>> found = submodels.get(index);
        return found == null ? null : found.getValue();
    }

    public ArrayComponent<C> randomize(ArrayComponentType<C> componentType, MMOItemBuilder builder) {
        ArrayComponent<C> randomized = new ArrayComponent<>();

        for (Pair<String, Model<?>> submodel : submodels) {
            C c = (C) ((ComponentType) componentType.getSubType()).randomize(submodel.getValue(), builder);
            randomized.getComponents().add(c);
        }

        // allow for some sort of syntax to pick a random number of elements from the list
        // using weights just like drop tables. that would be a huge plus
        return randomized;
    }
}
