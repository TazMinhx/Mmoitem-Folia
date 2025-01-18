package net.Indyuce.mmoitems.stat.component.builtin;


import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonPrimitive;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MaterialComponent extends StatComponent implements Model<MaterialComponent> {
    private Material mat;

    public MaterialComponent() {
        // Empty
    }

    public MaterialComponent(@Nullable Material mat) {
        this.mat = mat;
    }

    public Material getMaterial() {
        return mat;
    }

    @Override
    public boolean isEmpty() {
        return mat == null;
    }

    @Override
    public MaterialComponent clone() {
        return new MaterialComponent(mat);
    }

    public static class Type extends ComponentType<MaterialComponent, MaterialComponent> {

        @Override
        public void displayInEditor(LoreWrapper lore, MaterialComponent model) {
            lore.append(model.getMaterial().name());
        }

        private static final String INVALID_MATERIAL_MESSAGE = "Could not find material with ID '%s'";

        @Nullable
        @Override
        public Object inputToConfig(@NotNull String playerInput) {
            return MMOUtils.parse(Material::valueOf, UtilityMethods.enumName(playerInput), INVALID_MATERIAL_MESSAGE).name();
        }

        @NotNull
        @Override
        public MaterialComponent fromJson(@NotNull JsonElement json) {
            return fromConfig(json.getAsString());
        }

        @Override
        public MaterialComponent fromConfig(@NotNull Object object) {
            return new MaterialComponent(MMOUtils.parse(Material::valueOf, UtilityMethods.enumName(object.toString()), INVALID_MATERIAL_MESSAGE));
        }

        @Override
        public JsonElement toJson(@NotNull MaterialComponent component) {
            return component.mat == null ? null : new JsonPrimitive(component.mat.name());
        }

        @Override
        public MaterialComponent generateEmptyComponent() {
            // Default material here.. Fully arbitrary
            return new MaterialComponent(Material.IRON_ORE);
        }

        @Override
        public MaterialComponent randomize(MaterialComponent model, MMOItemBuilder builder) {
            return model;
        }

        @Override
        public void mergeComponents(@NotNull MaterialComponent base, @NotNull MaterialComponent extra) {
            // Simple replace, if not null
            if (extra.mat != null) base.mat = extra.mat;
        }

        //region Build

        @NotNull
        public static Builder init() {
            return new Type().new Builder();
        }

        public class Builder extends ComponentType<MaterialComponent, MaterialComponent>.Builder {
            public Builder() {
                actionLoreTags("Left click to edit the material.", "Right click to reset to default.");
                terminal(true);
                inputable(true);
            }

            public Type build() {
                return (Type) super.build();
            }
        }

        //endregion
    }
}
