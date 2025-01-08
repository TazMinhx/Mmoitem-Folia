package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.util.Lazy;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.particle.api.ParticleType;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.HintedString;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@HasCategory(cat = "misc")
public class ItemParticles extends ItemStat<ObjectComponent> {
    public ItemParticles() {
        super("ITEM_PARTICLES", new String[]{"all", "!block"});

        setComponentType(ObjectComponentType.init()
                .addField("Particle", StringComponentType.particleEnum()
                        .icon(Material.REDSTONE)
                        .name("Particle")
                        .trimDescription("The particle spawned. Examples: FLAME, SMOKE...")
                        .build())
                .addField("Type", StringComponentType.fromEnum(ParticleType::valueOf, PARTICLE_TYPE_NAMES)
                        .icon(Material.COMMAND_BLOCK)
                        .name("Particle Type")
                        .trimDescription("Not the particle spawned, but the shape of the effect.")
                        .build())
                .addField("Color", ObjectComponentType.color()
                        .icon(Material.RED_WOOL)
                        .name("Color")
                        .trimDescription("When using a colorable particle like REDSTONE, you also need to specify a particle color.")
                        .build())
                .addField("Modifiers", ObjectComponentType.init().build())

                .icon(Material.PINK_STAINED_GLASS)
                .name("Item Particle Effect")
                .trimDescription("The particles displayed when holding or wearing your item. MMOItems has a predefined set of hard-coded particle effects for your items. If you want something more configurable, you can always recreate custom item particles effects using an ability on timer.")
                .build());

        setDisplayInLore(false);

        // TODO keys: type, color{red,green,blue}, particle, <any other value wrt the type>
        // TODO syntax adapting for the modifiers
        // TODO add modifiers once MapComponent exists
    }

    private static final Lazy<List<HintedString>> PARTICLE_TYPE_NAMES = Lazy.of(() -> Arrays.stream(ParticleType.values()).map(tt -> new HintedString(tt.name())).collect(Collectors.toList()));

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
