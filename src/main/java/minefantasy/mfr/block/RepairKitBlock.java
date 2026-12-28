/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/


package minefantasy.mfr.block;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.ItemInteractionResult;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.material.MaterialHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A repair kit placed in the world (1.12.2 BlockRepairKit). Use a damaged tool, weapon or armour piece on it: each try
 * may succeed and mend a share of its durability, and a success may use the kit up. Enchanted items need an ornate kit.
 */
public class RepairKitBlock extends HorizontalDirectionalBlock {

	public static final MapCodec<RepairKitBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(propertiesCodec(), Codec.FLOAT.fieldOf("repair_level").forGetter(block -> block.repairLevel), Codec.FLOAT.fieldOf("success_rate").forGetter(block -> block.successRate), Codec.FLOAT.fieldOf("break_chance").forGetter(block -> block.breakChance), Codec.FLOAT.fieldOf("repair_level_enchanted").forGetter(block -> block.repairLevelEnchanted)).apply(instance, RepairKitBlock::new));

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec()
	{
		return CODEC;
	}

	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 6, 15);

	/** Share of max durability mended per success */
	public final float repairLevel;
	/** Chance a try succeeds */
	public final float successRate;
	/** Chance a success uses the kit up */
	public final float breakChance;
	/** Share mended on enchanted items; 0 = enchanted items refused */
	public final float repairLevelEnchanted;

	public RepairKitBlock(Properties properties, float repairLevel, float successRate, float breakChance, float repairLevelEnchanted)
	{
		super(properties);
		this.repairLevel = repairLevel;
		this.successRate = successRate;
		this.breakChance = breakChance;
		this.repairLevelEnchanted = repairLevelEnchanted;
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	public boolean isOrnate()
	{
		return repairLevelEnchanted > 0;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context)
	{
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
	{
		return SHAPE;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack heldStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		return Interactions.item(interact(state, level, pos, player, hand, hit));
	}

	/** The 1.20.1 right click, for each hand */
	private InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		ItemStack held = player.getItemInHand(hand);
		if (!canRepair(held) || (held.isEnchanted() && !isOrnate()))
			return InteractionResult.PASS;
		if (level.isClientSide)
			return InteractionResult.SUCCESS;
		if (level.random.nextFloat() >= successRate)
		{
			level.playSound(null, pos, SoundEvents.WOOL_STEP, SoundSource.BLOCKS, 0.5F, 0.5F);
			return InteractionResult.CONSUME;
		}
		boolean broken = level.random.nextFloat() < breakChance;
		float share = held.isEnchanted() ? repairLevelEnchanted : repairLevel;
		held.setDamageValue(Math.max(0, held.getDamageValue() - (int) (held.getMaxDamage() * share)));
		level.levelEvent(broken ? LevelEvent.SOUND_ANVIL_BROKEN : LevelEvent.SOUND_ANVIL_USED, pos, 0);
		if (broken)
		{
			level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1F, 1F);
			level.removeBlock(pos, false);
		}
		return InteractionResult.CONSUME;
	}

	/** Damaged, and either MineFantasy-made (has a material) or repairable at all in vanilla terms */
	public static boolean canRepair(ItemStack stack)
	{
		if (stack.isEmpty() || !stack.isDamageableItem() || !stack.isDamaged())
			return false;
		return MaterialHelper.getMain(stack) != CustomMaterialRegistry.NONE || stack.getItem().isRepairable(stack);
	}
}
