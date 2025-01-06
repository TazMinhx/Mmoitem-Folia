package net.Indyuce.mmoitems.stat.component.builtin;


import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonPrimitive;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.Jsonable;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

// TODO abstraction for simple components?
public class MaterialComponent extends StatComponent implements Model<MaterialComponent>, Jsonable<ComponentType<?, ?>> {
    private Material mat;

    public MaterialComponent(@Nullable Material mat) {
        this.mat = mat;
    }

    public Material getMaterial() {
        return mat;
    }

    @Override
    public MaterialComponent randomizeComponent(MMOItemBuilder builder) {
        return this;
    }

    /*
    @Override
    public void merge(MaterialComponent component) {
        value += component.value;
    }
 */

    @Nullable
    @Override
    public JsonElement toJson(@NotNull ComponentType<?, ?> componentType) {
        return mat == null ? null : new JsonPrimitive(mat.name());
    }

    public static class Type extends ComponentType<MaterialComponent, MaterialComponent> {

        @Override
        public void editionUiFormat(LoreWrapper lore, MaterialComponent model) {
            lore.append(model.getMaterial().name());
        }

        private static final String INVALID_MATERIAL_MESSAGE = "Could not find material with ID '%s'";

        @Nullable
        @Override
        public Object inputToConfig(@NotNull String playerInput) {
            return MMOUtils.parse(Material::valueOf, UtilityMethods.enumName(playerInput), INVALID_MATERIAL_MESSAGE).name();
        }

        @Override
        public MaterialComponent fromJson(@NotNull JsonElement json) {
            return fromConfig(json.getAsString());
        }

        @Override
        public MaterialComponent fromConfig(@NotNull Object object) {
            return new MaterialComponent(MMOUtils.parse(Material::valueOf, UtilityMethods.enumName(object.toString()), INVALID_MATERIAL_MESSAGE));
        }

        @NotNull
        public static Builder init() {
            return new Type().new Builder();
        }

        public class Builder extends ComponentType<MaterialComponent, MaterialComponent>.Builder {
            public Builder() {
                setActionLoreTags("Left click to edit the material.", "Right click to reset to default.");
                setTerminal(true);
            }

            public Type build() {
                return (Type) super.build();
            }
        }
    }
}
