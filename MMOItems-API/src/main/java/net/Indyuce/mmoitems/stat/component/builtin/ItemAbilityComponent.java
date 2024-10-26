package net.Indyuce.mmoitems.stat.component.builtin;

import io.lumine.mythic.lib.util.annotation.NotUsed;
import net.Indyuce.mmoitems.skill.RegisteredSkill;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

@NotUsed
@Deprecated
public class ItemAbilityComponent extends ObjectComponent {
    private AbilityComponent ability;
    private Map<String, DoubleComponent> modifiers;

    /*
    public NewAbilityData(@NotNull JsonObject object) {
        super(MMOUtils.backwardsCompatibleTriggerType(object.get("CastMode").getAsString()));

        ability = MMOItems.plugin.getSkills().getSkill(object.get("Id").getAsString());

        JsonObject modifiers = object.getAsJsonObject("Modifiers");
        modifiers.entrySet().forEach(entry -> setModifier(entry.getKey(), entry.getValue().getAsDouble()));
    }

    public NewAbilityData(@NotNull ConfigurationSection config) {
        super(MMOUtils.backwardsCompatibleTriggerType(UtilityMethods.enumName(Objects.requireNonNull(config.getString("mode"), "Ability is missing mode"))));

        Validate.isTrue(config.contains("type"), "Ability is missing type");

        String abilityFormat = UtilityMethods.enumName(config.getString("type"));
        Validate.isTrue(MMOItems.plugin.getSkills().hasSkill(abilityFormat), "Could not find ability called '" + abilityFormat + "'");
        ability = MMOItems.plugin.getSkills().getSkill(abilityFormat);

        for (String key : config.getKeys(false))
            if (!key.equalsIgnoreCase("mode") && !key.equalsIgnoreCase("type") && ability.getHandler().getModifiers().contains(key))
                modifiers.put(key, config.getDouble(key));
    }

    public NewAbilityData(RegisteredSkill ability, TriggerType triggerType) {
        super(triggerType);

        this.ability = ability;
    }
    */

    @NotNull
    public RegisteredSkill getAbility() {
        return ability.getValue();
    }

    @NotNull
    public Set<String> getModifiers() {
        return modifiers.keySet();
    }

    public void forEachModifier(BiConsumer<String, DoubleComponent> action) {
        modifiers.forEach(action);
    }

    public void setModifier(String modifier, double value) {
        modifiers.put(modifier, new DoubleComponent(value));
    }

    public boolean hasModifier(String modifier) {
        return modifiers.containsKey(modifier);
    }

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {

    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        return null;
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {

    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return Arrays.asList("ability", "modifiers");
    }


    /*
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
    public SkillHandler getHandler() {
        return ability.getHandler();
    }

    @Override
    public double getParameter(String path) {
        return modifiers.getOrDefault(path, ability.getDefaultModifier(path));
    }


    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("Id", ability.getHandler().getId());
        object.addProperty("CastMode", getTrigger().name());

        JsonObject modifiers = new JsonObject();
        this.modifiers.keySet().forEach(modifier -> modifiers.addProperty(modifier, getParameter(modifier)));
        object.add("Modifiers", modifiers);

        return object;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AbilityDataImpl that = (AbilityDataImpl) o;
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

    @NotNull
    public static Type.Builder type() {
        return new Type().new Builder();
    }

    public static class Type extends ComponentType<ItemAbilityComponent> {

        @NotNull
        @Override
        public List<String> editionUiFormat(ItemAbilityComponent data) {
            List<String> format = new ArrayList<>(1 + data.getComponentKeys().size());
            format.add("Ability: " + data.getAbility().getName());
            data.forEachModifier((key, comp) -> format.add(key + ": " + comp.getValue()));
            return format;
        }

        public class Builder extends ComponentType<ItemAbilityComponent>.Builder {
            public Builder() {
                setActionLoreTagHint("ability");
            }

            public Type build() {
                return (Type) super.build();
            }
        }
    }*/
}