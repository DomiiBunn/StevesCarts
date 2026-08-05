package vswe.stevescarts.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.jetbrains.annotations.NotNull;
import vswe.stevescarts.entity.network.CartUpdateModulesPayload;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleGroup;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;
import vswe.stevescarts.module.engine.EngineModule;
import vswe.stevescarts.module.storage.TankModule;
import vswe.stevescarts.screen.CartMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.network.PacketDistributor;

public class CartEntity extends AbstractMinecart implements IEntityWithComplexSpawn {
	private final Int2ObjectMap<CartModule> modules = new Int2ObjectLinkedOpenHashMap<>();
	private final CartFluidHandler fluidHandler = new CartFluidHandler();
	private int stopTicks = 0;
	/** Client-only: last rail-derived render yaw, used as a stable fallback when rail snapping momentarily fails (junctions), to stop the render yaw flickering. */
	private float renderYaw = 0.0f;

	public float getRenderYaw() {
		return renderYaw;
	}

	public void setRenderYaw(float renderYaw) {
		this.renderYaw = renderYaw;
	}

	public CartEntity(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	public CartEntity(Level level, List<ModuleType<?>> types) {
		super(StevesCartsEntities.CART.get(), level);
		for (int i = 0; i < types.size(); i++) {
			modules.put(i, types.get(i).create(this));
		}
	}

	@Override
	public Type getMinecartType() {
		return AbstractMinecart.Type.RIDEABLE;
	}

	public IFluidHandler getFluidHandler() {
		return fluidHandler;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		modules.clear();
		CompoundTag moduleNbts = nbt.getCompound("modules");
		readModuleData(moduleNbts, this.registryAccess());
	}

	public void readModuleData(CompoundTag moduleNbts, HolderLookup.Provider provider) {
		// CompoundTag#getAllKeys() is unordered (a HashMap keyset). The modules map is order-sensitive:
		// getModules() drives the GUI slot layout + slot indices, which MUST match between client and server
		// (built from spawn data) and server-fresh carts (createModuleData inserts in id order). Insert in
		// ascending module-id order so every side reconstructs the same order — otherwise slot indices desync
		// and items land in the wrong slots / can't reach the intended module (e.g. a tank's bucket slot).
		moduleNbts.getAllKeys().stream()
				.sorted(java.util.Comparator.comparingInt(Integer::parseInt))
				.forEach(key -> {
					int id = Integer.parseInt(key);
					CartModule module = ModuleType.fromNbt(moduleNbts.getCompound(key), this, provider);
					modules.put(id, module);
					module.setId(id);
				});
	}

	public ObjectCollection<CartModule> getModules() {
		return this.modules.values();
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		CompoundTag moduleNbts = new CompoundTag();
		writeModuleData(moduleNbts, this.registryAccess());
		nbt.put("modules", moduleNbts);
	}

	public CompoundTag writeModuleData(CompoundTag moduleNbts, HolderLookup.Provider provider) {
		this.modules.forEach((id, module) -> {
			CompoundTag moduleNbt = ModuleType.toNbt(module, provider);
			moduleNbts.put(String.valueOf(id), moduleNbt);
		});
		return moduleNbts;
	}

	@Override
	public void writeSpawnData(RegistryFriendlyByteBuf buf) {
		CompoundTag nbt = new CompoundTag();
		writeModuleData(nbt, this.registryAccess());
		buf.writeNbt(nbt);
	}

	@Override
	public void readSpawnData(RegistryFriendlyByteBuf buf) {
		modules.clear();
		CompoundTag nbt = buf.readNbt();
		if (nbt != null) {
			readModuleData(nbt, this.registryAccess());
		}
	}

	@Override
	public void activateMinecart(int x, int y, int z, boolean powered) {
		for (CartModule minecartModule : this.modules.values()) {
			minecartModule.onActivate();
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (!this.isAlive()) {
			return InteractionResult.PASS;
		}
		if (!player.level().isClientSide && !player.isSpectator() && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.openMenu(new SimpleMenuProvider(
					(id, inv, p) -> new CartMenu(id, inv, this), this.getDisplayName()),
					buf -> buf.writeInt(this.getId()));
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}

	@Override
	protected Item getDropItem() {
		return Items.AIR;
	}

	@Override
	public void destroy(DamageSource damageSource) {
		this.kill();
	}

	public boolean shouldRenderTop() {
		for (CartModule module : this.modules.values()) {
			if (module.getType().shouldRemoveTop()) {
				return false;
			}
		}
		return true;
	}

	public void createModuleData(List<CartModule> read) {
		for (CartModule module : read) {
			modules.put(nextId(), module);
		}
	}

	public int nextId() {
		for (int i = 0;; i++) {
			if (!modules.containsKey(i)) {
				return i;
			}
		}
	}

	@Override
	protected void moveAlongTrack(BlockPos pos, BlockState state) {
		if (this.stopTicks > 0) {
			return;
		}
		super.moveAlongTrack(pos, state);
	}

	@Override
	public void tick() {
		super.tick();
		this.modules.values().forEach(cartModule -> {
			cartModule.setEntity(this);
			cartModule.tick();
		});
		this.modules.values().stream().filter(Worker.class::isInstance).map(Worker.class::cast).sorted().forEach(Worker::work);
		boolean move = true;
		if (this.stopTicks > 0) {
			this.stopTicks--;
			move = false;
		}
		for (ObjectIterator<CartModule> iterator = this.modules.values().iterator(); iterator.hasNext() && move; ) {
			CartModule minecartModule = iterator.next();
			if (!minecartModule.shouldMove()) {
				move = false;
				break;
			}
		}

		if (move) {
			this.modules.int2ObjectEntrySet()
					.stream()
					.filter(entry -> entry.getValue().getType().getGroup() == ModuleGroup.ENGINE && entry.getValue().canPropel() && ((EngineModule) entry.getValue()).getPriority() != EngineModule.DISABLED)
					.peek(entry -> ((EngineModule) entry.getValue()).setPropelling(false))
					.map(Map.Entry::getValue)
					.sorted()
					.findFirst()
					.filter(t -> {
						int x = (int) Math.floor(this.getX());
						int y = (int) Math.floor(this.getY());
						int z = (int) Math.floor(this.getZ());
						BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
						if (level().getBlockState(pos.below()).is(BlockTags.RAILS)) pos.move(Direction.DOWN);
						BlockState state = level().getBlockState(pos);
						return state.is(BlockTags.RAILS);
					})
					.ifPresent(this::propel);
		}
	}

	private void propel(CartModule engine) {
		((EngineModule) engine).setPropelling(true);
		engine.onPropel();
		Vec3 velocity = this.getDeltaMovement();
		double horizontal = velocity.horizontalDistance();
		if (horizontal > 0.01) {
			this.setDeltaMovement(velocity.add(velocity.x / horizontal * 0.01, 0.0, velocity.z / horizontal * 0.01));
		} else {
			this.setDeltaMovement(0.01, 0.0, 0.01);
		}
	}

	@Override
	protected void applyNaturalSlowdown() {
		double drag = this.isVehicle() ? 0.96 : 0.94;
		Vec3 vec3d = this.getDeltaMovement();
		vec3d = vec3d.multiply(drag, 0.0, drag);
		if (this.isInWater()) {
			vec3d = vec3d.multiply(0.85f, 0.85f, 0.85f);
		}
		this.setDeltaMovement(vec3d);
	}

	public void onScreenOpen() {
		this.modules.values().forEach(CartModule::onScreenOpen);
	}

	public void onScreenClose() {
		this.modules.values().forEach(CartModule::onScreenClose);
		if (!this.level().isClientSide) {
			PacketDistributor.sendToPlayersTrackingEntity(this,
					new CartUpdateModulesPayload(this.getId(), writeModuleData(new CompoundTag(), this.registryAccess())));
		}
	}

	public void updateModuleData(CompoundTag nbt, HolderLookup.Provider provider) {
		for (String key : nbt.getAllKeys()) {
			int id = Integer.parseInt(key);
			CartModule module = modules.get(id);
			if (module != null) {
				module.readFromNbt(nbt.getCompound(key), provider);
			}
		}
	}

	public void reverse() {
		this.setDeltaMovement(this.getDeltaMovement().multiply(-1, 0, -1));
	}

	public void stopFor(int ticks) {
		this.stopTicks = ticks;
	}

	public boolean isStopped() {
		return this.stopTicks > 0;
	}

	private Stream<TankModule> getTankModules() {
		return this.modules.values().stream().filter(module -> module instanceof TankModule).map(module -> (TankModule) module);
	}

	/**
	 * Aggregate {@link IFluidHandler} over every {@link TankModule} mounted on this cart. There is no
	 * vanilla combined handler suited to per-module tanks, so the multi-tank view is built by hand.
	 */
	public final class CartFluidHandler implements IFluidHandler {
		private List<FluidTank> tanks() {
			List<FluidTank> list = new ArrayList<>();
			getTankModules().forEach(module -> list.add(module.getTank()));
			return list;
		}

		@Override
		public int getTanks() {
			return tanks().size();
		}

		@Override
		public @NotNull FluidStack getFluidInTank(int tank) {
			return tanks().get(tank).getFluid();
		}

		@Override
		public int getTankCapacity(int tank) {
			return tanks().get(tank).getCapacity();
		}

		@Override
		public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
			return tanks().get(tank).isFluidValid(stack);
		}

		@Override
		public int fill(FluidStack resource, FluidAction action) {
			for (FluidTank tank : tanks()) {
				if (tank.fill(resource, FluidAction.SIMULATE) > 0) {
					return tank.fill(resource, action);
				}
			}
			return 0;
		}

		@Override
		public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
			for (FluidTank tank : tanks()) {
				if (!tank.drain(resource, FluidAction.SIMULATE).isEmpty()) {
					return tank.drain(resource, action);
				}
			}
			return FluidStack.EMPTY;
		}

		@Override
		public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
			for (FluidTank tank : tanks()) {
				if (!tank.drain(maxDrain, FluidAction.SIMULATE).isEmpty()) {
					return tank.drain(maxDrain, action);
				}
			}
			return FluidStack.EMPTY;
		}
	}
}
