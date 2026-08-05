package vswe.stevescarts.screen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.StevesCartsMenus;
import vswe.stevescarts.block.entity.CartAssemblerBlockEntity;
import vswe.stevescarts.item.CartItem;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleGroup;
import vswe.stevescarts.module.ModuleItem;
import vswe.stevescarts.module.ModuleSide;
import vswe.stevescarts.module.ModuleTags;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.hull.HullModule;
import vswe.stevescarts.module.hull.HullModuleType;
import vswe.stevescarts.screen.widget.AnimatableSlot;
import vswe.stevescarts.screen.widget.FilteredSlot;

/**
 * Cart-assembler menu (ports Cotton's {@code CartAssemblerHandler}). Fixed 436&times;220 layout backed by the
 * {@link CartAssemblerBlockEntity}. Module slots are {@link AnimatableSlot}s whose validity is gated by the
 * installed hull's capacity; the hull slot locks once any module is present. Assembly is a menu-level bus
 * message ({@code moduleId == -1}, channel {@code assemble}) and is re-validated server-side.
 */
public class CartAssemblerMenu extends StevesCartsMenu {

	public static final int IMAGE_WIDTH = 436;
	public static final int IMAGE_HEIGHT = 220;
	public static final ResourceLocation ASSEMBLE = StevesCarts.id("assemble");
	private static final int PLAYER_INV_X = 130;
	private static final int PLAYER_INV_Y = 144;

	private final CartAssemblerBlockEntity be;
	private final ContainerLevelAccess access;
	private ServerPlayer opener;

	private final List<ModuleSlotGroup> groups = new ObjectArrayList<>();
	private LockableSlot hullSlot;
	private final SimpleContainerData assembleData = new SimpleContainerData(1);
	private Item lastHullItem = null;
	private boolean hullDirty = true;

	/** CLIENT: resolve the block entity from the buffer's block pos. */
	public CartAssemblerMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
		this(id, inv, ContainerLevelAccess.NULL, clientResolveBE(buf.readBlockPos()));
	}

	/** SERVER + shared. */
	public CartAssemblerMenu(int id, Inventory inv, ContainerLevelAccess access, CartAssemblerBlockEntity be) {
		super(StevesCartsMenus.CART_ASSEMBLER.get(), id);
		this.be = be;
		this.access = access;
		this.clientSide = inv.player.level().isClientSide;
		if (inv.player instanceof ServerPlayer sp) {
			this.opener = sp;
		}
		addSlots(inv);
		addDataSlots(assembleData);
		receiveServer(-1, ASSEMBLE, b -> handleAssemble());
	}

	private static CartAssemblerBlockEntity clientResolveBE(BlockPos pos) {
		return (CartAssemblerBlockEntity) net.minecraft.client.Minecraft.getInstance().level.getBlockEntity(pos);
	}

	// ------------------------------------------------------------------ slot layout (verbatim from analysis §2)

	private void addSlots(Inventory inv) {
		// hull — insertable, HULL filter, locks when modules present. add(12,18) -> slot (13,19)
		this.hullSlot = new LockableSlot(be, CartAssemblerBlockEntity.HULL_SLOT, 13, 19,
				stack -> ModuleType.belongsToGroup(stack, ModuleGroup.HULL));
		addSlot(hullSlot);

		addGroup(ModuleGroup.ENGINE, CartAssemblerBlockEntity.ENGINE_SLOT_START, 5, 1, 7, 59);
		addGroup(ModuleGroup.TOOL, CartAssemblerBlockEntity.TOOL_SLOT, 1, 1, 7, 89);
		addGroup(ModuleGroup.ATTACHMENT, CartAssemblerBlockEntity.ATTACHMENT_SLOT_START, 6, 1, 7, 119);
		addGroup(ModuleGroup.STORAGE, CartAssemblerBlockEntity.STORAGE_SLOT_START, 4, 1, 7, 149);
		addGroup(ModuleGroup.ADDON, CartAssemblerBlockEntity.ADDON_SLOT_START, 6, 2, 7, 179);

		// output — non-insertable. add(330,182) -> (331,183)
		addSlot(new FilteredSlot(be, CartAssemblerBlockEntity.OUTPUT_SLOT, 331, 183, null, false));
		// fuel — non-insertable (original TODO). add(384,182) -> (385,183)
		addSlot(new FilteredSlot(be, CartAssemblerBlockEntity.FUEL_SLOT, 385, 183,
				stack -> stack.getBurnTime(net.minecraft.world.item.crafting.RecipeType.SMELTING) > 0, false));

		// player inventory (addCentered -> 130,144); slots at +1
		int gridTop = PLAYER_INV_Y;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(inv, 9 + row * 9 + col, PLAYER_INV_X + 1 + col * 18, gridTop + 1 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(inv, col, PLAYER_INV_X + 1 + col * 18, gridTop + 1 + 58));
		}
	}

	private void addGroup(ModuleGroup group, int startIndex, int wide, int high, int gridX, int gridY) {
		AnimatableSlot[] peers = new AnimatableSlot[wide * high];
		for (int row = 0; row < high; row++) {
			for (int col = 0; col < wide; col++) {
				int cell = col + row * wide;
				int index = startIndex + cell;
				AnimatableSlot slot = new AnimatableSlot(be, index, gridX + 1 + col * 18, gridY + 1 + row * 18,
						stack -> ModuleType.belongsToGroup(stack, group), true);
				slot.invalidate();
				peers[cell] = slot;
				addSlot(slot);
			}
		}
		groups.add(new ModuleSlotGroup(group, startIndex, wide, high, gridX, gridY, peers));
	}

	// ------------------------------------------------------------------ per-tick state (both sides)

	/** Detects hull changes to (re)toggle capacity-gated module slots and to lock the hull slot. */
	public void updateStates() {
		ItemStack hullStack = be.getItem(CartAssemblerBlockEntity.HULL_SLOT);
		Item cur = hullStack.isEmpty() ? null : hullStack.getItem();
		if (hullDirty || cur != lastHullItem) {
			lastHullItem = cur;
			hullDirty = false;
			ModuleType<? extends HullModule> hullType = null;
			if (ModuleType.belongsToGroup(hullStack, ModuleGroup.HULL)) {
				hullType = castHull(((ModuleItem) hullStack.getItem()).getType());
			}
			for (ModuleSlotGroup gs : groups) {
				gs.toggleSlots(hullType);
			}
		}
		hullSlot.setLocked(hasAnyModule());
	}

	/** Advances the module-slot shutter animations (client display only). */
	public void stepAnimators() {
		for (ModuleSlotGroup gs : groups) {
			for (AnimatableSlot peer : gs.peers) {
				if (peer != null) {
					peer.step();
				}
			}
		}
	}

	private boolean hasAnyModule() {
		for (int i = CartAssemblerBlockEntity.ENGINE_SLOT_START; i <= CartAssemblerBlockEntity.ADDON_SLOT_END; i++) {
			if (ModuleType.isModule(be.getItem(i))) {
				return true;
			}
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	private static ModuleType<? extends HullModule> castHull(ModuleType<?> type) {
		return (ModuleType<? extends HullModule>) type;
	}

	public List<ModuleSlotGroup> getGroups() {
		return groups;
	}

	public boolean isAssembleEnabled() {
		return assembleData.get(0) == 1;
	}

	// ------------------------------------------------------------------ server tick + assemble

	@Override
	public void broadcastChanges() {
		updateStates();
		assembleData.set(0, validate(be).valid() ? 1 : 0);
		super.broadcastChanges();
	}

	private void handleAssemble() {
		if (!validate(be).valid()) {
			return;
		}
		if (!be.getItem(CartAssemblerBlockEntity.OUTPUT_SLOT).isEmpty()) {
			return;
		}
		HolderLookup.Provider provider = be.getLevel().registryAccess();
		List<CartModule> modules = new ArrayList<>();
		for (int i = 0; i <= CartAssemblerBlockEntity.ADDON_SLOT_END; i++) {
			ItemStack stack = be.getItem(i);
			if (stack.isEmpty() || !ModuleType.isModule(stack)) {
				continue;
			}
			modules.add(((ModuleItem) stack.getItem()).getType().create(null));
			stack.shrink(1);
		}
		ItemStack result = CartItem.createStack(modules, provider);
		be.setItem(CartAssemblerBlockEntity.OUTPUT_SLOT, result);
		be.setChanged();
	}

	// ------------------------------------------------------------------ validation (server-safe; reused by the screen)

	public static final Component READY =
			Component.translatable("screen.stevescarts.cart_assembler.ready").withStyle(ChatFormatting.DARK_GREEN);

	/** Immutable outcome of the module-combo validation. */
	public record ValidationResult(boolean valid, Component infoText, Component statusText) {
	}

	/** Ports the {@code validator} change-listener from {@code CartAssemblerHandler} into a pure function. */
	public static ValidationResult validate(Container inv) {
		List<ModuleType<?>> types = new ArrayList<>();
		HullModuleType<?> hull = null;

		for (int i = 0; i <= CartAssemblerBlockEntity.ADDON_SLOT_END; i++) {
			ItemStack stack = inv.getItem(i);
			if (i == CartAssemblerBlockEntity.HULL_SLOT && !ModuleType.belongsToGroup(stack, ModuleGroup.HULL)) {
				// no hull yet — original shows "getting started" with an empty status line.
				return new ValidationResult(false,
						Component.translatable("screen.stevescarts.cart_assembler.getting_started"), Component.empty());
			}
			if (!stack.isEmpty() && ModuleType.isModule(stack)) {
				ModuleType<?> type = ((ModuleItem) stack.getItem()).getType();
				types.add(type);
				if (ModuleType.belongsToGroup(stack, ModuleGroup.HULL)) {
					hull = type.asHull();
				}
			}
		}

		if (hull == null) {
			return new ValidationResult(false, Component.empty(), Component.empty());
		}

		int complexityMax = hull.getHullData().maxComplexity();
		int modCap = hull.getHullData().modularCapacity();
		int cost = types.stream().mapToInt(ModuleType::getModuleCost).sum();

		MutableComponent info = Component.empty();
		info.append(Component.translatable("screen.stevescarts.cart_assembler.total_cost", cost)).append("\n");
		info.append(Component.translatable("screen.stevescarts.cart_assembler.hull_capacity", modCap)).append("\n");
		info.append(Component.translatable("screen.stevescarts.cart_assembler.complexity_cap", complexityMax)).append("\n");
		info.append(Component.translatable("screen.stevescarts.cart_assembler.time", "00:00:00"));

		MutableComponent err = null;

		// duplicate modules
		if (err == null) {
			Set<ModuleType<?>> uniques = new HashSet<>();
			Set<ModuleType<?>> duplicates = types.stream().filter(e -> !uniques.add(e)).collect(Collectors.toSet());
			for (ModuleType<?> type : duplicates) {
				if (type.allowsDuplicates()) {
					continue;
				}
				err = Component.translatable("screen.stevescarts.cart_assembler.duplicate_module", type.getTranslationText());
				break;
			}
		}

		// modules sharing a side
		if (err == null) {
			EnumMap<ModuleSide, List<ModuleType<?>>> sideMap = new EnumMap<>(ModuleSide.class);
			for (ModuleType<?> type : types) {
				for (ModuleSide side : type.getSides()) {
					sideMap.computeIfAbsent(side, s -> new ArrayList<>()).add(type);
				}
			}
			for (Map.Entry<ModuleSide, List<ModuleType<?>>> entry : sideMap.entrySet()) {
				if (entry.getValue().size() > 1) {
					err = Component.translatable("screen.stevescarts.cart_assembler.duplicate_side",
							entry.getValue().get(0).getTranslationText(), entry.getValue().get(1).getTranslationText(),
							entry.getKey().asText());
					break;
				}
			}
		}

		// individually too-complex modules
		if (err == null) {
			for (ModuleType<?> type : types) {
				if (type.getModuleCost() > complexityMax) {
					err = Component.translatable("screen.stevescarts.cart_assembler.too_complex_module",
							type.getTranslationText(), hull.getTranslationText());
					break;
				}
			}
		}

		// aggregate cost over capacity
		if (err == null && cost > modCap) {
			err = Component.translatable("screen.stevescarts.cart_assembler.excess_capacity", hull.getTranslationText());
		}

		// incompatibilities (original: no break — last wins)
		if (err == null) {
			for (ModuleType<?> type : types) {
				ModuleType<?> incompat = type.isIncompatible(types);
				if (incompat == null) {
					continue;
				}
				err = Component.translatable("screen.stevescarts.cart_assembler.incompatible",
						type.getTranslationText(), incompat.getTranslationText());
			}
		}

		// missing tag requirements (original: no break — last wins)
		if (err == null) {
			for (ModuleType<?> type : types) {
				var entry = type.matchesTagRequirements(types);
				if (entry == null) {
					continue;
				}
				err = Component.translatable("screen.stevescarts.cart_assembler.missing_tag_requirement",
						type.getTranslationText(), entry.getIntValue(), ModuleTags.toText(entry.getKey()));
			}
		}

		boolean valid = err == null;
		Component status = valid ? READY : err.withStyle(ChatFormatting.DARK_RED);
		return new ValidationResult(valid, info, status);
	}

	// ------------------------------------------------------------------ menu plumbing

	public CartAssemblerBlockEntity getBlockEntity() {
		return be;
	}

	@Override
	public ServerPlayer viewer() {
		return opener;
	}

	@Override
	public boolean stillValid(Player player) {
		if (be == null || be.isRemoved()) {
			return false;
		}
		BlockPos pos = be.getBlockPos();
		return player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();
			int blockEnd = CartAssemblerBlockEntity.SIZE;
			int playerEnd = this.slots.size();
			if (index < blockEnd) {
				// block slot -> player inventory
				if (!moveItemStackTo(stack, blockEnd, playerEnd, true)) {
					return ItemStack.EMPTY;
				}
			} else {
				// player inventory -> module/hull slots (output & fuel reject insertion)
				if (!moveItemStackTo(stack, 0, blockEnd, false)) {
					return ItemStack.EMPTY;
				}
			}
			if (stack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if (stack.getCount() == result.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(player, stack);
		}
		return result;
	}

	// ------------------------------------------------------------------ inner types

	/** Hull slot that refuses interaction once any module is installed ({@code setModifiable(false)}). */
	private static final class LockableSlot extends FilteredSlot {
		private boolean locked;

		LockableSlot(Container container, int index, int x, int y, java.util.function.Predicate<ItemStack> filter) {
			super(container, index, x, y, filter, true);
		}

		void setLocked(boolean locked) {
			this.locked = locked;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return !locked && super.mayPlace(stack);
		}

		@Override
		public boolean mayPickup(Player player) {
			return !locked;
		}
	}

	/** A rectangular grid of {@link AnimatableSlot}s for one {@link ModuleGroup} (ports {@code WModuleSlot}). */
	public static final class ModuleSlotGroup {
		public final ModuleGroup group;
		public final int startIndex;
		public final int wide;
		public final int high;
		public final int gridX;
		public final int gridY;
		public final AnimatableSlot[] peers;

		ModuleSlotGroup(ModuleGroup group, int startIndex, int wide, int high, int gridX, int gridY, AnimatableSlot[] peers) {
			this.group = group;
			this.startIndex = startIndex;
			this.wide = wide;
			this.high = high;
			this.gridX = gridX;
			this.gridY = gridY;
			this.peers = peers;
		}

		/** Validates the capacity-allowed peers (staggered) and invalidates the rest — from {@code WModuleSlot}. */
		void toggleSlots(ModuleType<? extends HullModule> type) {
			int max = (type != null) ? group.getMax(type) + startIndex : startIndex;
			for (int i = startIndex; i < max; i++) {
				peers[i - startIndex].validate((i - startIndex) * 2);
			}
			for (int i = max; i < group.getMaxMax() + startIndex; i++) {
				AnimatableSlot peer = peers[i - startIndex];
				if (peer != null) {
					peer.invalidate();
				}
			}
		}
	}
}
