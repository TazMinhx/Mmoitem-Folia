package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.CustomSound;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.util.SoundReader;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.stat.yaml.SyntaxAdapter;
import org.apache.commons.lang.Validate;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;

/**
 * The only not directly mapped stat.
 */
@HasCategory(cat = "sounds")
public class SoundStat extends ItemStat<ObjectComponent> {
    private final String pathSound, pathVolume, pathPitch;

    public SoundStat(CustomSound sound) {
        super(String.format("MMOITEMS_SOUND_%s", sound.name()), null);

        pathSound = getNBTPath();
        pathVolume = getNBTPath() + "_VOL";
        pathPitch = getNBTPath() + "_PIT";

        setComponentType(ObjectComponentType.init()
                .addField("Sound", StringComponentType.init().build())
                .addField("Volume", NumberComponentType.decimal().build())
                .addField("Pitch", NumberComponentType.decimal().build())
                .stringSeparatedStringFormat(" ", false)

                .icon(Material.NOTE_BLOCK)
                .name(String.format("%s Sound", sound.getName()))
                .inputable(true)
                .trimdesc(sound.getLore())
                .build());

        setDisplayInLore(false);
        registerAlternateYAMLSyntax(LEGACY_SYNTAX);
    }

    private static final SyntaxAdapter LEGACY_SYNTAX = new SyntaxAdapter("sounds", (template, object) -> {
        MMOItems.plugin.getLogger().log(Level.INFO, "got: " + object.toString());
        Validate.isTrue(object instanceof ConfigurationSection, "Expecting a config section");
        ConfigurationSection config = (ConfigurationSection) object;

        for (CustomSound sound : CustomSound.values()) {
            String path = sound.name().replace("_", "-").toLowerCase();
            Object configObject = config.get(path);
            if (configObject == null) continue;

            String statId = String.format("MMOITEMS_SOUND_%s", sound.name());
            ItemStat<ObjectComponent> soundStat = (ItemStat<ObjectComponent>) MMOItems.plugin.getStats().get(statId);
            Validate.notNull(soundStat, String.format("Could not find sound stat with ID '%s'", statId));
            template.getModels().put(soundStat, soundStat.getComponentType().fromConfig(configObject));
        }
    });

    @Nullable
    @Override
    @BackwardsCompatibility(version = "7.0")
    public ObjectComponent read(ReadMMOItem mmoitem) {

        String found = mmoitem.getNBT().getString(pathSound);
        if (found != null && !found.isEmpty()) {
            ObjectComponent comp = new ObjectComponentImpl();

            comp.set("Sound", new StringComponent(found));
            comp.set("Volume", new DoubleComponent(mmoitem.getNBT().getDouble(pathVolume)));
            comp.set("Pitch", new DoubleComponent(mmoitem.getNBT().getDouble(pathPitch)));

            return comp;
        }

        return readJsonFromNbt(mmoitem);
    }

    @Override
    @BackwardsCompatibility(version = "7.0")
    public void write(ItemStackBuilder builder, @NotNull ObjectComponent component) {
        builder.addItemTag(new ItemTag(pathSound, component.get("Sound")));
        builder.addItemTag(new ItemTag(pathVolume, component.get("Volume")));
        builder.addItemTag(new ItemTag(pathPitch, component.get("Pitch")));
    }

    public static void playSound(@Nullable ItemStack item, @NotNull CustomSound type, @NotNull Player player) {
        playSound(item, type, player.getLocation(), null);
    }

    public static void playSound(@Nullable ItemStack item, @NotNull CustomSound type, @NotNull Player player, @Nullable Sound defaultSound) {
        playSound(item, type, player.getLocation(), defaultSound);
    }

    public static void playSound(@Nullable ItemStack item, @NotNull CustomSound type, @NotNull Location loc) {
        playSound(item, type, loc, null);
    }

    public static void playSound(@Nullable ItemStack item, @NotNull CustomSound type, @NotNull Location loc, @Nullable Sound defaultSound) {
        if (item == null) return;

        final NBTItem nbt = NBTItem.get(item);
        final String soundName = nbt.getString("MMOITEMS_SOUND_" + type.name());
        if (soundName == null || soundName.isEmpty()) {
            if (defaultSound != null) loc.getWorld().playSound(loc, defaultSound, 1, 1);
            return;
        }

        final SoundReader sound = new SoundReader(soundName, defaultSound);
        sound.play(loc, (float) nbt.getDouble("MMOITEMS_SOUND_" + type.name() + "_VOL"), (float) nbt.getDouble("MMOITEMS_SOUND_" + type.name() + "_PIT"));
    }
}
