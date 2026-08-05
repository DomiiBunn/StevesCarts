package vswe.stevescarts.module;

import org.jetbrains.annotations.Nullable;
import vswe.stevescarts.entity.CartEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;

public abstract class CartModule {
	private final ModuleType<?> type;
	private CartEntity entity;
	private int id = -1;

	public CartModule(@Nullable CartEntity entity, ModuleType<?> type) {
		this.type = type;
		this.entity = entity;
	}

	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
	}

	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public boolean isInitialized() {
		return id != -1;
	}

	public final ModuleType<?> getType() {
		return type;
	}

	public void setEntity(CartEntity entity) {
		this.entity = entity;
	}

	public CartEntity getEntity() {
		return entity;
	}

	public void onScreenClose() {
	}

	public void onScreenOpen() {
	}

	public void tick() {
	}

	public boolean canPropel() {
		return false;
	}

	public void onPropel() {
	}

	public boolean shouldMove() {
		return true;
	}

	public void onActivate() {
	}

	protected BlockPos getRailPos() {
		int x = (int) Math.floor(this.getEntity().getX());
		int y = (int) Math.floor(this.getEntity().getY());
		int z = (int) Math.floor(this.getEntity().getZ());
		BlockPos railPos = new BlockPos(x, y, z);
		BlockPos downPos = railPos.below();
		return this.getEntity().level().getBlockState(downPos).is(BlockTags.RAILS) ? downPos : railPos;
	}

	protected boolean checkMovement() {
		return this.getEntity().getDeltaMovement().horizontalDistanceSqr() > 0.0001D && !this.getEntity().isStopped();
	}
}
