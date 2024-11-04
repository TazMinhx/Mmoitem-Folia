package net.Indyuce.mmoitems.stat.component.type.builtin;

import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.ObjectModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.Pair;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ObjectComponentType extends ComponentType<ObjectModel, ObjectComponent> {
    private final Map<String, ComponentType<?, ?>> fields = new LinkedHashMap<>();

    /**
     * Not a terminal component type, but this display all its subcomponents
     * on the same page nonetheless.
     * <p>
     * TODO
     */
    private boolean flattened;

    @Override
    public void editionUiDisplay(LoreWrapper lore, ObjectModel model) {
        throw new NotImplementedException();
    }

    public Map<String, ComponentType<?, ?>> getFields() {
        return fields;
    }

    /*
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void flatten(@NotNull List<Pair<ComponentType<?>, StatComponent>> list, @Nullable ObjectComponent statComponent) {

        // Do not collect this item, only collect its children
        fields.forEach((key, type) -> {
            StatComponent subcomponent = statComponent == null ? null : statComponent.get(key);
            ((ComponentType) type).flatten(list, subcomponent);
        });
    }
     */

    @NotNull
    @Override
    public List<Pair<String, ComponentType<?, ?>>> getChildrenTypes() {
        List<Pair<String, ComponentType<?, ?>>> subcomponents = new ArrayList<>();
        this.fields.forEach((key, comp) -> subcomponents.add(Pair.of(key, comp)));
        return subcomponents;
    }

    @Override
    public ObjectModel initialize(@NotNull Object object) {
        Validate.isTrue(object instanceof ConfigurationSection, "Must be a configuration section");
        ConfigurationSection section = (ConfigurationSection) object;

        ObjectModel comp = new ObjectModel();

        for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {
            Object sub = section.get(entry.getKey());
            comp.getComponents().put(entry.getKey(), entry.getValue().initialize(sub));
        }

        return comp;
    }

    @NotNull
    @Override
    public List<String> editionUiFormat(ObjectModel data) {
        throw new NotImplementedException();
    }

    @NotNull
    public static ObjectComponentType.Builder object() {
        return new ObjectComponentType().new Builder();
    }

    @NotNull
    public static ObjectComponentType.Builder color() {
        return new ObjectComponentType().new Builder()
                .addField("red", DoubleComponentType.numericInt().setIcon(Material.RED_WOOL).setName("Red").build())
                .addField("green", DoubleComponentType.numericInt().setIcon(Material.GREEN_WOOL).setName("Green").build())
                .addField("blue", DoubleComponentType.numericInt().setIcon(Material.BLUE_WOOL).setName("Blue").build());
    }

    public class Builder extends ComponentType<ObjectModel, ObjectComponent>.Builder {
        public Builder() {
            //setActionLoreTags("Left click to edit this material.", "Right click to remove this option.");
        }

        @Deprecated // TODO
        public Builder setFlattened(boolean flattened) {
            ObjectComponentType.this.flattened = flattened;
            return this;
        }

        public Builder addField(String key, ComponentType<?, ?> componentType) {
            fields.put(key, componentType);
            return this;
        }

        @NotNull
        public ObjectComponentType build() {
            // TODO rules
            return (ObjectComponentType) super.build();
        }
    }
}
