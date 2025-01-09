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
 * @see net.Indyuce.mmoitems.api.interaction.projectile.ArrowParticles
 */
@HasCategory(cat = "misc")
public class ArrowParticles extends ItemStat<ObjectComponent> {
    public ArrowParticles() {
        super("ARROW_PARTICLES", new String[]{"bow", "crossbow"});

        // Could have used a Color component, but we can't for backwards compatibility
        // TODO change component to match syntax, hardcore ArrowParticleComponent and make other syntax valid too

        // TODO syntax adapter, color.red, color.green, color.blue. rest is fine

        setComponentType(ObjectComponentType.init()

                .addField("Particle", StringComponentType.particleEnum().build())
                .addField("Amount", NumberComponentType.integer()
                        .icon(Material.CHEST)
                        .name("Amount")
                        .trimdesc("How many particles to spawn around the arrow. When spawning multiple particles, make sure the offset")
                        .build())
                .addField("Offset", NumberComponentType.decimal()
                        .icon(Material.NAME_TAG)
                        .name("Offset")
                        .trimdesc("")
                        .build())
                .addField("Speed", NumberComponentType.decimal()
                        .icon(Material.LIGHT_GRAY_DYE)
                        .name("Speed")
                        .trimdesc("How much particles will fly away from their initial spawn location. Set to 0 to have the particles stationary. You should first try a low value like 0.05-0.1.")
                        .build())

                // Color value Components
                .addField("Red", NumberComponentType.integer()
                        .icon(Material.RED_WOOL)
                        .name("Red Color Value")
                        .trimdesc("The red value of the particle color, in the case that it is colorable.").build())
                .addField("Green", NumberComponentType.integer()
                        .icon(Material.GREEN_WOOL)
                        .name("Green Color Value")
                        .trimdesc("The green value of the particle color, in the case that it is colorable.").build())
                .addField("Blue", NumberComponentType.integer()
                        .icon(Material.BLUE_WOOL)
                        .name("Blue Color Value")
                        .trimdesc("The blue value of the particle color, in the case that it is colorable.").build())

                .icon(Material.SPECTRAL_ARROW)
                .name("Arrow Particles")
                .trimdesc("Particles that display around the arrows your bow or crossbow shoots.")
                .build());

        setDisplayInLore(false);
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
}
