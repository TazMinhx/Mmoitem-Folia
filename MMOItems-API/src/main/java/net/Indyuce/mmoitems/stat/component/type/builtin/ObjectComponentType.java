package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.builtin.composite.ColorComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.ObjectModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.Pair;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

public class ObjectComponentType extends ComponentType<ObjectModel, ObjectComponent> {
    private final Map<String, ComponentType<?, ?>> fields = new LinkedHashMap<>();
    private final Map<String, String> legacyConfigKeys = new HashMap<>();

    @NotNull
    private Supplier<ObjectComponent> componentInstanciator = ObjectComponentImpl::new;
    //private Supplier<ObjectModel> modelInstanciator = ObjectModel::new;

    private String stringFormatSeparatorPattern;
    private boolean strictSeparatedStringFormat;

    @Nullable
    private String uniqueSerializable;

    private MergeMethod mergeMethod = MergeMethod.MERGE_EACH;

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

    @Override
    public boolean isTerminal() {

        // If input from a string is allowed, should be considered terminal
        //if (stringFormatSeparatorPattern != null) return true;

        return super.isTerminal();
    }

    public Map<String, ComponentType<?, ?>> getFields() {
        return fields;
    }

    @NotNull
    public List<Pair<String, ComponentType<?, ?>>> getChildrenTypes() {
        List<Pair<String, ComponentType<?, ?>>> subcomponents = new ArrayList<>();
        this.fields.forEach((key, comp) -> subcomponents.add(Pair.of(key, comp)));
        return subcomponents;
    }

    @NotNull
    public ComponentType<?, ?> getChildType(String key) {
        return Objects.requireNonNull(fields.get(key), String.format("Could not find field with key %s", key));
    }

    @Override
    public Object inputToConfig(@NotNull String playerInput) {

        // Load input from a string, if allowed
        if (stringFormatSeparatorPattern != null) {
            String[] split = playerInput.split(stringFormatSeparatorPattern, fields.size());
            Validate.isTrue(split.length == fields.size(), "Invalid number of parameters");

            int counter = 0;
            Map<String, Object> ser = new HashMap<>();
            for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {
                String sub = split[counter++];
                Object obj = entry.getValue().inputToConfig(sub);
                ser.put(entry.getKey(), obj);
            }

            return ser;
        }

        throw new RuntimeException("Cannot input non terminal component type");
    }

    @Override
    public ObjectModel fromConfig(@NotNull Object object) {

        // If there's only one subfield that is not internal, should be edited/loaded from config.
        // Example: gemstones/gemsockets
        if (uniqueSerializable != null) {
            ObjectModel model = new ObjectModel();

            Model<?> submodel = getChildType(uniqueSerializable).fromConfig(object);
            model.getModels().put(uniqueSerializable, submodel);

            return model;
        }

        // Load object from a string, if allowed
        if (stringFormatSeparatorPattern != null && object instanceof String) {
            String format = object.toString();
            String[] split = format.split(stringFormatSeparatorPattern);
            if (strictSeparatedStringFormat)
                Validate.isTrue(split.length == fields.size(), "Invalid number of parameters");

            ObjectModel comp = new ObjectModel();

            int counter = 0;
            for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {
                if (counter >= split.length) break;
                String sub = split[counter++];
                comp.getModels().put(entry.getKey(), entry.getValue().fromConfig(sub));
            }

            return comp;
        }

        // Load object from a configuration section
        Validate.isTrue(object instanceof ConfigurationSection, "Must be a configuration section");
        ConfigurationSection section = (ConfigurationSection) object;

        ObjectModel comp = new ObjectModel();

        for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet()) {

            // Flattened sub-components
            if (entry.getValue().isFlattened()) {
                comp.getModels().put(entry.getKey(), entry.getValue().fromConfig(section));
                continue;
            }

            // This snake-case-format is experimentally much better (and required) for backwards compatibility
            String configPath = entry.getKey().replace("_", "-").toLowerCase();
            Object sub = section.get(configPath);
            String legacyConfigPath;

            // [BACKWARDS COMPATIBILITY] Support older config syntax without the need to use a config adapter.
            if (sub == null && (legacyConfigPath = legacyConfigKeys.get(entry.getKey())) != null)
                sub = section.get(legacyConfigPath);

            // Null components are well handled in MMOItems
            if (sub == null) continue;

            comp.getModels().put(entry.getKey(), entry.getValue().fromConfig(sub));
        }

        return comp;
    }

    @NotNull
    @Override
    public ObjectComponent fromJson(@NotNull JsonElement json) {
        ObjectComponent obj = generateEmptyComponent();

        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
            ComponentType<?, ?> subComponentType = fields.get(entry.getKey());
            // TODO adapt JSON format
            obj.set(entry.getKey(), subComponentType.fromJson(entry.getValue()));
        }

        return obj;
    }

    @Override
    public void displayInEditor(LoreWrapper lore, ObjectModel model) {
        lore.clearBuffer();
        // Objects must implement custom lore formatting
    }

    @Override
    public ObjectComponent generateEmptyComponent() {
        //for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet())
        //    comp.set(entry.getKey(), entry.getValue().generateEmptyComponent());
        return componentInstanciator.get();
    }

    @Override
    public JsonElement toJson(@NotNull ObjectComponent component) {
        JsonObject object = new JsonObject();

        // Use foreach to support dynamic and
        // hardcoded implementations of object components.
        component.forEachComponent((key, value) -> object.add(key, ((ComponentType) getChildType(key)).toJson(value)));

        return object;
    }

    @Override
    public ObjectComponent randomize(ObjectModel model, MMOItemBuilder builder) {
        return model.randomize(this, builder);
    }

    //region Merging

    @Override
    public void mergeComponents(@NotNull ObjectComponent base, @NotNull ObjectComponent extra) {
        base.mergeWith(mergeMethod, this, extra);
    }

    public static enum MergeMethod {

        /**
         * Fully replace base component by the new component
         */
        REPLACE,

        /**
         * Object keys are merged, old values are ignored in case of collision,
         * only newest values are taken into account.
         */
        REPLACE_EACH,

        /**
         * Object keys are kept and value pairs are merged in case of collision.
         * Default merge method and most logical in most scenarios.
         */
        MERGE_EACH,
    }

    //endregion

    //region Build

    @NotNull
    public static ObjectComponentType.Builder init() {
        return new ObjectComponentType().new Builder();
    }

    @NotNull
    public static ObjectComponentType.Builder color() {
        return new ObjectComponentType().new Builder()
                .implementation(ColorComponent::new)
                .addField("Red", NumberComponentType.integer().icon(Material.RED_WOOL).name("Red").build())
                .addField("Green", NumberComponentType.integer().icon(Material.GREEN_WOOL).name("Green").build())
                .addField("Blue", NumberComponentType.integer().icon(Material.BLUE_WOOL).name("Blue").build())
                .stringSeparatedStringFormat(" ", true);
    }

    @NotNull
    @Deprecated
    public static ObjectComponentType.Builder compile(Class<?> componentClass) {
        /*
        Builder builder = new ObjectComponentType().new Builder();

        GenerateObjectComponentType annot = componentClass.getAnnotation(GenerateObjectComponentType.class);
        Validate.notNull(annot, "Component class is not annotated");

        // Add fields
        for (Field field : componentClass.getDeclaredFields()) {
            net.Indyuce.mmoitems.stat.annotation.Field fieldAnnot = field.getAnnotation();
            if (fieldAnnot == null) continue;

            // TODO once we can serialize component types into JSON
            builder.addField(fieldAnnot.id(), )
        }

        // String separator
        if (!annot.stringSeparator().isEmpty()) builder.stringSeparatedStringFormat(annot.stringSeparator());

        return builder;
        */
        throw new RuntimeException("Not implemented");
    }

    public class Builder extends ComponentType<ObjectModel, ObjectComponent>.Builder {
        Builder() {
            //setActionLoreTags("Left click to edit this material.", "Right click to remove this option.");
        }

        public Builder implementation(@NotNull Supplier<ObjectComponent> componentInstanciator) {
            Validate.notNull(componentInstanciator, "Component instanciator cannot be null");

            ObjectComponentType.this.componentInstanciator = componentInstanciator;
            return this;
        }

        @BackwardsCompatibility(version = "7.0")
        public Builder addField(String key, @NotNull String legacyConfigKey, ComponentType<?, ?> componentType) {
            ObjectComponentType.this.legacyConfigKeys.put(key, legacyConfigKey);
            return addField(key, componentType);
        }

        public Builder addField(String key, ComponentType<?, ?> componentType) {
            fields.put(key, componentType);
            return this;
        }

        public Builder stringSeparatedStringFormat(String separatorPattern, boolean strict) {
            Validate.notNull(separatorPattern, "Separator cannot be null");

            strictSeparatedStringFormat = strict;
            stringFormatSeparatorPattern = separatorPattern;
            return this;
        }

        @NotNull
        public ObjectComponentType build() {
            ObjectComponentType.this.uniqueSerializable = uniqueSerializable();

            return (ObjectComponentType) super.build();
        }
    }

    @Nullable
    private String uniqueSerializable() {
        String unique = null;

        for (Map.Entry<String, ComponentType<?, ?>> entry : fields.entrySet())
            // Serializable = non-internal OR flattened
            if (!entry.getValue().isInternal() || entry.getValue().isFlattened()) {
                if (unique != null) return null;
                else unique = entry.getKey();
            }

        return unique;
    }

    //endregion
}
