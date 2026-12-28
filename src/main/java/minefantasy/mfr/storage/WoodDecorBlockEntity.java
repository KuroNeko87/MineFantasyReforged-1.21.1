/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.storage;

import minefantasy.mfr.init.MFRComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.HolderLookup;
import minefantasy.mfr.blockentity.SyncedBlockEntity;
import minefantasy.mfr.material.CustomMaterial;
import minefantasy.mfr.material.CustomMaterialRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A wooden fixture that remembers the wood it was made from (1.12.2 TileEntityWoodDecor): the tool rack and the
 * storage boxes. The wood sets the colour and, for boxes, how much they hold.
 */
public abstract class WoodDecorBlockEntity extends SyncedBlockEntity {

	public static final String SCRAP_WOOD = "scrap_wood";

	private String material = SCRAP_WOOD;

	protected WoodDecorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}

	public CustomMaterial getMaterial()
	{
		CustomMaterial found = CustomMaterialRegistry.getMaterial(material);
		return found != CustomMaterialRegistry.NONE ? found : CustomMaterialRegistry.getMaterial(SCRAP_WOOD);
	}

	public void setMaterial(CustomMaterial material)
	{
		if (material != CustomMaterialRegistry.NONE)
		{
			this.material = material.getName();
			sendUpdate();
		}
	}

	/** Stacks of storage per wood tier (1.12.2 TileEntityWoodDecor.getCapacity) */
	public static int getCapacity(int tier)
	{
		return tier * 4 + 4;
	}

	public int getCapacity()
	{
		return getCapacity(Math.max(0, getMaterial().getTier()));
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.saveAdditional(tag, registries);
		tag.putString("material", material);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.loadAdditional(tag, registries);
		if (tag.contains("material"))
			material = tag.getString("material");
	}

	/** The block's item keeps the wood (its loot table copies this component) */
	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components)
	{
		super.collectImplicitComponents(components);
		components.set(MFRComponents.MATERIALS.get(), new MFRComponents.Materials(java.util.Optional.of(material), java.util.Optional.empty()));
	}

	/** Tinted block models redraw when the wood arrives */
	@Override
	public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries)
	{
		super.onDataPacket(connection, packet, registries);
		if (level != null && level.isClientSide)
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8);
	}
}
