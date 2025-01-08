package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Projectile Particles are the particles fired in place of a projectile
 * for certain weapons including Lutes and Muskets [WIP]
 *
 * @author Kasprr
 * @see net.Indyuce.mmoitems.api.interaction.weapon.untargeted.Musket
 * @see net.Indyuce.mmoitems.api.interaction.weapon.untargeted.Lute
 * @deprecated Legacy hard-coded weapons including lutes and muskets are deprecated and marked for removal/replacement
 */
@Deprecated(forRemoval = true, since = "7.0")
@HasCategory(cat = "misc")
public class ProjectileParticles extends ItemStat<ObjectComponent> {
    public ProjectileParticles() {
        super("PROJECTILE_PARTICLES", Material.LIME_STAINED_GLASS, "Projectile Particles",
                new String[]{"The projectile particle that your weapon shoots"}, new String[]{"lute"});

        setComponentType(ObjectComponentType.init()
                .addField("Particle", StringComponentType.particleEnum()
                        .icon(Material.BLAZE_POWDER)
                        .name("Particle")
                        .trimDescription("Particle being spawned around the projectile")
                        .build())
                .addField("Red", NumberComponentType.integer()
                        .icon(Material.RED_WOOL)
                        .name("Red Color Value")
                        .trimDescription("The red value of the particle color, in the case that it is colorable.").build())
                .addField("Green", NumberComponentType.integer()
                        .icon(Material.GREEN_WOOL)
                        .name("Green Color Value")
                        .trimDescription("The green value of the particle color, in the case that it is colorable.").build())
                .addField("Blue", NumberComponentType.integer()
                        .icon(Material.BLUE_WOOL)
                        .name("Blue Color Value")
                        .trimDescription("The blue value of the particle color, in the case that it is colorable.").build())

                .icon(Material.LIME_STAINED_GLASS)
                .name("Projectile Particles")
                .trimDescription("Particles displayed around projectiles shot by this weapon.")
                .build());

        // TODO colored particle validation
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ObjectComponent component) {
        writeJsonToNbt(builder, component);
    }

    @Nullable
    @Override
    public ObjectComponent read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

/*
    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        String[] msg = message.replace(", ", " ").replace(",", " ").split(" ");
        Particle particle = Particle.valueOf(msg[0].toUpperCase().replace("-", "_").replace(" ", "_"));
        if (MMOUtils.isColorable(particle)) {
            Validate.isTrue(msg.length <= 4, "Too many arguments provided.");
            if (particle.equals(Particle.NOTE)) {
                Validate.isTrue(msg.length == 2, "You must provide a color for this particle.\n"
                        + MMOItems.plugin.getPrefix() + "NOTE particle colors only take a single value between 1 and 24.\n"
                        + MMOItems.plugin.getPrefix() + ChatColor.AQUA + "Format: {Particle} {Color}");
                int red = Math.min(24, Math.max(1, Integer.parseInt(msg[1])));
                inv.getEditedSection().set("projectile-particles.particle", particle.name());
                inv.getEditedSection().set("projectile-particles.color.red", red);
                inv.getEditedSection().set("projectile-particles.color.green", 0);
                inv.getEditedSection().set("projectile-particles.color.blue", 0);
                inv.registerTemplateEdition();
                inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Particle successfully set to "
                        + UtilityMethods.caseOnWords(particle.name().toLowerCase().replace("_", " ")) + " with color " + red);
            } else {
                Validate.isTrue(msg.length == 4, "You must provide a color for this particle.\n"
                        + MMOItems.plugin.getPrefix() + ChatColor.AQUA + "Format: {Particle} {R G B}");
                int red = msg[1] != null ? Math.min(255, Math.max(0, Integer.parseInt(msg[1]))) : 0;
                int green = msg[2] != null ? Math.min(255, Math.max(0, Integer.parseInt(msg[2]))) : 0;
                int blue = msg[3] != null ? Math.min(255, Math.max(0, Integer.parseInt(msg[3]))) : 0;
                inv.getEditedSection().set("projectile-particles.particle", particle.name());
                inv.getEditedSection().set("projectile-particles.color.red", red);
                inv.getEditedSection().set("projectile-particles.color.green", green);
                inv.getEditedSection().set("projectile-particles.color.blue", blue);
                inv.registerTemplateEdition();
                inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Particle successfully set to "
                        + UtilityMethods.caseOnWords(particle.name().toLowerCase().replace("_", " ")) + " with RGB color " + red + " " + green + " " + blue);
            }
        } else {
            Validate.isTrue(msg.length == 1, "That particle cannot be assigned a color");
            inv.getEditedSection().set("projectile-particles.particle", particle.name());
            inv.getEditedSection().set("projectile-particles.color.red", 0);
            inv.getEditedSection().set("projectile-particles.color.green", 0);
            inv.getEditedSection().set("projectile-particles.color.blue", 0);
            inv.registerTemplateEdition();
            inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Particle successfully set to "
                    + UtilityMethods.caseOnWords(particle.name().toLowerCase().replace("_", " ")));
        }
    }
    */
}
