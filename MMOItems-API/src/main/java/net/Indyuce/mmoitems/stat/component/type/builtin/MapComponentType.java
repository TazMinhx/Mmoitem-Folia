package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.MapModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.apache.commons.lang.Validate;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * A dynamic map with key validation if necessary. Objects are structures with
 * a set number of fields, maps can contain any field. This comes handy for
 * modifier maps (abilities) or even enchant maps.
 */
public class MapComponentType<C extends StatComponent> extends ComponentType<MapModel<C>, MapComponent<C>> {

    /**
     * The component type that you can find inside the map.
     * This must be specified for MMOItems to parse tags containing
     * arrays of arbitrary types into component objects.
     */
    private ComponentType<?, C> subtype;

    /**
     * Ignores some keys in the configuration section. This helps
     * when parsing flattened subcomponents.
     */
    @BackwardsCompatibility(version = "7.0")
    private Predicate<String> keyValidator;

    private MergeMethod mergeMethod = MergeMethod.MERGE_EACH;

    @NotNull
    private Supplier<? extends MapComponent<C>> componentInstanciator = MapComponent::new;

    public ComponentType<?, C> getSubtype() {
        return subtype;
    }

    @Override
    public void displayInEditor(LoreWrapper lore, MapModel<C> model) {
        //TODO
        lore.append("MAP{..}");
    }

    @Override
    public MapModel<C> fromConfig(@NotNull Object object) {

        // From config section
        if (object instanceof ConfigurationSection) {
            MapModel<C> model = new MapModel<>();

            ConfigurationSection config = (ConfigurationSection) object;
            for (String key : config.getKeys(false)) {

                // Validate key
                if (keyValidator != null && !keyValidator.test(key)) continue;

                model.getModels().put(key, subtype.fromConfig(config.get(key)));
            }

            return model;
        }

        // Invalid format
        else throw new IllegalArgumentException("Must be a configuration section");
    }

    @Nullable
    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        throw new RuntimeException("Cannot directly input maps");
    }

    @NotNull
    @Override
    public MapComponent<C> fromJson(@NotNull JsonElement json) {
        MapComponent<C> map = generateEmptyComponent();

        // Parse json object as map
        JsonObject obj = json.getAsJsonObject();
        for (String key : obj.keySet())
            map.asMap().put(key, getSubtype().fromJson(obj.get(key)));

        return map;
    }

    @Nullable
    @Override
    public JsonElement toJson(@NotNull MapComponent<C> component) {
        JsonObject object = new JsonObject();

        component.asMap().forEach((key, val) -> object.add(key, subtype.toJson(val)));

        return object;
    }

    @Override
    public MapComponent<C> generateEmptyComponent() {
        return componentInstanciator.get();
    }

    @Override
    public MapComponent<C> randomize(MapModel<C> model, MMOItemBuilder builder) {
        MapComponent<C> comp = generateEmptyComponent();

        model.getModels().forEach((key, submodel) -> comp.asMap().put(key, (C) ((ComponentType) subtype).randomize(submodel, builder)));

        return comp;
    }

    @NotNull
    @Override
    public ComponentType<?, ?> getChildType(String key) {
        // No matter the key, subtype is always the same
        return subtype;
    }

    //region Merging

    @Override
    public void mergeComponents(@NotNull MapComponent<C> base, @NotNull MapComponent<C> extra) {
        base.mergeWith(mergeMethod, subtype, extra);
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
    public static <M extends Model<C>, T extends ComponentType<M, C>, C extends StatComponent> MapComponentType<C>.Builder mapOf(T of) {
        return new MapComponentType<C>().new Builder().of(of);
    }

    public class Builder extends ComponentType<MapModel<C>, MapComponent<C>>.Builder {
        Builder() {
        }

        public <M extends Model<C>> Builder of(@NotNull ComponentType<M, C> subtype) {
            MapComponentType.this.subtype = subtype;
            return this;
        }

        public Builder mergeMethod(@NotNull MergeMethod mergeMethod) {
            Validate.notNull(mergeMethod, "Merge method cannot be null");

            MapComponentType.this.mergeMethod = mergeMethod;
            return this;
        }

        public Builder validateConfigKeys(Predicate<String> keyValidator) {
            MapComponentType.this.keyValidator = keyValidator;
            return this;
        }

        public Builder implementation(@NotNull Supplier<? extends MapComponent<C>> componentInstanciator) {
            Validate.notNull(componentInstanciator, "Component instanciator cannot be null");

            MapComponentType.this.componentInstanciator = componentInstanciator;
            return this;
        }

        @NotNull
        public MapComponentType<C> build() {
            Validate.notNull(subtype, "Subtype cannot be null");

            return (MapComponentType<C>) super.build();
        }
    }

    //endregion
}
