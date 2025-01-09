package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.MapModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A dynamic map with key validation if necessary. Objects are structures with
 * a set number of fields, maps can contain any field. This comes handy for
 * modifier maps (abilities) or even enchant maps.
 */
public class MapComponentType<C extends StatComponent>
        extends ComponentType<MapModel<C>, MapComponent<C>> {

    /**
     * The component type that you can find inside the map.
     * This must be specified for MMOItems to parse tags containing
     * arrays of arbitrary types into component objects.
     */
    private ComponentType<?, C> subtype;

    public ComponentType<?, C> getSubtype() {
        return subtype;
    }

    @Override
    public void displayInEditor(LoreWrapper lore, MapModel<C> model) {

    }

    @Override
    public MapModel<C> fromConfig(@NotNull Object object) {
        return null;
    }

    @Nullable
    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        return null;
    }

    @NotNull
    @Override
    public MapComponent<C> fromJson(@NotNull JsonElement json) {
        return null;
    }

    @Nullable
    @Override
    public JsonElement toJson(@NotNull MapComponent<C> component) {
        return null;
    }

    @Override
    public MapComponent<C> generateEmptyComponent() {
        return null;
    }

    @Override
    public MapComponent<C> randomize(MapModel<C> model, MMOItemBuilder builder) {
        return null;
    }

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

        @NotNull
        public MapComponentType<C> build() {
            return (MapComponentType<C>) super.build();
        }
    }

    //endregion
}
