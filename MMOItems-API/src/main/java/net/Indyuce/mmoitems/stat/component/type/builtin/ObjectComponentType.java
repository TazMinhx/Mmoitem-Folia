package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.model.builtin.ObjectModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.Pair;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ObjectComponentType extends ComponentType<ObjectModel, ObjectComponent> {
    private final Map<String, ComponentType<?, ?>> fields = new LinkedHashMap<>();

    private boolean treedChildrenPaths;

    private String stringFormatSeparatorPattern;

    @Override
    public void editionUiDisplay(LoreWrapper lore, ObjectModel model) {
        throw new NotImplementedException();
    }

    @Override
    public boolean isTerminal() {

        // If input from a string is allowed, should be considered terminal
        if (stringFormatSeparatorPattern != null) return true;

        return super.isTerminal();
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
    public ComponentType<?, ?> getChildType(String key) {
        return Objects.requireNonNull(fields.get(key), String.format("Could not find field with key %s", key));
    }

    @Override
    public Object fromInput(@NotNull String playerInput) {

        // Load input from a string, if allowed
        if (stringFormatSeparatorPattern != null) {
            String[] split = playerInput.split(stringFormatSeparatorPattern);
            Validate.isTrue(split.length == fields.size(), "Invalid number of parameters");

            int counter = 0;
            Map<String, Object> ser = new HashMap<>();
            for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {
                String sub = split[counter++];
                Object obj = entry.getValue().fromInput(sub);
                ser.put(entry.getKey(), obj);
            }

            return ser;
        }

        throw new RuntimeException("Cannot input an object directly");
    }

    @Override
    public ObjectModel fromConfig(@NotNull Object object) {

        // Load object from a string, if allowed
        if (stringFormatSeparatorPattern != null && object instanceof String) {
            String format = object.toString();
            String[] split = format.split(stringFormatSeparatorPattern);
            Validate.isTrue(split.length == fields.size(), "Invalid number of parameters");

            ObjectModel comp = new ObjectModel();

            int counter = 0;
            for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {
                String sub = split[counter++];
                comp.getComponents().put(entry.getKey(), entry.getValue().fromConfig(sub));
            }

            return comp;
        }

        // Load object from a configuration section
        Validate.isTrue(object instanceof ConfigurationSection, "Must be a configuration section");
        ConfigurationSection section = (ConfigurationSection) object;

        ObjectModel comp = new ObjectModel();

        for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {
            final String path = entry.getKey().replace("_", "-");
            Object sub = section.get(path);
            if (sub == null && treedChildrenPaths) sub = section.get(path.replace("-", "."));
            if (sub == null) continue;
            // TODO object validation
            comp.getComponents().put(entry.getKey(), entry.getValue().fromConfig(sub));
        }

        return comp;
    }

    @Override
    public ObjectComponent fromJson(@NotNull JsonElement json) {
        ObjectComponent obj = new ObjectComponentImpl();
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
            ComponentType<?, ?> subComponentType = fields.get(entry.getKey());
            // TODO adapt JSON format
            obj.set(entry.getKey(), subComponentType.fromJson(entry.getValue()));
        }
        return obj;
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
                .addField("blue", DoubleComponentType.numericInt().setIcon(Material.BLUE_WOOL).setName("Blue").build())
                .stringFormat(" ");
    }

    public class Builder extends ComponentType<ObjectModel, ObjectComponent>.Builder {
        public Builder() {
            //setActionLoreTags("Left click to edit this material.", "Right click to remove this option.");
        }

        @Deprecated
        public Builder acceptTreedConfigPaths(boolean val) {
            treedChildrenPaths = true;
            return this;
        }

        public Builder addField(String key, ComponentType<?, ?> componentType) {
            fields.put(key, componentType);
            return this;
        }

        public Builder stringFormat(String separatorPattern) {
            Validate.notNull(separatorPattern, "Separator cannot be null");
            stringFormatSeparatorPattern = separatorPattern;
            return this;
        }

        @NotNull
        public ObjectComponentType build() {
            // TODO rules
            return (ObjectComponentType) super.build();
        }
    }
}
