package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.MythicLib;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.SkullTextureComponent;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "item")
public class SkullTextureStat extends ItemStat<SkullTextureComponent> {
    public SkullTextureStat() {
        super("SKULL_TEXTURE", null);

        setComponentType(SkullTextureComponent.Type.init()
                .icon(Material.PLAYER_HEAD)
                .name("Skull Texture")
                .trimDescription("Skull texture &nvalues &7can be found online on head databases. 1.20+ can also provide the texture URL directly, starting with `https://`")
                .build());

        setCompatibleMaterials(Material.PLAYER_HEAD);

        // Skull texture is saved in the item meta
        setItemMetaSaved(true);
    }

    @Nullable
    @Override
    public SkullTextureComponent read(ReadMMOItem mmoitem) {

        // TODO Better exception handling
        try {
            final ItemMeta meta = mmoitem.getNBT().getItem().getItemMeta();
            Validate.isTrue(meta instanceof SkullMeta, "Item is not a skull");
            final Object profile = MythicLib.plugin.getVersion().getWrapper().getProfile((SkullMeta) meta);
            return new SkullTextureComponent(profile);

        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull SkullTextureComponent component) {
        if (builder.getItemStack().getType() != Material.PLAYER_HEAD) return;
        if (component.getValue() == null) return;

        MythicLib.plugin.getVersion().getWrapper().setProfile((SkullMeta) builder.getMeta(), component.getValue());
    }
}
