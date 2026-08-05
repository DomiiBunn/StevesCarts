package vswe.stevescarts.module;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import vswe.stevescarts.entity.CartEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Reads/writes the cart's {@code List<CartModule>} to/from an {@link ItemStack} (via
 * {@link DataComponents#CUSTOM_DATA}) and to/from a {@link CompoundTag}. The {@code "modules"}
 * {@link ListTag} and each element's {@code "id"} string are the on-disk/on-wire identity and must
 * not drift.
 */
public class ModuleStorage {

	// ---- ItemStack (cart item) ----

	public static List<CartModule> read(ItemStack stack, HolderLookup.Provider provider) {
		CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		return read(tag, null, provider);
	}

	public static void write(ItemStack stack, Collection<CartModule> modules, HolderLookup.Provider provider) {
		CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		write(tag, modules, provider);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
	}

	// ---- CompoundTag (cart entity save/load, spawn data) ----

	public static List<CartModule> read(CompoundTag nbt, HolderLookup.Provider provider) {
		return read(nbt, null, provider);
	}

	public static List<CartModule> read(CompoundTag nbt, @Nullable CartEntity entity, HolderLookup.Provider provider) {
		return read(nbt.getList("modules", Tag.TAG_COMPOUND), entity, provider);
	}

	public static CompoundTag write(CompoundTag nbt, Collection<CartModule> modules, HolderLookup.Provider provider) {
		ListTag list = new ListTag();
		write(list, modules, provider);
		nbt.put("modules", list);
		return nbt;
	}

	// ---- ListTag primitives ----

	public static List<CartModule> read(ListTag nbt, @Nullable CartEntity entity, HolderLookup.Provider provider) {
		List<CartModule> modules = new ArrayList<>();
		for (int i = 0; i < nbt.size(); i++) {
			modules.add(ModuleType.fromNbt(nbt.getCompound(i), entity, provider));
		}
		return modules;
	}

	public static ListTag write(ListTag nbt, Collection<CartModule> modules, HolderLookup.Provider provider) {
		for (CartModule module : modules) {
			nbt.add(ModuleType.toNbt(module, provider));
		}
		return nbt;
	}
}
