package net.Indyuce.mmoitems.stat.component.builtin;


import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class MaterialComponent extends StatComponent implements Model<MaterialComponent> {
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

    public static class Type extends ComponentType<MaterialComponent, MaterialComponent> {

        @NotNull
        @Override
        public List<String> editionUiFormat(MaterialComponent data) {
            return Collections.singletonList(data.getMaterial().name());
        }

        private static final String INVALID_MATERIAL_MESSAGE = "Could not find material with ID '%s'";

        @Nullable
        @Override
        public Object fromInput(@NotNull String playerInput) {
            return MMOUtils.friendlyValueOf(Material::valueOf, playerInput, INVALID_MATERIAL_MESSAGE).name();
        }

        @Override
        public MaterialComponent fromJson(@NotNull JsonElement json) {
            return fromConfig(json.getAsString());
        }

        @Override
        public MaterialComponent fromConfig(@NotNull Object object) {
            return new MaterialComponent(MMOUtils.friendlyValueOf(Material::valueOf, object.toString(), INVALID_MATERIAL_MESSAGE));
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
