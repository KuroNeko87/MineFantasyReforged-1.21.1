/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.init;

import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.archery.ArrowType;
import minefantasy.mfr.bomb.BombComponentItem;
import minefantasy.mfr.bomb.BombItem;
import minefantasy.mfr.bomb.EngineerToolsItem;
import minefantasy.mfr.bomb.ExplodingArrowItem;
import minefantasy.mfr.bomb.MineItem;
import minefantasy.mfr.archery.CrossbowItem;
import minefantasy.mfr.archery.CrossbowPartItem;
import minefantasy.mfr.archery.MFRArrowItem;
import minefantasy.mfr.archery.MFRBowItem;
import minefantasy.mfr.armour.ArmourDesign;
import minefantasy.mfr.armour.LeatherArmour;
import minefantasy.mfr.armour.MFRArmourItem;
import minefantasy.mfr.food.BandageItem;
import minefantasy.mfr.food.BurntFoodItem;
import minefantasy.mfr.food.ClayPotItem;
import minefantasy.mfr.food.FoodBuilder;
import minefantasy.mfr.food.JugItem;
import minefantasy.mfr.food.MFRFoodItem;
import minefantasy.mfr.food.MultiFoodItem;
import minefantasy.mfr.heating.HotItem;
import minefantasy.mfr.heating.TongsItem;
import minefantasy.mfr.item.ApronItem;
import minefantasy.mfr.item.FilledMouldItem;
import minefantasy.mfr.item.JewelItem;
import minefantasy.mfr.item.MFRItem;
import minefantasy.mfr.item.MaterialComponentItem;
import minefantasy.mfr.item.ResearchBookItem;
import minefantasy.mfr.item.SkillBookItem;
import minefantasy.mfr.knowledge.Skill;
import minefantasy.mfr.material.CustomMaterialType;
import minefantasy.mfr.material.MFRRarity;
import minefantasy.mfr.tool.CrafterToolItem;
import minefantasy.mfr.tool.DigTool;
import minefantasy.mfr.tool.ForgedToolItem;
import minefantasy.mfr.tool.ShearsToolItem;
import minefantasy.mfr.weapon.WeaponDesign;
import minefantasy.mfr.weapon.WeaponItem;
import minefantasy.mfr.weapon.WeaponType;
import minefantasy.mfr.tool.Tool;
import minefantasy.mfr.tool.WashClothItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Items (1.12.2 MineFantasyItems). Ported a milestone at a time; registry names are the 1.12.2 ones except where
 * vanilla now has the item (copper ingot, iron/gold/copper raw ore) and the raw ores (ore_tin -> raw_tin).
 */
public final class MFRItems {

	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, MineFantasyReforged.MOD_ID);

	private static final Map<MFRTab, List<DeferredHolder<Item, ? extends Item>>> BY_TAB = new EnumMap<>(MFRTab.class);

	// ------------------------------------------------------------------ ingots
	// copper_ingot: vanilla copper ingot
	public static final DeferredHolder<Item, Item> TIN_INGOT = simple("tin_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BRONZE_INGOT = simple("bronze_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> PIG_IRON_INGOT = simple("pig_iron_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> STEEL_INGOT = simple("steel_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> ENCRUSTED_INGOT = simple("encrusted_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BLACK_STEEL_WEAK_INGOT = simple("black_steel_weak_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BLACK_STEEL_INGOT = simple("black_steel_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> SILVER_INGOT = simple("silver_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> RED_STEEL_WEAK_INGOT = simple("red_steel_weak_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> RED_STEEL_INGOT = simple("red_steel_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BLUE_STEEL_WEAK_INGOT = simple("blue_steel_weak_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BLUE_STEEL_INGOT = simple("blue_steel_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> ADAMANTIUM_INGOT = simple("adamantium_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> MITHRIL_INGOT = simple("mithril_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> IGNOTUMITE_INGOT = simple("ignotumite_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> MITHIUM_INGOT = simple("mithium_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> ENDER_INGOT = simple("ender_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> TUNGSTEN_INGOT = simple("tungsten_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> OBSIDIAN_INGOT = simple("obsidian_ingot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COMPOSITE_ALLOY_INGOT = simple("composite_alloy_ingot", MFRTab.MATERIALS, MFRRarity.UNCOMMON);

	// ------------------------------------------------------------------ material components (NBT material)
	public static final DeferredHolder<Item, MaterialComponentItem> BAR = metal("bar", 1F);
	public static final DeferredHolder<Item, MaterialComponentItem> CHAIN_MESH = metal("chain_mesh", 1F);
	public static final DeferredHolder<Item, MaterialComponentItem> SCALE_MESH = metal("scale_mesh", 1F);
	public static final DeferredHolder<Item, MaterialComponentItem> SPLINT_MESH = metal("splint_mesh", 1F);
	public static final DeferredHolder<Item, MaterialComponentItem> PLATE = metal("plate", 2F);
	public static final DeferredHolder<Item, MaterialComponentItem> PLATE_HUGE = metal("plate_huge", 8F);
	public static final DeferredHolder<Item, MaterialComponentItem> METAL_HUNK = metal("metal_hunk", 0.25F);
	public static final DeferredHolder<Item, MaterialComponentItem> ARROWHEAD = metal("arrowhead", 0.25F);
	public static final DeferredHolder<Item, MaterialComponentItem> BODKIN_HEAD = metal("bodkin_head", 0.25F);
	public static final DeferredHolder<Item, MaterialComponentItem> BROAD_HEAD = metal("broad_head", 0.25F);

	public static final DeferredHolder<Item, MaterialComponentItem> TIMBER = wood("timber", 1F);
	public static final DeferredHolder<Item, MaterialComponentItem> TIMBER_CUT = wood("timber_cut", 1F);
	public static final DeferredHolder<Item, MaterialComponentItem> TIMBER_PANE = wood("timber_pane", 6F);

	// ------------------------------------------------------------------ raw ores (1.12.2 ore_* items)
	// ore_copper, ore_iron, ore_gold: vanilla raw copper/iron/gold
	public static final DeferredHolder<Item, Item> RAW_TIN = simple("raw_tin", MFRTab.MATERIALS, MFRRarity.POOR);
	public static final DeferredHolder<Item, Item> RAW_SILVER = simple("raw_silver", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> RAW_TUNGSTEN = simple("raw_tungsten", MFRTab.MATERIALS, MFRRarity.RARE);

	// ------------------------------------------------------------------ crafting materials
	public static final DeferredHolder<Item, Item> CLAY_POT_UNCOOKED = simple("clay_pot_uncooked", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> INGOT_MOULD_UNCOOKED = simple("ingot_mould_uncooked", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> INGOT_MOULD = simple("ingot_mould", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, ClayPotItem> CLAY_POT = register("clay_pot", () -> new ClayPotItem(new Item.Properties()), MFRTab.FOOD);
	public static final DeferredHolder<Item, Item> VINE = simple("vine", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> SHARP_ROCK = simple("sharp_rock", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> FLUX = simple("flux", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> FLUX_STRONG = simple("flux_strong", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COAL_DUST = simple("coal_dust", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> NITRE = simple("nitre", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> SULFUR = simple("sulfur", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> PREPARED_IRON = simple("prepared_iron", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> FLETCHING = simple("fletching", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BOMB_CASING_UNCOOKED = simple("bomb_casing_uncooked", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> MINE_CASING_UNCOOKED = simple("mine_casing_uncooked", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COKE = simple("coke", MFRTab.MATERIALS, MFRRarity.UNCOMMON);
	public static final DeferredHolder<Item, Item> DIAMOND_SHARDS = simple("diamond_shards", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> CLAY_BRICK = simple("clay_brick", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> KAOLINITE = simple("kaolinite", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> KAOLINITE_DUST = simple("kaolinite_dust", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> FIRECLAY = simple("fireclay", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> FIRECLAY_BRICK = simple("fireclay_brick", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> STRONG_BRICK = simple("strong_brick", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> HIDE_SMALL = simple("hide_small", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> HIDE_MEDIUM = simple("hide_medium", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> HIDE_LARGE = simple("hide_large", MFRTab.MATERIALS);
	// Rawhide is tanned into hide on the tanning rack (M4)
	public static final DeferredHolder<Item, Item> RAWHIDE_SMALL = simple("rawhide_small", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> RAWHIDE_MEDIUM = simple("rawhide_medium", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> RAWHIDE_LARGE = simple("rawhide_large", MFRTab.MATERIALS);
	/** Fire, lava and explosions can't destroy a dropped heart (1.12.2 EntityItemUnbreakable) */
	public static final DeferredHolder<Item, Item> DRAGON_HEART = register("dragon_heart", () -> new MFRItem(new Item.Properties().fireResistant(), MFRRarity.UNCOMMON) {
		@Override
		public boolean canBeHurtBy(net.minecraft.world.item.ItemStack stack, net.minecraft.world.damagesource.DamageSource source)
		{
			return false;
		}
	}, MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> LEATHER_STRIP = simple("leather_strip", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> NAIL = simple("nail", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> RIVET = simple("rivet", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> THREAD = simple("thread", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> OBSIDIAN_ROCK = simple("obsidian_rock", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> TALISMAN_LESSER = simple("talisman_lesser", MFRTab.MATERIALS, MFRRarity.RARE);
	public static final DeferredHolder<Item, Item> TALISMAN_GREATER = simple("talisman_greater", MFRTab.MATERIALS, MFRRarity.EPIC);
	public static final DeferredHolder<Item, Item> BOLT = simple("bolt", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> IRON_FRAME = simple("iron_frame", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> IRON_STRUT = simple("iron_strut", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> BRONZE_GEARS = simple("bronze_gears", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> TUNGSTEN_GEARS = simple("tungsten_gears", MFRTab.MATERIALS, MFRRarity.UNCOMMON);
	public static final DeferredHolder<Item, Item> STEEL_TUBE = simple("steel_tube", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COGWORK_SHAFT = simple("cogwork_shaft", MFRTab.MATERIALS, MFRRarity.UNCOMMON);
	public static final DeferredHolder<Item, Item> PREPARED_COAL = simple("prepared_coal", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> FLUX_POT = simple("flux_pot", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COAL_FLUX = simple("coal_flux", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COPPER_COIN = simple("copper_coin", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> SILVER_COIN = simple("silver_coin", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> GOLD_COIN = simple("gold_coin", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> HINGE = simple("hinge", MFRTab.MATERIALS);
	public static final DeferredHolder<Item, Item> COGWORK_PULLEY = simple("cogwork_pulley", MFRTab.GADGETS, MFRRarity.UNCOMMON);
	/** Crafting catalyst of the ornate and dragonforged styles (1.12.2 ItemSpecialDesign) */
	public static final DeferredHolder<Item, Item> ORNATE_ITEMS = simple("ornate_items", MFRTab.MATERIALS, MFRRarity.UNCOMMON);

	// ------------------------------------------------------------------ knowledge (M2)
	public static final DeferredHolder<Item, ResearchBookItem> RESEARCH_BOOK = register("research_book", () -> new ResearchBookItem(new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_ARTISANRY = skillBook("skillbook_artisanry", Skill.ARTISANRY, false);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_CONSTRUCTION = skillBook("skillbook_construction", Skill.CONSTRUCTION, false);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_PROVISIONING = skillBook("skillbook_provisioning", Skill.PROVISIONING, false);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_ENGINEERING = skillBook("skillbook_engineering", Skill.ENGINEERING, false);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_COMBAT = skillBook("skillbook_combat", Skill.COMBAT, false);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_ARTISANRY_MAX = skillBook("skillbook_artisanry_max", Skill.ARTISANRY, true);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_CONSTRUCTION_MAX = skillBook("skillbook_construction_max", Skill.CONSTRUCTION, true);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_PROVISIONING_MAX = skillBook("skillbook_provisioning_max", Skill.PROVISIONING, true);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_ENGINEERING_MAX = skillBook("skillbook_engineering_max", Skill.ENGINEERING, true);
	public static final DeferredHolder<Item, SkillBookItem> SKILLBOOK_COMBAT_MAX = skillBook("skillbook_combat_max", Skill.COMBAT, true);
	public static final DeferredHolder<Item, JewelItem> ANCIENT_JEWEL_MITHRIL = jewel("ancient_jewel_mithril", MFRRarity.RARE, 20);
	public static final DeferredHolder<Item, JewelItem> ANCIENT_JEWEL_ADAMANT = jewel("ancient_jewel_adamant", MFRRarity.RARE, 20);
	public static final DeferredHolder<Item, JewelItem> ANCIENT_JEWEL_MASTER = jewel("ancient_jewel_master", MFRRarity.EPIC, 30);
	public static final DeferredHolder<Item, JewelItem> TRILOGY_JEWEL = jewel("trilogy_jewel", MFRRarity.EPIC, 0);

	// ------------------------------------------------------------------ smithing (M3)
	/** Not in a creative tab: hot items are made by forges and anvils */
	public static final DeferredHolder<Item, HotItem> HOT_ITEM = ITEMS.register("hot_item", () -> new HotItem(new Item.Properties()));
	public static final DeferredHolder<Item, FilledMouldItem> INGOT_MOULD_FILLED = ITEMS.register("ingot_mould_filled",
			() -> new FilledMouldItem(new Item.Properties()));
	public static final DeferredHolder<Item, ApronItem> LEATHER_APRON = register("leather_apron", () -> new ApronItem(new Item.Properties()), MFRTab.ARMOUR);

	// Primitive crafting tools (1.12.2 stone/bone tools: BaseMaterial "stone", 50 uses)
	public static final DeferredHolder<Item, CrafterToolItem> STONE_HAMMER = fixedTool("stone_hammer", Tool.HAMMER, 100, 2F, -3F);
	public static final DeferredHolder<Item, TongsItem> STONE_TONGS = register("stone_tongs", () -> new TongsItem(
			new Item.Properties().durability(10), CustomMaterialType.NONE, 0, MFRRarity.POOR), MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, CrafterToolItem> STONE_KNIFE = fixedTool("stone_knife", Tool.KNIFE, 50, 2F, -2F);
	public static final DeferredHolder<Item, CrafterToolItem> BONE_NEEDLE = fixedTool("bone_needle", Tool.NEEDLE, 50, 0F, 0F);

	// Metal crafting tools: tier, durability and speed come from the metal (1.12.2 "standard" custom tools)
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_HAMMER = metalTool("standard_hammer", Tool.HAMMER, true, 2F, -3F);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_HEAVY_HAMMER = metalTool("standard_heavy_hammer", Tool.HEAVY_HAMMER, true, 3F, -3.2F);
	public static final DeferredHolder<Item, TongsItem> STANDARD_TONGS = register("standard_tongs", () -> new TongsItem(
			new Item.Properties().durability(250), CustomMaterialType.METAL_MATERIAL, 0, MFRRarity.COMMON), MFRTab.CRAFT_TOOLS);
	public static final DeferredHolder<Item, ShearsToolItem> STANDARD_SHEARS = register("standard_shears", () -> new ShearsToolItem(
			new Item.Properties().durability(238)), MFRTab.CRAFT_TOOLS);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_KNIFE = metalTool("standard_knife", Tool.KNIFE, true, 1F, -2F);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_NEEDLE = metalTool("standard_needle", Tool.NEEDLE, false, 0F, 0F);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_SAW = metalTool("standard_saw", Tool.SAW, true, 1F, -2.8F);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_SPANNER = metalTool("standard_spanner", Tool.SPANNER, true, 1F, -2.8F);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_SPOON = woodTool("standard_spoon", Tool.SPOON);
	public static final DeferredHolder<Item, CrafterToolItem> STANDARD_MALLET = woodTool("standard_mallet", Tool.MALLET);

	// ------------------------------------------------------------------ weapons and tools (M5a)
	// standard
	public static final DeferredHolder<Item, WeaponItem> STANDARD_SWORD = weapon("standard_sword", WeaponType.SWORD, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_WARAXE = weapon("standard_waraxe", WeaponType.WARAXE, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_MACE = weapon("standard_mace", WeaponType.MACE, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_DAGGER = weapon("standard_dagger", WeaponType.DAGGER, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_SPEAR = weapon("standard_spear", WeaponType.SPEAR, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_GREATSWORD = weapon("standard_greatsword", WeaponType.GREATSWORD, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_BATTLEAXE = weapon("standard_battleaxe", WeaponType.BATTLEAXE, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_WARHAMMER = weapon("standard_warhammer", WeaponType.WARHAMMER, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_KATANA = weapon("standard_katana", WeaponType.KATANA, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_HALBEARD = weapon("standard_halbeard", WeaponType.HALBEARD, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, WeaponItem> STANDARD_LANCE = weapon("standard_lance", WeaponType.LANCE, WeaponDesign.STANDARD, 1F, MFRTab.WEAPONS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_PICK = digTool("standard_pick", DigTool.PICK, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_AXE = digTool("standard_axe", DigTool.AXE, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_SPADE = digTool("standard_spade", DigTool.SPADE, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_HOE = digTool("standard_hoe", DigTool.HOE, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_HEAVY_PICK = digTool("standard_heavy_pick", DigTool.HEAVY_PICK, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_HEAVY_SHOVEL = digTool("standard_heavy_shovel", DigTool.HEAVY_SHOVEL, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_HANDPICK = digTool("standard_handpick", DigTool.HANDPICK, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_TROW = digTool("standard_trow", DigTool.TROW, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_SCYTHE = digTool("standard_scythe", DigTool.SCYTHE, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_MATTOCK = digTool("standard_mattock", DigTool.MATTOCK, true, 1F, MFRTab.TOOLS);
	public static final DeferredHolder<Item, ForgedToolItem> STANDARD_LUMBER = digTool("standard_lumber", DigTool.LUMBER, true, 1F, MFRTab.TOOLS);
	// ornate
	public static final DeferredHolder<Item, WeaponItem> ORNATE_SWORD = weapon("ornate_sword", WeaponType.SWORD, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_WARAXE = weapon("ornate_waraxe", WeaponType.WARAXE, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_MACE = weapon("ornate_mace", WeaponType.MACE, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_DAGGER = weapon("ornate_dagger", WeaponType.DAGGER, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_SPEAR = weapon("ornate_spear", WeaponType.SPEAR, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_GREATSWORD = weapon("ornate_greatsword", WeaponType.GREATSWORD, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_BATTLEAXE = weapon("ornate_battleaxe", WeaponType.BATTLEAXE, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_WARHAMMER = weapon("ornate_warhammer", WeaponType.WARHAMMER, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_KATANA = weapon("ornate_katana", WeaponType.KATANA, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_HALBEARD = weapon("ornate_halbeard", WeaponType.HALBEARD, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, WeaponItem> ORNATE_LANCE = weapon("ornate_lance", WeaponType.LANCE, WeaponDesign.ORNATE, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_PICK = digTool("ornate_pick", DigTool.PICK, true, 1.25F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_AXE = digTool("ornate_axe", DigTool.AXE, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_SPADE = digTool("ornate_spade", DigTool.SPADE, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_HOE = digTool("ornate_hoe", DigTool.HOE, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_HEAVY_PICK = digTool("ornate_heavy_pick", DigTool.HEAVY_PICK, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_HEAVY_SHOVEL = digTool("ornate_heavy_shovel", DigTool.HEAVY_SHOVEL, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_HANDPICK = digTool("ornate_handpick", DigTool.HANDPICK, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_TROW = digTool("ornate_trow", DigTool.TROW, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_SCYTHE = digTool("ornate_scythe", DigTool.SCYTHE, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_MATTOCK = digTool("ornate_mattock", DigTool.MATTOCK, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, ForgedToolItem> ORNATE_LUMBER = digTool("ornate_lumber", DigTool.LUMBER, true, 1F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, CrafterToolItem> ORNATE_HAMMER = metalTool("ornate_hammer", Tool.HAMMER, true, 2F, -3F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, CrafterToolItem> ORNATE_HEAVY_HAMMER = metalTool("ornate_heavy_hammer", Tool.HEAVY_HAMMER, true, 3F, -3.2F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, TongsItem> ORNATE_TONGS = register("ornate_tongs", () -> new TongsItem(
			new Item.Properties().durability(250), CustomMaterialType.METAL_MATERIAL, 0, MFRRarity.COMMON), MFRTab.ORNATE);
	public static final DeferredHolder<Item, ShearsToolItem> ORNATE_SHEARS = register("ornate_shears", () -> new ShearsToolItem(
			new Item.Properties().durability(238)), MFRTab.ORNATE);
	public static final DeferredHolder<Item, CrafterToolItem> ORNATE_KNIFE = metalTool("ornate_knife", Tool.KNIFE, true, 1F, -2F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, CrafterToolItem> ORNATE_NEEDLE = metalTool("ornate_needle", Tool.NEEDLE, false, 0F, 0F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, CrafterToolItem> ORNATE_SAW = metalTool("ornate_saw", Tool.SAW, true, 1F, -2.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, CrafterToolItem> ORNATE_SPANNER = metalTool("ornate_spanner", Tool.SPANNER, true, 1F, -2.8F, MFRTab.ORNATE);
	// dragonforged
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_SWORD = weapon("dragonforged_sword", WeaponType.SWORD, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_WARAXE = weapon("dragonforged_waraxe", WeaponType.WARAXE, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_MACE = weapon("dragonforged_mace", WeaponType.MACE, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_DAGGER = weapon("dragonforged_dagger", WeaponType.DAGGER, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_SPEAR = weapon("dragonforged_spear", WeaponType.SPEAR, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_GREATSWORD = weapon("dragonforged_greatsword", WeaponType.GREATSWORD, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_BATTLEAXE = weapon("dragonforged_battleaxe", WeaponType.BATTLEAXE, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_WARHAMMER = weapon("dragonforged_warhammer", WeaponType.WARHAMMER, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_KATANA = weapon("dragonforged_katana", WeaponType.KATANA, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_HALBEARD = weapon("dragonforged_halbeard", WeaponType.HALBEARD, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, WeaponItem> DRAGONFORGED_LANCE = weapon("dragonforged_lance", WeaponType.LANCE, WeaponDesign.DRAGONFORGED, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_PICK = digTool("dragonforged_pick", DigTool.PICK, true, 1.25F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_AXE = digTool("dragonforged_axe", DigTool.AXE, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_SPADE = digTool("dragonforged_spade", DigTool.SPADE, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_HOE = digTool("dragonforged_hoe", DigTool.HOE, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_HEAVY_PICK = digTool("dragonforged_heavy_pick", DigTool.HEAVY_PICK, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_HEAVY_SHOVEL = digTool("dragonforged_heavy_shovel", DigTool.HEAVY_SHOVEL, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_HANDPICK = digTool("dragonforged_handpick", DigTool.HANDPICK, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_TROW = digTool("dragonforged_trow", DigTool.TROW, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_SCYTHE = digTool("dragonforged_scythe", DigTool.SCYTHE, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_MATTOCK = digTool("dragonforged_mattock", DigTool.MATTOCK, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ForgedToolItem> DRAGONFORGED_LUMBER = digTool("dragonforged_lumber", DigTool.LUMBER, true, 1F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, CrafterToolItem> DRAGONFORGED_HAMMER = metalTool("dragonforged_hammer", Tool.HAMMER, true, 2F, -3F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, CrafterToolItem> DRAGONFORGED_HEAVY_HAMMER = metalTool("dragonforged_heavy_hammer", Tool.HEAVY_HAMMER, true, 3F, -3.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, TongsItem> DRAGONFORGED_TONGS = register("dragonforged_tongs", () -> new TongsItem(
			new Item.Properties().durability(250), CustomMaterialType.METAL_MATERIAL, 0, MFRRarity.COMMON), MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, ShearsToolItem> DRAGONFORGED_SHEARS = register("dragonforged_shears", () -> new ShearsToolItem(
			new Item.Properties().durability(238)), MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, CrafterToolItem> DRAGONFORGED_KNIFE = metalTool("dragonforged_knife", Tool.KNIFE, true, 1F, -2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, CrafterToolItem> DRAGONFORGED_NEEDLE = metalTool("dragonforged_needle", Tool.NEEDLE, false, 0F, 0F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, CrafterToolItem> DRAGONFORGED_SAW = metalTool("dragonforged_saw", Tool.SAW, true, 1F, -2.8F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, CrafterToolItem> DRAGONFORGED_SPANNER = metalTool("dragonforged_spanner", Tool.SPANNER, true, 1F, -2.8F, MFRTab.DRAGONFORGED);
	// training (wooden) and stone
	public static final DeferredHolder<Item, WeaponItem> TRAINING_SWORD = weapon("training_sword", WeaponType.SWORD, WeaponDesign.TRAINING, 0.8F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> TRAINING_WARAXE = weapon("training_waraxe", WeaponType.WARAXE, WeaponDesign.TRAINING, 0.8F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> TRAINING_MACE = weapon("training_mace", WeaponType.MACE, WeaponDesign.TRAINING, 0.8F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> TRAINING_SPEAR = weapon("training_spear", WeaponType.SPEAR, WeaponDesign.TRAINING, 0.8F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> STONE_SWORD = weapon("stone_sword", WeaponType.SWORD, WeaponDesign.STONE, 2F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> STONE_MACE = weapon("stone_mace", WeaponType.MACE, WeaponDesign.STONE, 2F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> STONE_WARAXE = weapon("stone_waraxe", WeaponType.WARAXE, WeaponDesign.STONE, 2F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, WeaponItem> STONE_SPEAR = weapon("stone_spear", WeaponType.SPEAR, WeaponDesign.STONE, 2F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, ForgedToolItem> STONE_PICK = digTool("stone_pick", DigTool.PICK, false, 1F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, ForgedToolItem> STONE_AXE = digTool("stone_axe", DigTool.AXE, false, 1F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, ForgedToolItem> STONE_SPADE = digTool("stone_spade", DigTool.SPADE, false, 1F, MFRTab.PRIMITIVE);
	public static final DeferredHolder<Item, ForgedToolItem> STONE_HOE = digTool("stone_hoe", DigTool.HOE, false, 1F, MFRTab.PRIMITIVE);

	// ------------------------------------------------------------------ food (M6a)

	// morsels
	public static final DeferredHolder<Item, MFRFoodItem> WOLF_RAW = food("wolf_raw", 2, 0.2F, true);
	public static final DeferredHolder<Item, MFRFoodItem> WOLF_COOKED = food("wolf_cooked", 6, 0.6F, true);
	public static final DeferredHolder<Item, MFRFoodItem> HORSE_RAW = food("horse_raw", 4, 0.4F, true, b -> b.effect(() -> new MobEffectInstance(MobEffects.HUNGER, 500, 0), 0.5F));
	public static final DeferredHolder<Item, MFRFoodItem> HORSE_COOKED = food("horse_cooked", 7, 0.6F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_UNCOOKED = food("generic_meat_uncooked", 2, 0.2F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_COOKED = food("generic_meat_cooked", 5, 0.5F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_STRIP_UNCOOKED = food("generic_meat_strip_uncooked", 2, 0.2F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_STRIP_COOKED = food("generic_meat_strip_cooked", 5, 0.5F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_CHUNK_UNCOOKED = food("generic_meat_chunk_uncooked", 2, 0.2F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_CHUNK_COOKED = food("generic_meat_chunk_cooked", 5, 0.5F, true);
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_MINCE_UNCOOKED = food("generic_meat_mince_uncooked", 2, 0.2F, true, b -> b.remainder(CLAY_POT));
	public static final DeferredHolder<Item, MFRFoodItem> GENERIC_MEAT_MINCE_COOKED = food("generic_meat_mince_cooked", 5, 0.5F, true, b -> b.remainder(CLAY_POT));
	public static final DeferredHolder<Item, MFRItem> FLOUR = foodPart("flour", CLAY_POT);
	public static final DeferredHolder<Item, MFRItem> BREADCRUMBS = foodPart("breadcrumbs", CLAY_POT);
	public static final DeferredHolder<Item, Item> GUTS = simple("guts", MFRTab.FOOD);
	public static final DeferredHolder<Item, MFRFoodItem> BREADROLL = food("breadroll", 5, 1.0F, false);
	public static final DeferredHolder<Item, MFRFoodItem> BREAD_SLICE = food("bread_slice", 2, 1.0F, false);
	public static final DeferredHolder<Item, MFRItem> CURDS = unfinished("curds", 1, null);
	public static final DeferredHolder<Item, MFRItem> CHEESE_POT = unfinished("cheese_pot", 1, CLAY_POT);
	public static final DeferredHolder<Item, MFRFoodItem> CHEESE_SLICE = food("cheese_slice", 4, 1.0F, false, b -> b.stats(1, 0F, 0F, 1F));
	// tier 1: basic mixing
	public static final DeferredHolder<Item, MFRFoodItem> STEW = food("stew", 5, 0.7F, false, b -> b.stats(1, 0F, 0F, 1F).returns(() -> Items.BOWL).stack(1));
	public static final DeferredHolder<Item, MFRFoodItem> OATS = food("oats", 5, 0.7F, false, b -> b.stats(1, 0F, 0.8F, 0.2F).returns(() -> Items.BOWL).stack(1));
	// tier 2: basic baking
	public static final DeferredHolder<Item, MFRFoodItem> CHEESE_ROLL = food("cheese_roll", 6, 0.8F, false, b -> b.stats(2, 0F, 0.4F, 0.6F).stack(4));
	public static final DeferredHolder<Item, MFRFoodItem> JERKY = food("jerky", 6, 0.8F, true, b -> b.stats(2, 0F, 0F, 1F).stack(8));
	public static final DeferredHolder<Item, MFRFoodItem> SAUSSAGE_RAW = food("saussage_raw", 4, 0.8F, true, b -> b.stats(2, 0F, 0.1F, 0.6F).stack(16));
	public static final DeferredHolder<Item, MFRFoodItem> SAUSSAGE_COOKED = food("saussage_cooked", 8, 0.8F, true, b -> b.stats(2, 0F, 0.2F, 0.8F).stack(16));
	public static final DeferredHolder<Item, MFRFoodItem> SWEETROLL_UNICED = food("sweetroll_uniced", 5, 0.8F, false, b -> b.stats(2, 0.5F, 0F, 0.2F).eatTime(16).alwaysEdible());
	public static final DeferredHolder<Item, MultiFoodItem> SWEETROLL = multiFood("sweetroll", 2, 3, 0.8F, b -> b.stats(2, 1F, 0F, 0.2F).eatTime(16).alwaysEdible());
	public static final DeferredHolder<Item, MultiFoodItem> SANDWITCH_MEAT = multiFood("sandwitch_meat", 2, 6, 0.8F, b -> b.stats(2, 0F, 0.5F, 0.5F).lang("sandwitch"));
	public static final DeferredHolder<Item, MultiFoodItem> SANDWITCH_BIG = multiFood("sandwitch_big", 4, 6, 0.8F, b -> b.stats(2, 0F, 0.5F, 0.5F).rarity(MFRRarity.UNCOMMON));
	// tier 3: quality baking
	public static final DeferredHolder<Item, MFRFoodItem> MEATPIE_SLICE = food("meatpie_slice", 8, 1.0F, false, b -> b.stats(3, 0F, 0.2F, 0.8F).stack(16));
	public static final DeferredHolder<Item, MFRFoodItem> PIESLICE_APPLE = food("pieslice_apple", 5, 1.0F, false, b -> b.stats(3, 0.8F, 0.2F, 0.5F).eatTime(16).alwaysEdible());
	public static final DeferredHolder<Item, MFRFoodItem> PIESLICE_BERRY = food("pieslice_berry", 5, 1.0F, false, b -> b.stats(3, 1F, 0F, 0.5F).eatTime(16).alwaysEdible());
	// tier 4-6: advanced baking
	public static final DeferredHolder<Item, MFRFoodItem> PIESLICE_SHEPARDS = food("pieslice_shepards", 10, 1.0F, false, b -> b.stats(4, 0F, 0.5F, 0.7F).rarity(MFRRarity.UNCOMMON));
	public static final DeferredHolder<Item, MFRFoodItem> CAKE_SLICE = food("cake_slice", 5, 0.8F, false, b -> b.stats(3, 1F, 0F, 1F).eatTime(16).alwaysEdible().stack(4));
	public static final DeferredHolder<Item, MFRFoodItem> CARROTCAKE_SLICE = food("carrotcake_slice", 6, 0.8F, false, b -> b.stats(4, 1F, 0F, 0.8F).eatTime(16).alwaysEdible().stack(4));
	public static final DeferredHolder<Item, MFRFoodItem> CHOCCAKE_SLICE = food("choccake_slice", 6, 0.8F, false, b -> b.stats(4, 1F, 0F, 1.2F).eatTime(16).alwaysEdible().stack(4));
	public static final DeferredHolder<Item, MFRFoodItem> BFCAKE_SLICE = food("bfcake_slice", 7, 1.0F, false, b -> b.stats(5, 1F, 0F, 1.3F).eatTime(16).alwaysEdible().stack(4).rarity(MFRRarity.UNCOMMON));
	public static final DeferredHolder<Item, MFRFoodItem> ECLAIR_UNICED = food("eclair_uniced", 5, 1.0F, false, b -> b.stats(5, 0.3F, 0F, 0.4F).eatTime(16).alwaysEdible());
	public static final DeferredHolder<Item, MFRFoodItem> ECLAIR_EMPTY = food("eclair_empty", 5, 1.0F, false, b -> b.stats(5, 0.5F, 0F, 0.6F).eatTime(16).alwaysEdible());
	public static final DeferredHolder<Item, MultiFoodItem> ECLAIR = multiFood("eclair", 4, 7, 1.0F, b -> b.stats(5, 1F, 0F, 1.5F).eatTime(16).alwaysEdible().rarity(MFRRarity.UNCOMMON));
	// ingredients and containers
	public static final DeferredHolder<Item, Item> CAKE_TIN = simple("cake_tin", MFRTab.FOOD);
	public static final DeferredHolder<Item, Item> PIE_TRAY_UNCOOKED = simple("pie_tray_uncooked", MFRTab.FOOD);
	public static final DeferredHolder<Item, Item> PIE_TRAY = simple("pie_tray", MFRTab.FOOD);
	public static final DeferredHolder<Item, MFRItem> ICING = foodPart("icing", CLAY_POT);
	public static final DeferredHolder<Item, MFRItem> CUSTARD = foodPart("custard", CLAY_POT);
	public static final DeferredHolder<Item, MFRItem> COCA_POWDER = foodPart("coca_powder", CLAY_POT);
	public static final DeferredHolder<Item, MFRItem> CHOCOLATE = foodPart("chocolate", CLAY_POT);
	public static final DeferredHolder<Item, MFRItem> CHOC_CHIPS = foodPart("choc_chips", CLAY_POT);
	public static final DeferredHolder<Item, MFRFoodItem> BERRIES = food("berries", 2, 0.5F, false, b -> b.eatTime(10).restore(10F).repeatPenalty().alwaysEdible());
	public static final DeferredHolder<Item, MFRFoodItem> BERRIES_JUICY = food("berries_juicy", 3, 0.5F, false, b -> b.eatTime(10).restore(25F).repeatPenalty().alwaysEdible().curesPoison().rarity(MFRRarity.UNCOMMON));
	public static final DeferredHolder<Item, MFRItem> SWEETROLL_RAW = unfinished("sweetroll_raw", 64, null);
	public static final DeferredHolder<Item, MFRItem> ECLAIR_RAW = unfinished("eclair_raw", 64, null);
	public static final DeferredHolder<Item, MFRItem> CAKE_RAW = unfinished("cake_raw", 1, null);
	public static final DeferredHolder<Item, MFRItem> CAKE_SIMPLE_RAW = unfinished("cake_simple_raw", 1, null);
	public static final DeferredHolder<Item, MFRItem> CAKE_CARROT_RAW = unfinished("cake_carrot_raw", 1, null);
	public static final DeferredHolder<Item, MFRItem> CAKE_CHOC_RAW = unfinished("cake_choc_raw", 1, null);
	public static final DeferredHolder<Item, MFRItem> CAKE_BF_RAW = unfinished("cake_bf_raw", 1, null);
	public static final DeferredHolder<Item, MFRItem> CAKE_UNICED = unfinished("cake_uniced", 1, CAKE_TIN);
	public static final DeferredHolder<Item, MFRItem> CAKE_SIMPLE_UNICED = unfinished("cake_simple_uniced", 1, CAKE_TIN);
	public static final DeferredHolder<Item, MFRItem> CAKE_CARROT_UNICED = unfinished("cake_carrot_uniced", 1, CAKE_TIN);
	public static final DeferredHolder<Item, MFRItem> CAKE_CHOC_UNICED = unfinished("cake_choc_uniced", 1, CAKE_TIN);
	public static final DeferredHolder<Item, MFRItem> CAKE_BF_UNICED = unfinished("cake_bf_uniced", 1, CAKE_TIN);
	public static final DeferredHolder<Item, MFRItem> PIE_MEAT_UNCOOKED = unfinished("pie_meat_uncooked", 1, null);
	public static final DeferredHolder<Item, MFRItem> PIE_APPLE_UNCOOKED = unfinished("pie_apple_uncooked", 1, null);
	public static final DeferredHolder<Item, MFRItem> PIE_BERRY_UNCOOKED = unfinished("pie_berry_uncooked", 1, null);
	public static final DeferredHolder<Item, MFRItem> PIE_SHEPARD_UNCOOKED = unfinished("pie_shepard_uncooked", 1, null);
	public static final DeferredHolder<Item, MFRItem> PIE_PUMPKIN_UNCOOKED = unfinished("pie_pumpkin_uncooked", 1, null);
	public static final DeferredHolder<Item, MFRItem> PIE_MEAT_COOKED = unfinished("pie_meat_cooked", 1, PIE_TRAY);
	public static final DeferredHolder<Item, MFRItem> PIE_APPLE_COOKED = unfinished("pie_apple_cooked", 1, PIE_TRAY);
	public static final DeferredHolder<Item, MFRItem> PIE_BERRY_COOKED = unfinished("pie_berry_cooked", 1, PIE_TRAY);
	public static final DeferredHolder<Item, MFRItem> PIE_SHEPARD_COOKED = unfinished("pie_shepard_cooked", 1, PIE_TRAY);
	public static final DeferredHolder<Item, MFRItem> PIE_PUMPKIN_COOKED = unfinished("pie_pumpkin_cooked", 1, PIE_TRAY);
	public static final DeferredHolder<Item, MFRItem> SALT = foodPart("salt", CLAY_POT);
	public static final DeferredHolder<Item, MFRItem> SUGAR_POT = foodPart("sugar_pot", CLAY_POT);
	public static final DeferredHolder<Item, Item> BOWL_WATER_SALT = simple("bowl_water_salt", MFRTab.FOOD);
	public static final DeferredHolder<Item, MFRItem> DOUGH = unfinished("dough", 64, null);
	public static final DeferredHolder<Item, MFRItem> PASTRY = unfinished("pastry", 64, null);
	public static final DeferredHolder<Item, MFRItem> RAW_BREAD = unfinished("raw_bread", 64, null);
	public static final DeferredHolder<Item, JugItem> JUG_EMPTY = jug("jug_empty", JugItem.Contents.EMPTY, null);
	public static final DeferredHolder<Item, Item> JUG_UNCOOKED = simple("jug_uncooked", MFRTab.FOOD);
	public static final DeferredHolder<Item, JugItem> JUG_WATER = jug("jug_water", JugItem.Contents.WATER, JUG_EMPTY);
	public static final DeferredHolder<Item, JugItem> JUG_MILK = jug("jug_milk", JugItem.Contents.MILK, JUG_EMPTY);
	/** Plant oil for refined timber (1.12.2 "jug_plant_oil", not drinkable) */
	public static final DeferredHolder<Item, MFRItem> JUG_PLANT_OIL = unfinished("jug_plant_oil", 16, JUG_EMPTY);
	/** Set down like a component: keeps an emptied pile standing, so pipes and hoppers can keep filling it (M9c) */
	public static final DeferredHolder<Item, Item> PERSISTENT_COMPONENT_FLAG = simple("persistent_component_flag", MFRTab.UTILITY);
	public static final DeferredHolder<Item, BurntFoodItem> BURNT_FOOD = burnt("burnt_food", null);
	public static final DeferredHolder<Item, BurntFoodItem> BURNT_POT = burnt("burnt_pot", CLAY_POT);
	public static final DeferredHolder<Item, BurntFoodItem> BURNT_PIE = burnt("burnt_pie", PIE_TRAY);
	public static final DeferredHolder<Item, BurntFoodItem> BURNT_CAKE = burnt("burnt_cake", CAKE_TIN);
	// bandages
	public static final DeferredHolder<Item, BandageItem> BANDAGE_CRUDE = bandage("bandage_crude", 5F);
	public static final DeferredHolder<Item, BandageItem> BANDAGE_WOOL = bandage("bandage_wool", 8F);
	public static final DeferredHolder<Item, BandageItem> BANDAGE_TOUGH = bandage("bandage_tough", 12F);

	public static final DeferredHolder<Item, WashClothItem> WASH_CLOTH_WOOL = register("wash_cloth_wool",
			() -> new WashClothItem(new Item.Properties(), 1), MFRTab.CRAFT_TOOLS);

	// ------------------------------------------------------------------ armour (M5c)

	public static final DeferredHolder<Item, MFRArmourItem> HIDE_HELMET = leatherArmour("hide_helmet", ArmorItem.Type.HELMET, LeatherArmour.HIDE);
	public static final DeferredHolder<Item, MFRArmourItem> HIDE_CHESTPLATE = leatherArmour("hide_chestplate", ArmorItem.Type.CHESTPLATE, LeatherArmour.HIDE);
	public static final DeferredHolder<Item, MFRArmourItem> HIDE_LEGGINGS = leatherArmour("hide_leggings", ArmorItem.Type.LEGGINGS, LeatherArmour.HIDE);
	public static final DeferredHolder<Item, MFRArmourItem> HIDE_BOOTS = leatherArmour("hide_boots", ArmorItem.Type.BOOTS, LeatherArmour.HIDE);
	public static final DeferredHolder<Item, MFRArmourItem> ROUGH_LEATHER_HELMET = leatherArmour("rough_leather_helmet", ArmorItem.Type.HELMET, LeatherArmour.ROUGH_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> ROUGH_LEATHER_CHESTPLATE = leatherArmour("rough_leather_chestplate", ArmorItem.Type.CHESTPLATE, LeatherArmour.ROUGH_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> ROUGH_LEATHER_LEGGINGS = leatherArmour("rough_leather_leggings", ArmorItem.Type.LEGGINGS, LeatherArmour.ROUGH_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> ROUGH_LEATHER_BOOTS = leatherArmour("rough_leather_boots", ArmorItem.Type.BOOTS, LeatherArmour.ROUGH_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STRONG_LEATHER_HELMET = leatherArmour("strong_leather_helmet", ArmorItem.Type.HELMET, LeatherArmour.STRONG_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STRONG_LEATHER_CHESTPLATE = leatherArmour("strong_leather_chestplate", ArmorItem.Type.CHESTPLATE, LeatherArmour.STRONG_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STRONG_LEATHER_LEGGINGS = leatherArmour("strong_leather_leggings", ArmorItem.Type.LEGGINGS, LeatherArmour.STRONG_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STRONG_LEATHER_BOOTS = leatherArmour("strong_leather_boots", ArmorItem.Type.BOOTS, LeatherArmour.STRONG_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> PADDED_HELMET = leatherArmour("padded_helmet", ArmorItem.Type.HELMET, LeatherArmour.PADDED);
	public static final DeferredHolder<Item, MFRArmourItem> PADDED_CHESTPLATE = leatherArmour("padded_chestplate", ArmorItem.Type.CHESTPLATE, LeatherArmour.PADDED);
	public static final DeferredHolder<Item, MFRArmourItem> PADDED_LEGGINGS = leatherArmour("padded_leggings", ArmorItem.Type.LEGGINGS, LeatherArmour.PADDED);
	public static final DeferredHolder<Item, MFRArmourItem> PADDED_BOOTS = leatherArmour("padded_boots", ArmorItem.Type.BOOTS, LeatherArmour.PADDED);
	public static final DeferredHolder<Item, MFRArmourItem> STUD_LEATHER_HELMET = leatherArmour("stud_leather_helmet", ArmorItem.Type.HELMET, LeatherArmour.STUD_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STUD_LEATHER_CHESTPLATE = leatherArmour("stud_leather_chestplate", ArmorItem.Type.CHESTPLATE, LeatherArmour.STUD_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STUD_LEATHER_LEGGINGS = leatherArmour("stud_leather_leggings", ArmorItem.Type.LEGGINGS, LeatherArmour.STUD_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STUD_LEATHER_BOOTS = leatherArmour("stud_leather_boots", ArmorItem.Type.BOOTS, LeatherArmour.STUD_LEATHER);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SCALE_HELMET = metalArmour("standard_scale_helmet", ArmorItem.Type.HELMET, ArmourDesign.SCALEMAIL, "standard", "scale_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SCALE_CHESTPLATE = metalArmour("standard_scale_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.SCALEMAIL, "standard", "scale_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SCALE_LEGGINGS = metalArmour("standard_scale_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.SCALEMAIL, "standard", "scale_layer_2", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SCALE_BOOTS = metalArmour("standard_scale_boots", ArmorItem.Type.BOOTS, ArmourDesign.SCALEMAIL, "standard", "scale_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_CHAIN_HELMET = metalArmour("standard_chain_helmet", ArmorItem.Type.HELMET, ArmourDesign.CHAINMAIL, "standard", "chain_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_CHAIN_CHESTPLATE = metalArmour("standard_chain_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.CHAINMAIL, "standard", "chain_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_CHAIN_LEGGINGS = metalArmour("standard_chain_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.CHAINMAIL, "standard", "chain_layer_2", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_CHAIN_BOOTS = metalArmour("standard_chain_boots", ArmorItem.Type.BOOTS, ArmourDesign.CHAINMAIL, "standard", "chain_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SPLINT_HELMET = metalArmour("standard_splint_helmet", ArmorItem.Type.HELMET, ArmourDesign.SPLINTMAIL, "standard", "splint_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SPLINT_CHESTPLATE = metalArmour("standard_splint_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.SPLINTMAIL, "standard", "splint_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SPLINT_LEGGINGS = metalArmour("standard_splint_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.SPLINTMAIL, "standard", "splint_layer_2", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_SPLINT_BOOTS = metalArmour("standard_splint_boots", ArmorItem.Type.BOOTS, ArmourDesign.SPLINTMAIL, "standard", "splint_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_PLATE_HELMET = metalArmour("standard_plate_helmet", ArmorItem.Type.HELMET, ArmourDesign.FIELDPLATE, "standard", "plate_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_PLATE_CHESTPLATE = metalArmour("standard_plate_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.FIELDPLATE, "standard", "plate_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_PLATE_LEGGINGS = metalArmour("standard_plate_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.FIELDPLATE, "standard", "plate_layer_2", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> STANDARD_PLATE_BOOTS = metalArmour("standard_plate_boots", ArmorItem.Type.BOOTS, ArmourDesign.FIELDPLATE, "standard", "plate_layer_1", 1F, MFRTab.ARMOUR);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SCALE_HELMET = metalArmour("ornate_scale_helmet", ArmorItem.Type.HELMET, ArmourDesign.SCALEMAIL, "ornate", "scale_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SCALE_CHESTPLATE = metalArmour("ornate_scale_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.SCALEMAIL, "ornate", "scale_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SCALE_LEGGINGS = metalArmour("ornate_scale_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.SCALEMAIL, "ornate", "scale_layer_2", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SCALE_BOOTS = metalArmour("ornate_scale_boots", ArmorItem.Type.BOOTS, ArmourDesign.SCALEMAIL, "ornate", "scale_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_CHAIN_HELMET = metalArmour("ornate_chain_helmet", ArmorItem.Type.HELMET, ArmourDesign.CHAINMAIL, "ornate", "chain_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_CHAIN_CHESTPLATE = metalArmour("ornate_chain_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.CHAINMAIL, "ornate", "chain_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_CHAIN_LEGGINGS = metalArmour("ornate_chain_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.CHAINMAIL, "ornate", "chain_layer_2", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_CHAIN_BOOTS = metalArmour("ornate_chain_boots", ArmorItem.Type.BOOTS, ArmourDesign.CHAINMAIL, "ornate", "chain_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SPLINT_HELMET = metalArmour("ornate_splint_helmet", ArmorItem.Type.HELMET, ArmourDesign.SPLINTMAIL, "ornate", "splint_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SPLINT_CHESTPLATE = metalArmour("ornate_splint_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.SPLINTMAIL, "ornate", "splint_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SPLINT_LEGGINGS = metalArmour("ornate_splint_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.SPLINTMAIL, "ornate", "splint_layer_2", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_SPLINT_BOOTS = metalArmour("ornate_splint_boots", ArmorItem.Type.BOOTS, ArmourDesign.SPLINTMAIL, "ornate", "splint_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_PLATE_HELMET = metalArmour("ornate_plate_helmet", ArmorItem.Type.HELMET, ArmourDesign.FIELDPLATE, "ornate", "plate_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_PLATE_CHESTPLATE = metalArmour("ornate_plate_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.FIELDPLATE, "ornate", "plate_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_PLATE_LEGGINGS = metalArmour("ornate_plate_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.FIELDPLATE, "ornate", "plate_layer_2", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> ORNATE_PLATE_BOOTS = metalArmour("ornate_plate_boots", ArmorItem.Type.BOOTS, ArmourDesign.FIELDPLATE, "ornate", "plate_layer_1", 0.8F, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SCALE_HELMET = metalArmour("dragonforged_scale_helmet", ArmorItem.Type.HELMET, ArmourDesign.SCALEMAIL, "dragonforged", "scale_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SCALE_CHESTPLATE = metalArmour("dragonforged_scale_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.SCALEMAIL, "dragonforged", "scale_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SCALE_LEGGINGS = metalArmour("dragonforged_scale_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.SCALEMAIL, "dragonforged", "scale_layer_2", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SCALE_BOOTS = metalArmour("dragonforged_scale_boots", ArmorItem.Type.BOOTS, ArmourDesign.SCALEMAIL, "dragonforged", "scale_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_CHAIN_HELMET = metalArmour("dragonforged_chain_helmet", ArmorItem.Type.HELMET, ArmourDesign.CHAINMAIL, "dragonforged", "chain_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_CHAIN_CHESTPLATE = metalArmour("dragonforged_chain_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.CHAINMAIL, "dragonforged", "chain_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_CHAIN_LEGGINGS = metalArmour("dragonforged_chain_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.CHAINMAIL, "dragonforged", "chain_layer_2", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_CHAIN_BOOTS = metalArmour("dragonforged_chain_boots", ArmorItem.Type.BOOTS, ArmourDesign.CHAINMAIL, "dragonforged", "chain_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SPLINT_HELMET = metalArmour("dragonforged_splint_helmet", ArmorItem.Type.HELMET, ArmourDesign.SPLINTMAIL, "dragonforged", "splint_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SPLINT_CHESTPLATE = metalArmour("dragonforged_splint_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.SPLINTMAIL, "dragonforged", "splint_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SPLINT_LEGGINGS = metalArmour("dragonforged_splint_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.SPLINTMAIL, "dragonforged", "splint_layer_2", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_SPLINT_BOOTS = metalArmour("dragonforged_splint_boots", ArmorItem.Type.BOOTS, ArmourDesign.SPLINTMAIL, "dragonforged", "splint_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_PLATE_HELMET = metalArmour("dragonforged_plate_helmet", ArmorItem.Type.HELMET, ArmourDesign.FIELDPLATE, "dragonforged", "plate_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_PLATE_CHESTPLATE = metalArmour("dragonforged_plate_chestplate", ArmorItem.Type.CHESTPLATE, ArmourDesign.FIELDPLATE, "dragonforged", "plate_layer_1", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_PLATE_LEGGINGS = metalArmour("dragonforged_plate_leggings", ArmorItem.Type.LEGGINGS, ArmourDesign.FIELDPLATE, "dragonforged", "plate_layer_2", 1.2F, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArmourItem> DRAGONFORGED_PLATE_BOOTS = metalArmour("dragonforged_plate_boots", ArmorItem.Type.BOOTS, ArmourDesign.FIELDPLATE, "dragonforged", "plate_layer_1", 1.2F, MFRTab.DRAGONFORGED);

	// ------------------------------------------------------------------ archery (M7a)
	public static final DeferredHolder<Item, MFRBowItem> STANDARD_BOW = bow("standard_bow", WeaponDesign.STANDARD, MFRTab.ARCHERY);
	public static final DeferredHolder<Item, MFRBowItem> ORNATE_BOW = bow("ornate_bow", WeaponDesign.ORNATE, MFRTab.ORNATE);
	public static final DeferredHolder<Item, MFRBowItem> DRAGONFORGED_BOW = bow("dragonforged_bow", WeaponDesign.DRAGONFORGED, MFRTab.DRAGONFORGED);
	public static final DeferredHolder<Item, MFRArrowItem> STANDARD_ARROW = arrow("standard_arrow", ArrowType.NORMAL, 16);
	public static final DeferredHolder<Item, MFRArrowItem> STANDARD_ARROW_BODKIN = arrow("standard_arrow_bodkin", ArrowType.BODKIN, 16);
	public static final DeferredHolder<Item, MFRArrowItem> STANDARD_ARROW_BROAD = arrow("standard_arrow_broad", ArrowType.BROADHEAD, 16);
	public static final DeferredHolder<Item, MFRArrowItem> STANDARD_BOLT = arrow("standard_bolt", ArrowType.BOLT, 20);
	public static final DeferredHolder<Item, CrossbowItem> CROSSBOW_CUSTOM = crossbow("crossbow_custom");
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_STOCK_WOOD = crossbowPart("crossbow_stock_wood", CrossbowPartItem.Slot.STOCK,
			p -> p.speed(1F).recoil(0F));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_STOCK_IRON = crossbowPart("crossbow_stock_iron", CrossbowPartItem.Slot.STOCK,
			p -> p.speed(1F).recoil(-2F).durability(150));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_HANDLE_WOOD = crossbowPart("crossbow_handle_wood", CrossbowPartItem.Slot.STOCK,
			p -> p.speed(0.5F).recoil(2F).spread(1F).handCrossbow());
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_ARMS_BASIC = crossbowPart("crossbow_arms_basic", CrossbowPartItem.Slot.MECHANISM,
			p -> p.power(1F).speed(0.5F).recoil(4F).spread(1F).unnamed());
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_ARMS_LIGHT = crossbowPart("crossbow_arms_light", CrossbowPartItem.Slot.MECHANISM,
			p -> p.power(0.85F).speed(0.25F).recoil(2F).spread(0.5F));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_ARMS_HEAVY = crossbowPart("crossbow_arms_heavy", CrossbowPartItem.Slot.MECHANISM,
			p -> p.power(1.15F).speed(1F).recoil(8F).spread(2F));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_ARMS_ADVANCED = crossbowPart("crossbow_arms_advanced", CrossbowPartItem.Slot.MECHANISM,
			p -> p.power(1.15F).speed(1F).recoil(6F).spread(0.25F).durability(150));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_BAYONET = crossbowPart("crossbow_bayonet", CrossbowPartItem.Slot.MUZZLE,
			p -> p.bash(4F).recoil(-1F).speed(0.5F));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_AMMO = crossbowPart("crossbow_ammo", CrossbowPartItem.Slot.MOD,
			p -> p.capacity(5).spread(2F));
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_SCOPE = crossbowPart("crossbow_scope", CrossbowPartItem.Slot.MOD,
			p -> p.zoom(0.75F));
	/** Only drawn on crossbows, kept out of the creative tabs */
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_STRING_UNLOADED = ITEMS.register("crossbow_string_unloaded",
			() -> new CrossbowPartItem(new Item.Properties(), CrossbowPartItem.Slot.STRING));
	/** Only drawn on crossbows, kept out of the creative tabs */
	public static final DeferredHolder<Item, CrossbowPartItem> CROSSBOW_STRING_LOADED = ITEMS.register("crossbow_string_loaded",
			() -> new CrossbowPartItem(new Item.Properties(), CrossbowPartItem.Slot.STRING));

	// ------------------------------------------------------------------ bombs (M7b)
	public static final DeferredHolder<Item, EngineerToolsItem> ENGIN_ANVIL_TOOLS = register("engin_anvil_tools",
			() -> new EngineerToolsItem(new Item.Properties()), MFRTab.CRAFT_TOOLS);
	public static final DeferredHolder<Item, BombComponentItem> BLACKPOWDER = bombPart("blackpowder", MFRRarity.COMMON, BombComponentItem.Type.POWDER, "black_powder", true);
	public static final DeferredHolder<Item, BombComponentItem> BLACKPOWDER_ADVANCED = bombPart("blackpowder_advanced", MFRRarity.UNCOMMON, BombComponentItem.Type.POWDER, "advanced_black_powder", true);
	public static final DeferredHolder<Item, BombComponentItem> SHRAPNEL = bombPart("shrapnel", MFRRarity.COMMON, BombComponentItem.Type.FILLING, "shrapnel", true);
	public static final DeferredHolder<Item, BombComponentItem> MAGMA_CREAM_REFINED = bombPart("magma_cream_refined", MFRRarity.UNCOMMON, BombComponentItem.Type.FILLING, "fire", true);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_FUSE = bombPart("bomb_fuse", MFRRarity.COMMON, BombComponentItem.Type.FUSE, "basic", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_FUSE_LONG = bombPart("bomb_fuse_long", MFRRarity.COMMON, BombComponentItem.Type.FUSE, "long", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_CASING_CERAMIC = bombPart("bomb_casing_ceramic", MFRRarity.COMMON, BombComponentItem.Type.BOMB_CASE, "ceramic", false);
	public static final DeferredHolder<Item, BombComponentItem> MINE_CASING_CERAMIC = bombPart("mine_casing_ceramic", MFRRarity.COMMON, BombComponentItem.Type.MINE_CASE, "ceramic", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_CASING_IRON = bombPart("bomb_casing_iron", MFRRarity.COMMON, BombComponentItem.Type.BOMB_CASE, "iron", false);
	public static final DeferredHolder<Item, BombComponentItem> MINE_CASING_IRON = bombPart("mine_casing_iron", MFRRarity.COMMON, BombComponentItem.Type.MINE_CASE, "iron", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_CASING_OBSIDIAN = bombPart("bomb_casing_obsidian", MFRRarity.UNCOMMON, BombComponentItem.Type.BOMB_CASE, "obsidian", false);
	public static final DeferredHolder<Item, BombComponentItem> MINE_CASING_OBSIDIAN = bombPart("mine_casing_obsidian", MFRRarity.UNCOMMON, BombComponentItem.Type.MINE_CASE, "obsidian", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_CASING_CRYSTAL = bombPart("bomb_casing_crystal", MFRRarity.UNCOMMON, BombComponentItem.Type.BOMB_CASE, "crystal", false);
	public static final DeferredHolder<Item, BombComponentItem> MINE_CASING_CRYSTAL = bombPart("mine_casing_crystal", MFRRarity.UNCOMMON, BombComponentItem.Type.MINE_CASE, "crystal", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_CASING_ARROW = bombPart("bomb_casing_arrow", MFRRarity.UNCOMMON, BombComponentItem.Type.ARROW_CASE, "arrow", false);
	public static final DeferredHolder<Item, BombComponentItem> BOMB_CASING_BOLT = bombPart("bomb_casing_bolt", MFRRarity.UNCOMMON, BombComponentItem.Type.BOLT_CASE, "ceramic", false);
	public static final DeferredHolder<Item, BombItem> BOMB_CRUDE = register("bomb_crude", () -> new BombItem.Crude(new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, BombItem> BOMB_CUSTOM = register("bomb_custom", () -> new BombItem(new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, MineItem> MINE_CUSTOM = register("mine_custom", () -> new MineItem(new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, ExplodingArrowItem> EXPLODING_ARROW = register("exploding_arrow",
			() -> new ExplodingArrowItem(new Item.Properties().stacksTo(16), ArrowType.EXPLOSIVE), MFRTab.GADGETS);
	public static final DeferredHolder<Item, ExplodingArrowItem> EXPLODING_BOLT = register("exploding_bolt",
			() -> new ExplodingArrowItem(new Item.Properties().stacksTo(20), ArrowType.EXPLOSIVE_BOLT), MFRTab.GADGETS);

	// ------------------------------------------------------------------ gadgets (M7c)
	public static final DeferredHolder<Item, minefantasy.mfr.gadget.TinderboxItem> TINDERBOX = register("tinderbox",
			() -> new minefantasy.mfr.gadget.TinderboxItem(new Item.Properties(), 0.5F, 100), MFRTab.GADGETS);
	/** Stone-age fire starter: one spark in ten catches (1.12.2 ItemLighter "dryrocks") */
	public static final DeferredHolder<Item, minefantasy.mfr.gadget.TinderboxItem> DRY_ROCKS = register("dryrocks",
			() -> new minefantasy.mfr.gadget.TinderboxItem(new Item.Properties(), 0.1F, 16), MFRTab.PRIMITIVE);
	/** Refines timber at the carpenter and planks, stairs and slabs in the world, with plant oil (MFR-008) */
	public static final DeferredHolder<Item, CrafterToolItem> PAINT_BRUSH = register("paint_brush",
			() -> new CrafterToolItem(new Item.Properties().durability(256), Tool.BRUSH, CustomMaterialType.NONE, false,
					CrafterToolItem.Efficiency.HARDNESS, 0, 2F, 0F, 0F, MFRRarity.COMMON), MFRTab.CRAFT_TOOLS);
	public static final DeferredHolder<Item, minefantasy.mfr.gadget.SpyglassItem> SPYGLASS = register("spyglass",
			() -> new minefantasy.mfr.gadget.SpyglassItem(new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, minefantasy.mfr.gadget.ClimbingPickItem> CLIMBING_PICK_BASIC = register("climbing_pick_basic",
			() -> new minefantasy.mfr.gadget.ClimbingPickItem(net.minecraft.world.item.Tiers.IRON, new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, minefantasy.mfr.gadget.ParachuteItem> PARACHUTE = register("parachute",
			() -> new minefantasy.mfr.gadget.ParachuteItem(new Item.Properties()), MFRTab.GADGETS);
	public static final DeferredHolder<Item, Item> SYRINGE_EMPTY = simple("syringe_empty", MFRTab.GADGETS);
	public static final DeferredHolder<Item, minefantasy.mfr.gadget.SyringeItem> SYRINGE = register("syringe",
			() -> new minefantasy.mfr.gadget.SyringeItem(new Item.Properties()), MFRTab.GADGETS);

	// ------------------------------------------------------------------ cogwork (M7d)
	public static final DeferredHolder<Item, Item> COGWORK_ARMOUR = register("cogwork_armour",
			() -> new minefantasy.mfr.cogwork.CogworkArmourItem(new Item.Properties()), MFRTab.GADGETS);

	// ------------------------------------------------------------------ mobs and loot (M8a)
	public static final DeferredHolder<Item, minefantasy.mfr.item.LootSackItem> LOOT_SACK_COMMON = lootSack("loot_sack_common", 0);
	public static final DeferredHolder<Item, minefantasy.mfr.item.LootSackItem> LOOT_SACK_VALUABLE = lootSack("loot_sack_valuable", 1);
	public static final DeferredHolder<Item, minefantasy.mfr.item.LootSackItem> LOOT_SACK_EXQUISITE = lootSack("loot_sack_exquisite", 2);
	public static final DeferredHolder<Item, net.neoforged.neoforge.common.DeferredSpawnEggItem> DRAGON_SPAWN_EGG = spawnEgg("dragon_spawn_egg",
			MFREntities.DRAGON, 0x5A1010, 0xD8A040);
	public static final DeferredHolder<Item, net.neoforged.neoforge.common.DeferredSpawnEggItem> MINOTAUR_SPAWN_EGG = spawnEgg("minotaur_spawn_egg",
			MFREntities.MINOTAUR, 0x4A3020, 0xC8B89A);
	public static final DeferredHolder<Item, net.neoforged.neoforge.common.DeferredSpawnEggItem> HOUND_SPAWN_EGG = spawnEgg("hound_spawn_egg",
			MFREntities.HOUND, 0x6B6B6B, 0x3A2A20);

	// creative: build a structure where you click (M8b)
	public static final DeferredHolder<Item, minefantasy.mfr.world.structure.WorldGenPlacerItem> WORLD_GEN_ANCIENT_FORGE = placer("world_gen_ancient_forge",
			minefantasy.mfr.world.structure.MFRStructureFeature.Kind.ANCIENT_FORGE);
	public static final DeferredHolder<Item, minefantasy.mfr.world.structure.WorldGenPlacerItem> WORLD_GEN_ANCIENT_ALTAR = placer("world_gen_ancient_altar",
			minefantasy.mfr.world.structure.MFRStructureFeature.Kind.ANCIENT_ALTAR);
	public static final DeferredHolder<Item, minefantasy.mfr.world.structure.WorldGenPlacerItem> WORLD_GEN_DWARVEN_STRONGHOLD = placer("world_gen_dwarven_stronghold",
			minefantasy.mfr.world.structure.MFRStructureFeature.Kind.DWARVEN_STRONGHOLD);

	private MFRItems() {}

	private static DeferredHolder<Item, minefantasy.mfr.world.structure.WorldGenPlacerItem> placer(String name, minefantasy.mfr.world.structure.MFRStructureFeature.Kind kind)
	{
		return register(name, () -> new minefantasy.mfr.world.structure.WorldGenPlacerItem(new Item.Properties().stacksTo(1), kind), MFRTab.GADGETS);
	}

	// ------------------------------------------------------------------ helpers

	/** Powders and fillings come in clay pots, which are given back */
	private static DeferredHolder<Item, BombComponentItem> bombPart(String name, MFRRarity rarity, BombComponentItem.Type type, String component, boolean potted)
	{
		return register(name, () -> new BombComponentItem(potted ? new Item.Properties().craftRemainder(CLAY_POT.get()) : new Item.Properties(),
				rarity, type, component), MFRTab.MATERIALS);
	}

	private static DeferredHolder<Item, MFRBowItem> bow(String name, WeaponDesign design, MFRTab tab)
	{
		return register(name, () -> new MFRBowItem(new Item.Properties(), design,
				design == WeaponDesign.STANDARD ? MFRRarity.COMMON : MFRRarity.UNCOMMON), tab);
	}

	private static DeferredHolder<Item, MFRArrowItem> arrow(String name, ArrowType type, int stackSize)
	{
		return register(name, () -> new MFRArrowItem(new Item.Properties().stacksTo(stackSize), type), MFRTab.ARCHERY);
	}

	private static DeferredHolder<Item, CrossbowItem> crossbow(String name)
	{
		return register(name, () -> new CrossbowItem(new Item.Properties()), MFRTab.GADGETS);
	}

	private static DeferredHolder<Item, CrossbowPartItem> crossbowPart(String name, CrossbowPartItem.Slot slot, UnaryOperator<CrossbowPartItem> stats)
	{
		return register(name, () -> stats.apply(new CrossbowPartItem(new Item.Properties(), slot)), MFRTab.GADGETS);
	}

	private static DeferredHolder<Item, minefantasy.mfr.item.LootSackItem> lootSack(String name, int tier)
	{
		return register(name, () -> new minefantasy.mfr.item.LootSackItem(new Item.Properties(), tier), MFRTab.GADGETS);
	}

	private static DeferredHolder<Item, net.neoforged.neoforge.common.DeferredSpawnEggItem> spawnEgg(String name,
			Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, int background, int spots)
	{
		return register(name, () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(type, background, spots, new Item.Properties()), MFRTab.GADGETS);
	}

	public static <T extends Item> DeferredHolder<Item, T> register(String name, Supplier<T> item, MFRTab tab)
	{
		DeferredHolder<Item, T> object = ITEMS.register(name, item);
		BY_TAB.computeIfAbsent(tab, t -> new ArrayList<>()).add(object);
		return object;
	}

	private static DeferredHolder<Item, Item> simple(String name, MFRTab tab)
	{
		return simple(name, tab, MFRRarity.COMMON);
	}

	private static DeferredHolder<Item, Item> simple(String name, MFRTab tab, MFRRarity rarity)
	{
		return register(name, () -> new MFRItem(new Item.Properties(), rarity), tab);
	}

	private static DeferredHolder<Item, MaterialComponentItem> metal(String name, float units)
	{
		return register(name, () -> new MaterialComponentItem(new Item.Properties(), CustomMaterialType.METAL_MATERIAL, units), MFRTab.MATERIALS);
	}

	private static DeferredHolder<Item, MaterialComponentItem> wood(String name, float units)
	{
		return register(name, () -> new MaterialComponentItem(new Item.Properties(), CustomMaterialType.WOOD_MATERIAL, units), MFRTab.MATERIALS);
	}

	private static DeferredHolder<Item, CrafterToolItem> fixedTool(String name, Tool tool, int durability, float damage, float speed)
	{
		return register(name, () -> new CrafterToolItem(new Item.Properties().durability(durability), tool, CustomMaterialType.NONE,
				false, CrafterToolItem.Efficiency.SHARPNESS, 0, 2F, damage, speed, MFRRarity.POOR), MFRTab.PRIMITIVE);
	}

	private static DeferredHolder<Item, CrafterToolItem> metalTool(String name, Tool tool, boolean haft, float damage, float speed)
	{
		return metalTool(name, tool, haft, damage, speed, MFRTab.CRAFT_TOOLS);
	}

	private static DeferredHolder<Item, CrafterToolItem> metalTool(String name, Tool tool, boolean haft, float damage, float speed, MFRTab tab)
	{
		return register(name, () -> new CrafterToolItem(new Item.Properties().durability(250), tool, CustomMaterialType.METAL_MATERIAL,
				haft, CrafterToolItem.Efficiency.SHARPNESS, 0, 2F, damage, speed, MFRRarity.COMMON), tab);
	}

	private static DeferredHolder<Item, MFRFoodItem> food(String name, int hunger, float saturation, boolean meat)
	{
		return food(name, hunger, saturation, meat, b -> b);
	}

	private static DeferredHolder<Item, MFRFoodItem> food(String name, int hunger, float saturation, boolean meat, UnaryOperator<FoodBuilder> settings)
	{
		return register(name, () -> new MFRFoodItem(settings.apply(new FoodBuilder(hunger, saturation, meat))), MFRTab.FOOD);
	}

	private static DeferredHolder<Item, MultiFoodItem> multiFood(String name, int bites, int hunger, float saturation, UnaryOperator<FoodBuilder> settings)
	{
		return register(name, () -> new MultiFoodItem(settings.apply(new FoodBuilder(hunger, saturation, false)), bites), MFRTab.FOOD);
	}

	/** An ingredient that leaves its pot behind when used */
	private static DeferredHolder<Item, MFRItem> foodPart(String name, DeferredHolder<Item, ? extends Item> container)
	{
		return register(name, () -> new MFRItem(new Item.Properties().craftRemainder(container.get())), MFRTab.FOOD);
	}

	/** Half-made food (1.12.2 ItemUnfinishedFood): doughs, raw cakes, pies in their trays */
	private static DeferredHolder<Item, MFRItem> unfinished(String name, int stack, @Nullable DeferredHolder<Item, ? extends Item> container)
	{
		return register(name, () -> {
			Item.Properties properties = new Item.Properties().stacksTo(stack);
			if (container != null)
				properties.craftRemainder(container.get());
			return new MFRItem(properties);
		}, MFRTab.FOOD);
	}

	private static DeferredHolder<Item, JugItem> jug(String name, JugItem.Contents contents, @Nullable DeferredHolder<Item, ? extends Item> container)
	{
		return register(name, () -> {
			Item.Properties properties = new Item.Properties().stacksTo(contents == JugItem.Contents.EMPTY ? 64 : 16);
			if (container != null)
				properties.craftRemainder(container.get());
			return new JugItem(properties, contents);
		}, MFRTab.FOOD);
	}

	private static DeferredHolder<Item, BurntFoodItem> burnt(String name, @Nullable DeferredHolder<Item, ? extends Item> container)
	{
		return register(name, () -> {
			Item.Properties properties = new Item.Properties();
			if (container != null)
				properties.craftRemainder(container.get());
			return new BurntFoodItem(properties);
		}, MFRTab.FOOD);
	}

	private static DeferredHolder<Item, BandageItem> bandage(String name, float healPower)
	{
		return register(name, () -> new BandageItem(new Item.Properties(), healPower), MFRTab.GADGETS);
	}

	private static DeferredHolder<Item, MFRArmourItem> leatherArmour(String name, ArmorItem.Type type, LeatherArmour leather)
	{
		return register(name, () -> new MFRArmourItem(new Item.Properties(), type, leather), MFRTab.ARMOUR);
	}

	/** Ornate armour is rated x0.8, dragonforged x1.2 (1.12.2 ratingMod) */
	private static DeferredHolder<Item, MFRArmourItem> metalArmour(String name, ArmorItem.Type type, ArmourDesign design, String craftDesign,
			String texture, float ratingModifier, MFRTab tab)
	{
		return register(name, () -> new MFRArmourItem(new Item.Properties(), type, design, craftDesign, texture, ratingModifier), tab);
	}

	private static DeferredHolder<Item, WeaponItem> weapon(String name, WeaponType type, WeaponDesign design, float weight, MFRTab tab)
	{
		return register(name, () -> new WeaponItem(new Item.Properties(), type, design, weight,
				design.isForged() ? MFRRarity.COMMON : MFRRarity.POOR), tab);
	}

	private static DeferredHolder<Item, ForgedToolItem> digTool(String name, DigTool kind, boolean custom, float designSpeed, MFRTab tab)
	{
		return register(name, () -> new ForgedToolItem(new Item.Properties(), kind, custom, designSpeed,
				custom ? MFRRarity.COMMON : MFRRarity.POOR), tab);
	}

	/** Spoon and mallet: wooden, 64 uses in 1.12.2, efficiency from the wood's hardness */
	private static DeferredHolder<Item, CrafterToolItem> woodTool(String name, Tool tool)
	{
		return register(name, () -> new CrafterToolItem(new Item.Properties().durability(64), tool, CustomMaterialType.WOOD_MATERIAL,
				false, CrafterToolItem.Efficiency.HARDNESS, 0, 2F, 0F, 0F, MFRRarity.COMMON), MFRTab.CRAFT_TOOLS);
	}

	private static DeferredHolder<Item, SkillBookItem> skillBook(String name, Skill skill, boolean max)
	{
		return register(name, () -> new SkillBookItem(new Item.Properties(), skill, max), MFRTab.GADGETS);
	}

	private static DeferredHolder<Item, JewelItem> jewel(String name, MFRRarity rarity, int studyTime)
	{
		return register(name, () -> new JewelItem(new Item.Properties(), rarity, studyTime), MFRTab.MATERIALS);
	}

	public static List<DeferredHolder<Item, ? extends Item>> inTab(MFRTab tab)
	{
		return BY_TAB.getOrDefault(tab, List.of());
	}

	public static boolean hasTab(MFRTab tab)
	{
		return !inTab(tab).isEmpty();
	}
}
