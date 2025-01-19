package net.Indyuce.mmoitems;

import io.lumine.mythic.lib.version.VMaterial;
import net.Indyuce.mmoitems.stat.*;
import net.Indyuce.mmoitems.stat.block.*;
import net.Indyuce.mmoitems.stat.component.builtin.*;
import net.Indyuce.mmoitems.stat.component.builtin.composite.*;
import net.Indyuce.mmoitems.stat.type.*;
import org.bukkit.Material;

/**
 * A central file for all hard-coded item stats and options.
 */
@SuppressWarnings("unused")
public class ItemStats {

    // Main Item Stats
    public static final DoubleStat REVISION_ID = new RevisionID();
    public static final ItemStat<MaterialComponent> MATERIAL = new MaterialStat();
    public static final ItemStat<SkullTextureComponent> SKULL_TEXTURE = new SkullTextureStat();
    public static final ItemStat<IntegerComponent> ITEM_DAMAGE = new ItemDamage();
    public static final ItemStat<IntegerComponent> CUSTOM_MODEL_DATA = new CustomModelData();
    public static final ItemStat<IntegerComponent> MAX_DURABILITY = new MaximumDurability();
    public static final ItemStat<IntegerComponent> MAX_ITEM_DAMAGE = new MaxItemDamage();
    public static final ItemStat<BooleanComponent> WILL_BREAK = new LostWhenBroken();
    public static final ItemStat<StringComponent> NAME = new DisplayName();
    public static final ItemStat<ArrayComponent<StringComponent>> LORE = new Lore();
    //TODO public static final ItemStat<ArrayComponent<StringComponent>> NBT_TAGS = new NBTTags();
    public static final ItemStat<IntegerComponent> MAX_STACK_SIZE = new MaxStackSize();
    public static final ItemStat<ArrayComponent<MaterialComponent>> CAN_BREAK = new CanBreak();
    public static final ItemStat<StringComponent> LORE_FORMAT = new LoreFormat();
    public static final ItemStat<StringComponent> TOOLTIP = new TooltipStat();

    // Block Specific Stats
    public static final ItemStat<IntegerComponent> BLOCK_ID = new BlockID();
    public static final ItemStat<IntegerComponent> REQUIRED_POWER = new RequiredPower();
    public static final ItemStat<BooleanComponent> REQUIRE_POWER_TO_BREAK = new RequirePowerToBreak();
    public static final ItemStat<IntegerComponent> MIN_XP = new MinXP();
    public static final ItemStat<IntegerComponent> MAX_XP = new MaxXP();
    public static final ItemStat<StringComponent> GEN_TEMPLATE = new GenTemplate();

    public static final ItemStat<StringComponent> DISPLAYED_TYPE = new DisplayedType();
    public static final Enchants ENCHANTS = new Enchants();
    public static final ItemStat<BooleanComponent> HIDE_ENCHANTS = new HideEnchants();
    public static final ItemStat<ArrayComponent<StringComponent>> PERMISSION = new Permission();
    public static final ItemStat<ObjectComponent> ITEM_PARTICLES = new ItemParticles();
    public static final ItemStat<ObjectComponent> ARROW_PARTICLES = new ArrowParticles();
    public static final ItemStat<ObjectComponent> PROJECTILE_PARTICLES = new ProjectileParticles();

    // Disable Interaction Stats
    public static final ItemStat DISABLE_INTERACTION = new DisableStat("INTERACTION", VMaterial.GRASS_BLOCK.get(), "Disable Interaction", "Disable any unwanted interaction: block placement, item use...", new String[]{"!block", "all"});
    public static final ItemStat DISABLE_CRAFTING = new DisableStat("CRAFTING", Material.CRAFTING_TABLE, "Disable Crafting", "Players can't use this item while crafting.", null);
    public static final ItemStat DISABLE_SMELTING = new DisableStat("SMELTING", Material.FURNACE, "Disable Smelting", "Players can't use this item in furnaces.", null);
    public static final ItemStat DISABLE_SMITHING = new DisableStat("SMITHING", Material.DAMAGED_ANVIL, "Disable Smithing", "Players can't smith this item in smithing tables.", null);
    public static final ItemStat DISABLE_ENCHANTING = new DisableStat("ENCHANTING", Material.ENCHANTING_TABLE, "Disable Enchanting", "Players can't enchant this item.", new String[]{"!block", "all"});
    public static final ItemStat DISABLE_REPAIRING = new DisableStat("REPAIRING", Material.ANVIL, "Disable Repairing", "Players can't use this item in anvils.", new String[]{"!block", "all"});
    public static final ItemStat DISABLE_ARROW_SHOOTING = new DisableStat("ARROW_SHOOTING", Material.ARROW, "Disable Arrow Shooting", "Players can't shoot this item using a bow.", null).setCompatibleMaterials(Material.ARROW);
    public static final ItemStat DISABLE_DROP = new DisableStat("DROPING", Material.LAVA_BUCKET, "Disable Item Dropping", "Disables the dropping of this item!", null);
    public static final ItemStat DISABLE_ARROW_CONSUMPTION = new DisableStat("ARROW_CONSUMPTION", Material.ARROW, "Disable Arrow Consumption", "Disable arrow requirement and consumption.", new String[]{"crossbow"});

    // Special item interactions/skills
    public static final ItemStat LEFT_CLICK_SCRIPT = new ActionLeftClick();
    public static final ItemStat RIGHT_CLICK_SCRIPT = new ActionRightClick();
    public static final ItemStat DISABLE_ATTACK_PASSIVE = new DisableStat("ATTACK_PASSIVE", Material.BARRIER, "Disable On-Hit Effect", "Disables on-hit effects granted by the item type.", new String[]{"weapon"});

    // RPG Stats
    public static final RequiredLevel REQUIRED_LEVEL = new RequiredLevel();
    public static final ItemStat<ArrayComponent<StringComponent>> REQUIRED_CLASS = new RequiredClass();
    public static final AttackDamage ATTACK_DAMAGE = new AttackDamage();
    public static final AttackSpeed ATTACK_SPEED = new AttackSpeed();
    public static final ItemStat<DoubleComponent> CRITICAL_STRIKE_CHANCE = new DoubleStat("CRITICAL_STRIKE_CHANCE", Material.NETHER_STAR, "Critical Strike Chance", "Critical Strikes deal more damage, in % chance.", new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> CRITICAL_STRIKE_POWER = new DoubleStat("CRITICAL_STRIKE_POWER", Material.NETHER_STAR, "Critical Strike Power", new String[]{"The extra damage weapon crits deals.", "(Stacks with default value)", "In %."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> SKILL_CRITICAL_STRIKE_CHANCE = new DoubleStat("SKILL_CRITICAL_STRIKE_CHANCE", Material.NETHER_STAR, "Skill Critical Strike Chance", new String[]{"Increases the chance of dealing skill crits (in %)."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> SKILL_CRITICAL_STRIKE_POWER = new DoubleStat("SKILL_CRITICAL_STRIKE_POWER", Material.NETHER_STAR, "Skill Critical Strike Power", new String[]{"Extra damage dealt (in %) by skill crits.", "(Stacks with default value)", "In %."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> BLOCK_POWER = new DoubleStat("BLOCK_POWER", Material.IRON_HELMET, "Block Power", new String[]{"The % of the damage your", "armor/shield can block.", "Default: 25%"}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> BLOCK_RATING = new DoubleStat("BLOCK_RATING", Material.IRON_HELMET, "Block Rating", new String[]{"The chance your piece of armor", "has to block any entity attack."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> BLOCK_COOLDOWN_REDUCTION = new DoubleStat("BLOCK_COOLDOWN_REDUCTION", Material.IRON_HELMET, "Block Cooldown Reduction", new String[]{"Reduces the blocking cooldown (%)."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> DODGE_RATING = new DoubleStat("DODGE_RATING", Material.FEATHER, "Dodge Rating", new String[]{"The chance to dodge an attack.", "Dodging completely negates", "the attack damage."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> DODGE_COOLDOWN_REDUCTION = new DoubleStat("DODGE_COOLDOWN_REDUCTION", Material.FEATHER, "Dodge Cooldown Reduction", new String[]{"Reduces the dodging cooldown (%)."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> PARRY_RATING = new DoubleStat("PARRY_RATING", Material.BUCKET, "Parry Rating", new String[]{"The chance to parry an attack.", "Parrying negates the damage", "and knocks the attacker back."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> PARRY_COOLDOWN_REDUCTION = new DoubleStat("PARRY_COOLDOWN_REDUCTION", Material.BUCKET, "Parry Cooldown Reduction", new String[]{"Reduces the parrying cooldown (%)."}, new String[]{"!miscellaneous", "!block", "all"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> COOLDOWN_REDUCTION = new DoubleStat("COOLDOWN_REDUCTION", Material.BOOK, "Cooldown Reduction", new String[]{"Reduces cooldowns of item and player skills (%)."}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> RANGE = new DoubleStat("RANGE", Material.STICK, "Range", new String[]{"The range of your item attacks."}, new String[]{"staff", "whip", "wand", "musket", "gem_stone"}).setCategory(StatCategories.RANGED_WEAPONS);
    public static final DoubleStat MANA_COST = new ManaCost();
    public static final ItemStat<DoubleComponent> STAMINA_COST = new DoubleStat("STAMINA_COST", Material.LIGHT_GRAY_DYE, "Stamina Cost", new String[]{"Stamina spent by your weapon to be used."}, new String[]{"weapon"}).setCategory(StatCategories.USE_COST);
    public static final ItemStat<DoubleComponent> ARROW_VELOCITY = new DoubleStat("ARROW_VELOCITY", Material.ARROW, "Arrow Velocity", new String[]{"Determines how far your", "weapon can shoot.", "Default: 1.0"}, new String[]{"gem_stone", "bow", "crossbow"}).setCategory(StatCategories.RANGED_WEAPONS);
    public static final ItemStat ARROW_POTION_EFFECTS = new ArrowPotionEffects();
    public static final ItemStat<DoubleComponent> PVE_DAMAGE = new DoubleStat("PVE_DAMAGE", Material.PORKCHOP, "PvE Damage", new String[]{"Additional damage against", "non human entities in %."}, new String[]{"equipment", "gem_stone"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> PVP_DAMAGE = new DoubleStat("PVP_DAMAGE", Material.SKELETON_SKULL, "PvP Damage", new String[]{"Additional damage", "against players in %."}, new String[]{"equipment", "gem_stone"}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> BLUNT_POWER = new DoubleStat("BLUNT_POWER", Material.IRON_AXE, "Blunt Power", new String[]{"The radius of the AoE attack.", "If set to 2.0, enemies within 2 blocks", "around your target will take damage.", "&9This stat only applies to Blunt weapons."}, new String[]{"weapon", "gem_stone"}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> BLUNT_RATING = new DoubleStat("BLUNT_RATING", Material.BRICK, "Blunt Rating", new String[]{"The force of the blunt attack.", "If set to 50%, enemies hit by the attack", "will take 50% of the initial damage.", "&9This stat only applies to Blunt weapons."}, new String[]{"weapon", "gem_stone"}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> WEAPON_DAMAGE = new DoubleStat("WEAPON_DAMAGE", Material.IRON_SWORD, "Weapon Damage", new String[]{"Additional on-hit weapon damage in %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> SKILL_DAMAGE = new DoubleStat("SKILL_DAMAGE", Material.BOOK, "Skill Damage", new String[]{"Additional ability damage in %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> PROJECTILE_DAMAGE = new DoubleStat("PROJECTILE_DAMAGE", Material.ARROW, "Projectile Damage", new String[]{"Additional skill/weapon projectile damage."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> MAGIC_DAMAGE = new DoubleStat("MAGIC_DAMAGE", Material.MAGMA_CREAM, "Magic Damage", new String[]{"Additional magic skill damage in %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> PHYSICAL_DAMAGE = new DoubleStat("PHYSICAL_DAMAGE", Material.IRON_AXE, "Physical Damage", new String[]{"Additional skill/weapon physical damage."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> DEFENSE = new DoubleStat("DEFENSE", Material.SHIELD, "Defense", new String[]{"Reduces damage from any source.", "Formula can be set in MMOLib Config."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> DAMAGE_REDUCTION = new DoubleStat("DAMAGE_REDUCTION", Material.IRON_CHESTPLATE, "Damage Reduction", new String[]{"Reduces damage from any source.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> FALL_DAMAGE_REDUCTION = new DoubleStat("FALL_DAMAGE_REDUCTION", Material.FEATHER, "Fall Damage Reduction", new String[]{"Reduces fall damage.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> PROJECTILE_DAMAGE_REDUCTION = new DoubleStat("PROJECTILE_DAMAGE_REDUCTION", Material.SNOWBALL, "Projectile Damage Reduction", new String[]{"Reduces projectile damage.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> PHYSICAL_DAMAGE_REDUCTION = new DoubleStat("PHYSICAL_DAMAGE_REDUCTION", Material.LEATHER_CHESTPLATE, "Physical Damage Reduction", new String[]{"Reduces physical damage.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> FIRE_DAMAGE_REDUCTION = new DoubleStat("FIRE_DAMAGE_REDUCTION", Material.BLAZE_POWDER, "Fire Damage Reduction", new String[]{"Reduces fire damage.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> MAGIC_DAMAGE_REDUCTION = new DoubleStat("MAGIC_DAMAGE_REDUCTION", Material.POTION, "Magic Damage Reduction", new String[]{"Reduce magic damage dealt by potions.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> PVE_DAMAGE_REDUCTION = new DoubleStat("PVE_DAMAGE_REDUCTION", Material.PORKCHOP, "PvE Damage Reduction", new String[]{"Reduces damage dealt by mobs.", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> PVP_DAMAGE_REDUCTION = new DoubleStat("PVP_DAMAGE_REDUCTION", Material.SKELETON_SKULL, "PvP Damage Reduction", new String[]{"Reduces damage dealt by players", "In %."}).setCategory(StatCategories.DAMAGE_MITIGATION);
    public static final ItemStat<DoubleComponent> UNDEAD_DAMAGE = new DoubleStat("UNDEAD_DAMAGE", Material.SKELETON_SKULL, "Undead Damage", new String[]{"Deals additional damage to undead.", "In %."}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> LIFESTEAL = new DoubleStat("LIFESTEAL", Material.REDSTONE, "Lifesteal", new String[]{"Percentage of damage you gain back as", "health when inflicting weapon damage."}).setCategory(StatCategories.OFFENSE);
    public static final ItemStat<DoubleComponent> SPELL_VAMPIRISM = new DoubleStat("SPELL_VAMPIRISM", Material.REDSTONE, "Spell Vampirism", new String[]{"Percentage of damage you gain back as", "health when inflicting skill damage."}).setCategory(StatCategories.OFFENSE);

    // Extra Stats
    public static final ItemStat<BooleanComponent> UNBREAKABLE = new Unbreakable();
    public static final ItemStat<StringComponent> TIER = new ItemTierStat();
    public static final ItemStat SET = new ItemSetStat();
    public static final ItemStat ARMOR = new Armor();
    public static final ItemStat ARMOR_TOUGHNESS = new ArmorToughness();
    public static final ItemStat MAX_HEALTH = new MaxHealth();
    public static final ItemStat UNSTACKABLE = new Unstackable();
    public static final ItemStat MAX_MANA = new DoubleStat("MAX_MANA", Material.LAPIS_LAZULI, "Max Mana", new String[]{"Adds mana to your max mana bar."}).setCategory(StatCategories.MISC_STATS);
    public static final ItemStat KNOCKBACK_RESISTANCE = new KnockbackResistance();
    public static final ItemStat MOVEMENT_SPEED = new MovementSpeed();
    public static final ItemStat TWO_HANDED = new BooleanStat("TWO_HANDED", Material.IRON_INGOT, "Two Handed", "If set to true, players will be significantly slower (emcumbered) when holding two items, one being Two Handed.", new String[]{"handheld"}).setCategory(StatCategories.MISC);
    public static final ItemStat REQUIRED_BIOMES = new RequiredBiomes();
    public static final ItemStat DROP_ON_DEATH = new DisableDeathDrop();
    public static final ItemStat HIDE_DURABILITY_BAR = new HideDurabilityBar();

    // Extra Attributes (1.20.2+)
    public static final DoubleStat MAX_ABSORPTION = new MaxAbsorption();
    public static final DoubleStat BLOCK_BREAK_SPEED = new BlockBreakSpeed();
    public static final DoubleStat BLOCK_INTERACTION_RANGE = new BlockInteractionRange();
    public static final DoubleStat ENTITY_INTERACTION_RANGE = new EntityInteractionRange();
    public static final DoubleStat FALL_DAMAGE_MULTIPLIER = new FallDamageMultiplier();
    public static final DoubleStat GRAVITY = new Gravity();
    public static final DoubleStat JUMP_STRENGTH = new JumpStrength();
    public static final DoubleStat SAFE_FALL_DISTANCE = new SafeFallDistance();
    public static final DoubleStat SCALE = new Scale();
    public static final DoubleStat STEP_HEIGHT = new StepHeight();
    public static final DoubleStat BURNING_TIME = new BurningTime();
    public static final DoubleStat EXPLOSION_KNOCKBACK_RESISTANCE = new ExplosionKnockbackResistance();
    public static final DoubleStat MINING_EFFICIENCY = new MiningEfficiency();
    public static final DoubleStat MOVEMENT_EFFICIENCY = new MovementEfficiency();
    public static final DoubleStat OXYGEN_BONUS = new OxygenBonus();
    public static final DoubleStat SNEAKING_SPEED = new SneakingSpeed();
    public static final DoubleStat SUBMERGED_MINING_SPEED = new SubmergedMiningSpeed();
    public static final DoubleStat SWEEPING_DAMAGE_RATIO = new SweepingDamageRatio();
    public static final DoubleStat WATER_MOVEMENT_EFFICIENCY = new WaterMovementEfficiency();

    public static final PermanentEffects PERM_EFFECTS = new PermanentEffects();
    public static final StringListStat GRANTED_PERMISSIONS = new GrantedPermissions();

    // Consumable Stats
    public static final DoubleStat RESTORE_HEALTH = new RestoreHealth();
    public static final DoubleStat RESTORE_FOOD = new RestoreFood();
    public static final DoubleStat RESTORE_SATURATION = new RestoreSaturation();
    public static final DoubleStat RESTORE_MANA = new RestoreMana();
    public static final DoubleStat RESTORE_STAMINA = new RestoreStamina();
    public static final ItemStat CAN_IDENTIFY = new CanIdentify();
    public static final ItemStat CAN_DECONSTRUCT = new CanDeconstruct();
    public static final ItemStat CAN_DESKIN = new CanDeskin();
    public static final ItemStat EFFECTS = new Effects();
    public static final ItemStat SOULBINDING_CHANCE = new SoulbindingChance();
    public static final ItemStat SOULBOUND_BREAK_CHANCE = new SoulbindingBreakChance();
    public static final ItemStat SOULBOUND_LEVEL = new SoulboundLevel();
    public static final ItemStat//  AUTO_SOULBIND = new BooleanStat("AUTO_SOULBIND", VersionMaterial.ENDER_EYE.toMaterial(), "Auto-Soulbind", new String[]{"Automatically soulbinds this item to", "a player when he acquires it."}, new String[]{"!consumable", "all"}),
            ITEM_COOLDOWN = new DoubleStat("ITEM_COOLDOWN", Material.COOKED_CHICKEN, "Item Cooldown", new String[]{"This cooldown applies for consumables", "as well as for item commands."}, new String[]{"!armor", "!gem_stone", "!block", "all"}).setCategory(StatCategories.ABILITIES);
    public static final ItemStat COOLDOWN_REFERENCE = new StringStat("COOLDOWN_REFERENCE", Material.CHICKEN, "Cooldown Reference", "Two items with the same cooldown reference will share their cooldowns. This is useful for health or mana pots for example.", new String[]{"!armor", "!gem_stone", "!block", "all"}).setCategory(StatCategories.ABILITIES);
    public static final ItemStat VANILLA_EATING_ANIMATION = new VanillaEatingAnimation();
    public static final ItemStat GEM_COLOR = new GemColor();
    public static final ItemStat GEM_UPGRADE_SCALING = new GemUpgradeScaling();
    public static final ItemStat ITEM_TYPE_RESTRICTION = new ItemTypeRestriction();
    public static final ItemStat MAX_CONSUME = new MaxConsume();
    public static final ItemStat SUCCESS_RATE = new SuccessRate();

    // Crafting Stats
    public static final Crafting CRAFTING = new Crafting();
    public static final CraftingPermission CRAFT_PERMISSION = new CraftingPermission();
    //CRAFT_AMOUNT = new DoubleStat("CRAFTED_AMOUNT", Material.WOODEN_AXE, "Crafted Amount", new String[]{"The stack count for", "this item when crafted."}, new String[0]),

    // Unique (??) Stats
    public static final ItemStat AUTOSMELT = new BooleanStat("AUTOSMELT", Material.COAL, "Autosmelt", "When toggled on, your tool will automatically smelt mined ores.", new String[]{"tool"}).setCategory(StatCategories.TOOLS);
    public static final ItemStat BOUNCING_CRACK = new BooleanStat("BOUNCING_CRACK", Material.COBBLESTONE_WALL, "Bouncing Crack", "When toggled on, your tool will also break nearby blocks.", new String[]{"tool"}).setCategory(StatCategories.TOOLS);
    public static final ItemStat PICKAXE_POWER = new PickaxePower();
    //public static final ItemStatCUSTOM_SOUNDS = new CustomSounds(),
    //ELEMENTS = new Elements(),
    public static final ItemStat<ArrayComponent<CommandComponent>> COMMANDS = new Commands();
    //   STAFF_SPIRIT = new StaffSpiritStat(),
    public static final ItemStat<StringComponent> LUTE_ATTACK_SOUND = new LuteAttackSoundStat();
    public static final ItemStat<StringComponent> LUTE_ATTACK_EFFECT = new LuteAttackEffectStat();
    public static final ItemStat<DoubleComponent> NOTE_WEIGHT = new DoubleStat("NOTE_WEIGHT", Material.MUSIC_DISC_MALL, "Note Weight", new String[]{"Defines how the projectile cast", "by your lute tilts downwards."}, new String[]{"lute"}).setCategory(StatCategories.RANGED_WEAPONS);
    public static final ItemStat<BooleanComponent> REMOVE_ON_CRAFT = new BooleanStat("REMOVE_ON_CRAFT", Material.GLASS_BOTTLE, "Remove on Craft", "If the item should be completely removed when used in a recipe, or if it should become an empty bottle or bucket.", null).setCompatibleMaterials(Material.POTION, Material.SPLASH_POTION, Material.LINGERING_POTION, Material.MILK_BUCKET, Material.LAVA_BUCKET, Material.WATER_BUCKET).setCategory(StatCategories.MISC);
    public static final ItemStat<ArrayComponent<StringComponent>> COMPATIBLE_TYPES = new CompatibleTypes();
    public static final ItemStat<ArrayComponent<StringComponent>> COMPATIBLE_IDS = new CompatibleIds();
    public static final ItemStat<ArrayComponent<MaterialComponent>> COMPATIBLE_MATERIALS = new CompatibleMaterials();
    public static final ItemStat<GemstonesComponent> GEM_SOCKETS = new GemSockets();
    public static final ItemStat<DoubleComponent> RANDOM_UNSOCKET = new RandomUnsocket();
    //todo CAN_UNSOCKET = new CanUnsocket(),
    public static final ItemStat<DoubleComponent> REPAIR = new RepairPower();
    public static final ItemStat<DoubleComponent> REPAIR_PERCENT = new RepairPowerPercent();
    public static final ItemStat<StringComponent> REPAIR_TYPE = new RepairReference();
    public static final ItemStat<BooleanComponent> INEDIBLE = new BooleanStat("INEDIBLE", Material.POISONOUS_POTATO, "Inedible", "Makes it impossible to right-click consume this consumable.", new String[]{"consumable"}).setCategory(StatCategories.CONSUMABLES);
    public static final ItemStat<BooleanComponent> DISABLE_RIGHT_CLICK_CONSUME = new DisableStat("RIGHT_CLICK_CONSUME", Material.BAKED_POTATO, "Infinite Consume", "Players will be able to right-click this consumable and benefit from its effects, but it won't be consumed.", new String[]{"consumable"}).setCategory(StatCategories.CONSUMABLES);
    public static final ItemStat<DoubleComponent> KNOCKBACK = new DoubleStat("KNOCKBACK", Material.IRON_HORSE_ARMOR, "Knockback", new String[]{"Using this musket will knock", "the user back if positive."}, new String[]{"musket", "gem_stone"}).setCategory(StatCategories.RANGED_WEAPONS);
    public static final ItemStat<DoubleComponent> RECOIL = new DoubleStat("RECOIL", Material.IRON_HORSE_ARMOR, "Recoil", new String[]{"Corresponds to the shooting innacuracy."}, new String[]{"musket", "gem_stone"}).setCategory(StatCategories.RANGED_WEAPONS);
    public static final ItemStat<BooleanComponent> HANDWORN = new BooleanStat("HANDWORN", Material.STRING, "Handworn", "This item can be held along with a two-handed weapon in the other hand, bypassing the encumbered debuff.", new String[]{"catalyst", "off_catalyst", "main_catalyst"}).setCategory(StatCategories.MISC);
    public static final ItemStat<StringComponent> AMPHIBIAN = new Amphibian();

    // Abilities & Upgrading
    public static final ItemStat<ArrayComponent<AbilityComponent>> ABILITIES = new Abilities();
    public static final ItemStat<UpgradeComponent> UPGRADE = new UpgradeStat();
    public static final ItemStat<BooleanComponent> DOWNGRADE_ON_BREAK = new BooleanStat("BREAK_DOWNGRADE", Material.DAMAGED_ANVIL, "Downgrade when Broken", "If this item's durability reaches 0, it will be fully repaired but also downgraded by one level. &cIt will only break if it cannot be downgraded further.\n&7Requires to define an &6Upgrade Template.\n&7Required to define &6Custom Durability", new String[]{"equipment"}).setCategory(StatCategories.UPGRADING);
    public static final ItemStat<BooleanComponent> DOWNGRADE_ON_DEATH = new BooleanStat("DEATH_DOWNGRADE", Material.DAMAGED_ANVIL, "Downgrade on Death", "If the wearer of this item dies, it may downgrade (based on &6Death Downgrade Chance &7stat).\nRequired to define an &6Upgrade Template.\nRequires keep-inventory gamerule. ", new String[]{"equipment"}).setCategory(StatCategories.UPGRADING);
    public static final ItemStat<DoubleComponent> DOWNGRADE_ON_DEATH_CHANCE = new DoubleStat("DEATH_DOWNGRADE_CHANCE", Material.SKELETON_SKULL, "Death Downgrade Chance", "Probability that an item with &cDowngrade on Death &7will be downgraded when the player dies.\n\n Exceeding 100% will for sure downgrade one item, and roll again to downgrade another (with the excess probability). The same item won't be downgraded twice.", new String[]{"equipment"}, false).setCategory(StatCategories.UPGRADING);

    // Unique (??) Item Stats
    public static final DyeColor DYE_COLOR = new DyeColor();
    public static final ItemStat<BooleanComponent> HIDE_DYE = new HideDye();
    public static final ItemStat<ObjectComponent> ARMOR_TRIM = new ArmorTrimStat();
    public static final ItemStat<BooleanComponent> HIDE_ARMOR_TRIM = new HideTrim();
    public static final ItemStat<ArrayComponent<PotionEffectComponent>> POTION_EFFECTS = new PotionEffects();
    public static final ItemStat<ColorComponent> POTION_COLOR = new PotionColor();
    public static final ItemStat<ShieldStyleComponent> SHIELD_PATTERN = new ShieldPatternStat();
    public static final ItemStat<BooleanComponent> HIDE_POTION_EFFECTS = new HidePotionEffects();

    // Internal Stats
    public static final ItemStat<ArrayComponent<StringComponent>> NAME_PREFIXES = new DisplayNamePrefixes();
    public static final ItemStat<ArrayComponent<StringComponent>> NAME_SUFFIXES = new DisplayNameSuffixes();
    public static final Soulbound SOULBOUND = new Soulbound();
    public static final IntegerStat CUSTOM_DURABILITY = new CustomDurability();
    public static final IntegerStat ITEM_LEVEL = new ItemLevel();
    public static final IntegerStat BROWSER_DISPLAY_IDX = new BrowserDisplayIDX();
}
