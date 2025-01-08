package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.api.interaction.weapon.untargeted.lute.*;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * @deprecated To be removed
 */
@Deprecated
@HasCategory(cat = "abilities")
public class LuteAttackEffectStat extends StringStat implements GemStoneStat {
    public LuteAttackEffectStat() {
        super("LUTE_ATTACK_EFFECT", Material.DIAMOND_HORSE_ARMOR, "Lute Attack Effect",
                "Changes how your lute behaves when right clicked. Command 'mi list lute' displays all available lute attack effects.",
                new String[]{"lute"});
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {
        LuteAttackEffect effect = LuteAttackEffect.valueOf(component.getValue().toUpperCase().replace(" ", "_").replace("-", "_"));
        builder.addItemTag(new ItemTag("MMOITEMS_LUTE_ATTACK_EFFECT", effect.name()));
        builder.getLore().insert(getPath(), effect.getName());
    }

    public enum LuteAttackEffect {
        WAVE(new WaveLuteAttack()),
        CIRCULAR(new CircularLuteAttack()),
        SIMPLE(new SimpleLuteAttack()),
        BRUTE(new BruteLuteAttack()),
        SLASH((new SlashLuteAttack()));

        private final LuteAttackHandler handler;

        @NotNull
        private String name = UtilityMethods.caseOnWords(name().toLowerCase().replace("_", " "));

        LuteAttackEffect(LuteAttackHandler handler) {
            this.handler = handler;
        }

        public LuteAttackHandler getAttack() {
            return handler;
        }

        @Deprecated
        public String getDefaultName() {
            return name().charAt(0) + name().substring(1).toLowerCase();
        }

        public String getName() {
            return name;
        }

        public void setName(@NotNull String str) {
            this.name = Objects.requireNonNull(str);
        }

        public static LuteAttackEffect get(NBTItem item) {
            try {
                return LuteAttackEffect.valueOf(item.getString("MMOITEMS_LUTE_ATTACK_EFFECT"));
            } catch (IllegalArgumentException exception) {
                return null;
            }
        }
    }
}
