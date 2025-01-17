package net.Indyuce.mmoitems.api.block;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.api.util.MushroomState;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class CustomBlock {
    private final int id;
    private final MushroomState state;

    private final MMOItem mmoitem;

    @Nullable
    private final WorldGenTemplate template;
    private final int minExp, maxExp, requiredPower;
    private final boolean requirePowerToBreak;

    private static final Random RANDOM = new Random();

    public CustomBlock(MushroomState state, MMOItem mmoitem) {
        this.mmoitem = mmoitem;

        this.id = mmoitem.hasComponent(ItemStats.BLOCK_ID) ? mmoitem.getComponent(ItemStats.BLOCK_ID).getValue() : 0;
        this.state = state;

        // TODO unnecessary has/get's
        this.minExp = mmoitem.hasComponent(ItemStats.MIN_XP) ? mmoitem.getComponent(ItemStats.MIN_XP).getValue() : 0;
        this.maxExp = mmoitem.hasComponent(ItemStats.MAX_XP) ? mmoitem.getComponent(ItemStats.MAX_XP).getValue() : 0;
        this.requiredPower = mmoitem.hasComponent(ItemStats.REQUIRED_POWER) ? mmoitem.getComponent(ItemStats.REQUIRED_POWER).getValue() : 0;
        this.requirePowerToBreak = mmoitem.hasComponent(ItemStats.REQUIRE_POWER_TO_BREAK) && mmoitem.getComponent(ItemStats.REQUIRE_POWER_TO_BREAK).getValue();
        this.template = mmoitem.hasComponent(ItemStats.GEN_TEMPLATE) ? MMOItems.plugin.getWorldGen().getOrThrow(mmoitem.getComponent(ItemStats.GEN_TEMPLATE).getValue()) : null;
    }

    public int getId() {
        return id;
    }

    public MushroomState getState() {
        return state;
    }

    public boolean hasGenTemplate() {
        return template != null;
    }

    public WorldGenTemplate getGenTemplate() {
        return template;
    }

    public int getMinExpDrop() {
        return minExp;
    }

    public int getMaxExpDrop() {
        return maxExp;
    }

    public int rollExperience() {
        return Math.max(0, maxExp < minExp ? minExp : RANDOM.nextInt(maxExp - minExp + 1) + minExp);
    }

    public int getRequiredPower() {
        return requiredPower;
    }

    public ItemStack getItem() {
        return mmoitem.newBuilder().build();
    }

    public boolean requirePowerToBreak() {
        return requirePowerToBreak;
    }
}
