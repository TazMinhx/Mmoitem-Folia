package net.Indyuce.mmoitems.util;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.player.cooldown.CooldownInfo;
import io.lumine.mythic.lib.skill.Skill;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.trigger.TriggerType;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.skill.RegisteredSkill;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class PlayerAbility extends Skill {
    private final RegisteredSkill ability;
    @NotNull
    private final Map<String, Double> modifiers = new HashMap<>();

    public PlayerAbility(RegisteredSkill ability, TriggerType triggerType) {
        super(triggerType);

        this.ability = ability;
    }

    @Deprecated
    public PlayerAbility(ConfigurationSection config) {
        super(MMOUtils.backwardsCompatibleTriggerType(UtilityMethods.enumName(Objects.requireNonNull(config.getString("mode"), "Ability is missing mode"))));

        Validate.isTrue(config.contains("type"), "Ability is missing type");

        String abilityFormat = UtilityMethods.enumName(config.getString("type"));
        Validate.isTrue(MMOItems.plugin.getSkills().hasSkill(abilityFormat), "Could not find ability called '" + abilityFormat + "'");
        ability = MMOItems.plugin.getSkills().getSkill(abilityFormat);

        for (String key : config.getKeys(false))
            if (!key.equalsIgnoreCase("mode") && !key.equalsIgnoreCase("type") && ability.getHandler().getModifiers().contains(key))
                modifiers.put(key, config.getDouble(key));
    }

    @NotNull
    public RegisteredSkill getAbility() {
        return ability;
    }

    @NotNull
    public Set<String> getModifiers() {
        return modifiers.keySet();
    }

    public void setModifier(String path, double value) {
        // Validate.isTrue(getHandler().getModifiers().contains(path), "Could not find modifier called '" + path + "'");
        modifiers.put(path, value);
    }

    public boolean hasModifier(String path) {
        return modifiers.containsKey(path);
    }

    @Override
    public boolean getResult(SkillMetadata meta) {

        PlayerData playerData = PlayerData.get(meta.getCaster().getPlayer());
        RPGPlayer rpgPlayer = playerData.getRPG();
        Player player = meta.getCaster().getPlayer();

        // Check for cooldown
        if (meta.getCaster().getData().getCooldownMap().isOnCooldown(this)) {
            CooldownInfo info = playerData.getMMOPlayerData().getCooldownMap().getInfo(this);
            if (!getTrigger().isSilent()) {
                StringBuilder progressBar = new StringBuilder(ChatColor.YELLOW + "");
                double progress = (double) (info.getInitialCooldown() - info.getRemaining()) / info.getInitialCooldown() * 10;
                String barChar = MMOItems.plugin.getConfig().getString("cooldown-progress-bar-char");
                for (int j = 0; j < 10; j++)
                    progressBar.append(progress >= j ? ChatColor.GREEN : ChatColor.WHITE).append(barChar);
                Message.SPELL_ON_COOLDOWN.format(ChatColor.RED, "#left#", MythicLib.plugin.getMMOConfig().decimal.format(info.getRemaining() / 1000d), "#progress#", progressBar.toString(), "#s#", (info.getRemaining() > 1999 ? "s" : "")).send(player);
            }
            return false;
        }

        // Check for permission
        if (MMOItems.plugin.getConfig().getBoolean("permissions.abilities") && !player.hasPermission("mmoitems.ability." + getHandler().getLowerCaseId()) && !player.hasPermission("mmoitems.bypass.ability"))
            return false;

        // Check for mana cost
        if (hasModifier("mana") && rpgPlayer.getMana() < meta.getParameter("mana")) {
            Message.NOT_ENOUGH_MANA.format(ChatColor.RED).send(player);
            return false;
        }

        // Check for stamina cost
        if (hasModifier("stamina") && rpgPlayer.getStamina() < meta.getParameter("stamina")) {
            Message.NOT_ENOUGH_STAMINA.format(ChatColor.RED).send(player);
            return false;
        }

        return true;
    }

    @Override
    public void whenCast(SkillMetadata meta) {
        PlayerData playerData = PlayerData.get(meta.getCaster().getPlayer());
        RPGPlayer rpgPlayer = playerData.getRPG();

        // Apply mana cost
        if (hasModifier("mana")) rpgPlayer.giveMana(-meta.getParameter("mana"));

        // Apply stamina cost
        if (hasModifier("stamina")) rpgPlayer.giveStamina(-meta.getParameter("stamina"));

        // Apply cooldown
        double cooldown = meta.getParameter("cooldown") * (1 - Math.min(.8, meta.getCaster().getStat("COOLDOWN_REDUCTION") / 100));
        if (cooldown > 0) meta.getCaster().getData().getCooldownMap().applyCooldown(this, cooldown);
    }

    @Override
    public SkillHandler<?> getHandler() {
        return ability.getHandler();
    }

    @Override
    public double getParameter(String path) {
        return modifiers.getOrDefault(path, ability.getDefaultModifier(path));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerAbility that = (PlayerAbility) o;
        return ability.equals(that.ability) && getTrigger().equals(that.getTrigger()) && modifiers.equals(that.modifiers);
    }

    @Override
    public String toString() {
        return "AbilityData{" +
                "ability=" + ability +
                ", modifiers=" + modifiers +
                '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(ability, modifiers);
    }
}
