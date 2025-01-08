package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.PotionEffectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "consumables")
public class PotionEffects extends ItemStat<ArrayComponent<PotionEffectComponent>> {
    public PotionEffects() {
        super("POTION_EFFECT", null);

        setComponentType(ArrayComponentType.arrayOf(Effects.potionEffectComponentType())
                .icon(Material.POTION)
                .name("Potion Effects")
                .trimdesc("The effects given to the player when drinking the potion. This is a fully vanilla behaviour; changing the potion effects will result in a change of the apparent potion color. This option does not support effects applied to tipped arrows.")
                .build());

        // Saved in the item meta
        setItemMetaSaved(true);

        setCompatibleMaterials(Material.POTION, Material.SPLASH_POTION, Material.LINGERING_POTION);
    }

    @Nullable
    @Override
    public ArrayComponent<PotionEffectComponent> read(ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof PotionMeta)) return null;

        // Read all custom potion effects
        ArrayComponent<PotionEffectComponent> arrayComponent = new ArrayComponent<>();
        for (PotionEffect effect : ((PotionMeta) mmoitem.getNBT().getItem().getItemMeta()).getCustomEffects())
            arrayComponent.getComponents().add(new PotionEffectComponent(effect));

        return arrayComponent.getComponents().isEmpty() ? null : arrayComponent;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<PotionEffectComponent> component) {
        if (!builder.getItemStack().getType().name().contains("POTION")) return;

        for (PotionEffectComponent effect : component.getComponents())
            ((PotionMeta) builder.getMeta()).addCustomEffect(effect.toBukkit(), false);
    }
}
