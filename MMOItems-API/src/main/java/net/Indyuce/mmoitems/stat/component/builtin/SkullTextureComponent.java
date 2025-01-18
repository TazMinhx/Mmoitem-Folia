package net.Indyuce.mmoitems.stat.component.builtin;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.apache.commons.lang.Validate;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class SkullTextureComponent extends SimpleComponent<Object> implements Model<SkullTextureComponent> {
    public SkullTextureComponent(Object profile) {
        super(profile);
    }

    public static class Type extends ComponentType<SkullTextureComponent, SkullTextureComponent> {

        @Override
        public void displayInEditor(LoreWrapper lore, SkullTextureComponent model) {
            lore.append("Texture Provided");
        }

        @Override
        public SkullTextureComponent fromConfig(@NotNull Object object) {
            Validate.isTrue(object instanceof ConfigurationSection, "Must specify a config section");
            ConfigurationSection config = (ConfigurationSection) object;

            final String value = Objects.requireNonNull(config.getString("value"), "Could not find skull texture value");
            final String uuid = Objects.requireNonNull(config.getString("uuid"), "Could not find skull texture UUID: re-enter your skull texture value and one will be selected randomly.");

            final Object profile = MythicLib.plugin.getVersion().getWrapper().newProfile(UUID.fromString(uuid), value);
            return new SkullTextureComponent(profile);
        }

        @NotNull
        @Override
        public SkullTextureComponent fromJson(@NotNull JsonElement json) {
            JsonObject obj = json.getAsJsonObject();

            String value = obj.get("Value").getAsString();
            UUID uuid = UUID.fromString(obj.get("UUID").getAsString());

            Object profile = MythicLib.plugin.getVersion().getWrapper().newProfile(uuid, value);
            return new SkullTextureComponent(profile);
        }

        @Nullable
        @Override
        public Object inputToConfig(@NotNull String playerInput) {
            Map<String, Object> map = new HashMap<>();
            map.put("value", playerInput);
            map.put("uuid", UUID.randomUUID());
            return map;
        }

        @Override
        public JsonElement toJson(@NotNull SkullTextureComponent component) {
            if (component.getValue() == null) return null;

            // we just need a reciprocal of versionWrapper#newProfile to extract important data
            // for now, this stat is not mergeable so its not a concern.
            throw new RuntimeException("skull texture does not support stat history");
        }

        @Override
        public SkullTextureComponent generateEmptyComponent() {
            return new SkullTextureComponent(null);
        }

        @Override
        public SkullTextureComponent randomize(SkullTextureComponent model, MMOItemBuilder builder) {
            return model;
        }

        @Override
        public void mergeComponents(@NotNull SkullTextureComponent base, @NotNull SkullTextureComponent extra) {
            // Simple replace if not null
            if (extra.getValue() != null) base.setValue(extra.getValue());
        }

        public static Builder init() {
            return new Type().new Builder();
        }

        public class Builder extends ComponentType<SkullTextureComponent, SkullTextureComponent>.Builder {
            public Builder() {
                actionLoreTags("Left click to input a skull texture.", "Right click to remove.");
                terminal(true);
                inputable(true);
            }

            public Type build() {
                return (Type) super.build();
            }
        }
    }
}
