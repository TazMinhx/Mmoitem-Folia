package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.util.AltChar;
import io.lumine.mythic.lib.version.VParticle;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.data.ArrowParticlesData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

@HasCategory(cat = "misc")
public class ArrowParticles extends ItemStat<ObjectComponent> {
    public ArrowParticles() {
        super("ARROW_PARTICLES", Material.SPECTRAL_ARROW, "Arrow Particles",
                new String[]{"Particles that display around the arrows your bow fires."}, new String[]{"bow", "crossbow"});

        // {particle, amount, offset, color{red, green blue}, speed}
    }

    @Override
    public ArrowParticlesData whenInitialized(Object object) {
        Validate.isTrue(object instanceof ConfigurationSection, "Must specify a valid config section");
        ConfigurationSection config = (ConfigurationSection) object;

        Validate.isTrue(config.contains("particle"), "Could not find arrow particle");

        Particle particle = Particle.valueOf(config.getString("particle").toUpperCase().replace("-", "_").replace(" ", "_"));
        int amount = config.getInt("amount");
        double offset = config.getDouble("offset");

        return MMOUtils.isColorable(particle)
                ? new ArrowParticlesData(particle, amount, offset, config.getInt("color.red"), config.getInt("color.green"),
                config.getInt("color.blue"))
                : new ArrowParticlesData(particle, amount, offset, config.getDouble("speed"));
    }

    @Nullable
    @Override
    public StatComponent read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull ArrowParticlesData data) {
        item.addItemTag(getAppliedNBT(data));
    }

    // Particle
    // Amount
    // Offset
    // Color{Red, Green, Blue} or Speed

    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        String edited = (String) info[0];

        if (edited.equals("color")) {
            String[] split = message.split(" ");
            int red = Integer.parseInt(split[0]), green = Integer.parseInt(split[1]), blue = Integer.parseInt(split[2]);
            inv.getEditedSection().set("arrow-particles.color.red", red);
            inv.getEditedSection().set("arrow-particles.color.green", green);
            inv.getEditedSection().set("arrow-particles.color.blue", blue);
            inv.registerTemplateEdition();
            inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Particle color successfully set to "
                    + ChatColor.translateAlternateColorCodes('&', "&c&l" + red + "&7 - &a&l" + green + "&7 - &9&l" + blue));
            return;
        }

        if (edited.equals("particle")) {
            Particle particle = Particle.valueOf(message.toUpperCase().replace("-", "_").replace(" ", "_"));
            inv.getEditedSection().set("arrow-particles.particle", particle.name());
            inv.registerTemplateEdition();
            inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Particle successfully set to " + ChatColor.GOLD
                    + UtilityMethods.caseOnWords(particle.name().toLowerCase().replace("_", " ")) + ChatColor.GRAY + ".");
            return;
        }

        if (edited.equals("amount")) {
            int value = Integer.parseInt(message);
            inv.getEditedSection().set("arrow-particles.amount", value);
            inv.registerTemplateEdition();
            inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + ChatColor.GOLD + "Amount" + ChatColor.GRAY + " set to " + ChatColor.GOLD + value
                    + ChatColor.GRAY + ".");
            return;
        }

        // offset & speed
        double value = MMOUtils.parseDouble(message);
        inv.getEditedSection().set("arrow-particles." + edited, value);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + ChatColor.GOLD + UtilityMethods.caseOnWords(edited.replace("-", " ")) + ChatColor.GRAY
                + " set to " + ChatColor.GOLD + value + ChatColor.GRAY + ".");
    }

    public void whenDisplayed(List<String> lore, Optional<ArrowParticlesData> statData) {
        if (statData.isPresent()) {
            ArrowParticlesData cast = statData.get();
            lore.add(ChatColor.GRAY + "Current Value:");

            lore.add(ChatColor.GRAY + "* Particle: " + ChatColor.GOLD
                    + UtilityMethods.caseOnWords(cast.getParticle().name().replace("_", " ").toLowerCase()));
            lore.add(ChatColor.GRAY + "* Amount: " + ChatColor.WHITE + cast.getAmount());
            lore.add(ChatColor.GRAY + "* Offset: " + ChatColor.WHITE + cast.getOffset());
            lore.add("");

            if (MMOUtils.isColorable(cast.getParticle()))
                lore.add(ChatColor.translateAlternateColorCodes('&',
                        "&7* Color: &c&l" + cast.getRed() + "&7 - &a&l" + cast.getGreen() + "&7 - &9&l" + cast.getBlue()));
            else
                lore.add(ChatColor.GRAY + "* Speed: " + ChatColor.WHITE + cast.getSpeed());
        } else
            lore.add(ChatColor.GRAY + "Current Value: " + ChatColor.RED + "None");

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Click to edit.");
    }

    @NotNull
    @Override
    public ArrowParticlesData getClearStatData() {
        return new ArrowParticlesData(VParticle.LARGE_EXPLOSION.get(), 1, 0, 1);
    }
}
