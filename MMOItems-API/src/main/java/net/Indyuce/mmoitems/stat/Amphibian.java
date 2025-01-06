package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import io.lumine.mythic.lib.api.util.ui.SilentNumbers;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
import net.Indyuce.mmoitems.util.HintedString;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * @author Gunging
 */
@HasCategory(cat = "requirement")
public class Amphibian extends StringStat implements ItemRestriction, GemStoneStat {
    public static final HintedString
            NORMAL = new HintedString("NORMAL", "No liquids dependency"),
            DRY = new HintedString("DRY", "The item does not work if the player is touching a liquid block."),
            WET = new HintedString("WET", "The only works if the player is touching water (rain does not count)."),
            DAMP = new HintedString("DAMP", "The only works if the player is completely submerged in water."),
            LAVA = new HintedString("LAVA", "The only works if the player is touching lava."),
            MOLTEN = new HintedString("MOLTEN", "The only works if the player is completely submerged in lava."),
            LIQUID = new HintedString("LIQUID", "The only works if the player is touching any liquid."),
            SUBMERGED = new HintedString("SUBMERGED", "The only works if the player is completely submerged in any liquid.");

    public Amphibian() {
        super("AMPHIBIAN", new String[]{"!block", "all"});

        setComponentType(StringComponentType.withChoices(NORMAL, DRY, WET, DAMP, LAVA, MOLTEN, LIQUID, SUBMERGED)
                .setIcon(Material.WATER_BUCKET)
                .setName("Amphibian Mode")
                .trimLore("May this item only be used in specific environments regarding liquids?")
                .build());
    }

    @NotNull
    @Override
    public StringData getClearStatData() {
        return new StringData(NORMAL.getId());
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {

        // bruh
        if (!item.hasTag(getNBTPath())) {
            return true;
        }

        // Find the relevant tags
        ArrayList<ItemTag> relevantTags = new ArrayList<>();
        if (item.hasTag(getNBTPath())) {
            relevantTags.add(ItemTag.getTagAtPath(getNBTPath(), item, SupportedNBTTagValues.STRING));
        }

        // Generate data
        String data = getLoadedNBT(relevantTags).toString();

        // Well...
        if (data != null) {
            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a77 Checking Amphibian: \u00a7f" + item.getType() + " \u00a7b" + data.toString());

            // Switch
            switch (data) {
                case "NORMAL":
                default:
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a>\u00a77 Normal \u00a7aSucceed");
                    return true;
                case "DRY":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (b.isLiquid()) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                            return false;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                    return true;
                case "WET":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (b.getType().equals(Material.WATER)) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                            return true;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                    return false;
                case "DAMP":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (!b.getType().equals(Material.WATER)) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                            return false;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                    return true;
                case "LAVA":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (b.getType().equals(Material.LAVA)) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                            return true;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                    return false;
                case "MOLTEN":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (!b.getType().equals(Material.LAVA)) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                            return false;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                    return true;
                case "LIQUID":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (b.isLiquid()) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                            return true;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                    return false;
                case "SUBMERGED":
                    for (Block b : blocksTouchedByPlayer(player.getPlayer())) {
                        //BKK//MMOItems. Log(" \u00a77>\u00a77>\u00a73>\u00a77 Examining \u00a7f" + b.getType().toString());
                        if (!b.isLiquid()) {
                            //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7cFail");
                            return false;
                        }
                    }
                    //BKK//MMOItems. Log(" \u00a7a>\u00a73>\u00a7a> \u00a7aSucceed");
                    return true;
            }
        }
        return true;
    }

    @Override
    public boolean isDynamic() {
        return true;
    }

    // Yes
    ArrayList<Block> blocksTouchedByPlayer(@NotNull Player p) {

        // Get Bounding Box
        BoundingBox box = p.getBoundingBox();

        // Ret
        ArrayList<Block> ret = new ArrayList<>();

        // Perform Summation
        for (double dx = box.getMinX(); dx <= box.getMaxX(); dx += Math.min(1, Math.max(box.getWidthX() - (dx - box.getMinX()), 0.001))) {
            for (double dy = box.getMinY(); dy <= box.getMaxY(); dy += Math.min(1, Math.max(box.getHeight() - (dy - box.getMinY()), 0.001))) {
                for (double dz = box.getMinZ(); dz <= box.getMaxZ(); dz += Math.min(1, Math.max(box.getWidthZ() - (dz - box.getMinZ()), 0.001))) {

                    // Exclusion
                    int dxI = SilentNumbers.floor(dx);
                    int dyI = SilentNumbers.floor(dy);
                    int dzI = SilentNumbers.floor(dz);

                    //BKK//MMOItems. Log("  \u00a77at \u00a76" + dxI + " " + dyI + " " + dzI + "\u00a78 (" + dx + " " + dy + " " + dz + ")");

                    // Get block
                    Block bkk = p.getLocation().getWorld().getBlockAt(dxI, dyI, dzI);

                    // Contained already?
                    if (!ret.contains(bkk)) {
                        //BKK//MMOItems. Log("  \u00a7a  > \u00a77Added");

                        // Get block at
                        ret.add(bkk);
                    }
                }
            }
        }

        //BKK//MMOItems. Log("Tot: \u00a7e" + ret.size() + "\u00a77 blocks.");
        return ret;
    }
}
