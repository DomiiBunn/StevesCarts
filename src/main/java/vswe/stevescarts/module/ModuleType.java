package vswe.stevescarts.module;

import java.util.EnumSet;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.jetbrains.annotations.Nullable;
import vswe.stevescarts.StevesCartsRegistries;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.hull.HullModuleType;
import vswe.stevescarts.module.tool.ToolModuleType;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ModuleType<T extends CartModule> implements ItemLike {
	public static final net.minecraft.core.Registry<ModuleType<?>> REGISTRY = StevesCartsRegistries.MODULE_TYPE_REGISTRY;

	private final BiFunction<CartEntity, ModuleType<T>, T> factory;
	private final ResourceLocation id;
	private Supplier<? extends ModuleItem> item;
	private final int moduleCost;
	private final EnumSet<ModuleSide> sides;
	private final String translationKey;
	private final Component translationKeyText;
	private final ModuleGroup group;
	private final boolean hasRenderer;
	private final boolean duplicates;
	private final boolean noHullTop;
	private final TagKey<ModuleType<?>> incompatibilities;
	private final Object2IntMap<TagKey<ModuleType<?>>> tagRequirements;

	public ModuleType(BiFunction<CartEntity, ModuleType<T>, T> factory,
					  ResourceLocation id,
					  int moduleCost,
					  EnumSet<ModuleSide> sides,
					  ModuleGroup group,
					  boolean hasRenderer,
					  boolean duplicates,
					  boolean noHullTop, TagKey<ModuleType<?>> incompatibilities, Object2IntMap<TagKey<ModuleType<?>>> requirements) {
		this.factory = factory;
		this.id = id;
		this.moduleCost = moduleCost;
		this.sides = sides;
		this.translationKey = "module." + id.getNamespace() + "." + id.getPath();
		this.group = group;
		this.hasRenderer = hasRenderer;
		this.duplicates = duplicates;
		this.noHullTop = noHullTop;
		this.incompatibilities = incompatibilities;
		this.tagRequirements = requirements;
		this.translationKeyText = Component.translatable(this.translationKey);
	}

	/**
	 * Binds the paired {@link ModuleItem} supplier after construction. Both the type and its item are
	 * registered as siblings in {@code StevesCartsModules}; this breaks the type&harr;item cycle.
	 */
	public void bindItem(Supplier<? extends ModuleItem> item) {
		this.item = item;
	}

	/** Membership check against a module-type tag &mdash; the single canonical path for tag lookups. */
	public boolean is(TagKey<ModuleType<?>> tag) {
		return StevesCartsRegistries.MODULE_TYPE_REGISTRY.wrapAsHolder(this).is(tag);
	}

	public ModuleType<?> isIncompatible(List<ModuleType<?>> list) {
		if (this.incompatibilities == null) {
			return null;
		}

		for (ModuleType<?> type : list) {
			if (type.is(this.incompatibilities)) {
				return type;
			}
		}

		return null;
	}

	public Object2IntMap.Entry<TagKey<ModuleType<?>>> matchesTagRequirements(List<ModuleType<?>> types) {
		if (this.tagRequirements == null) {
			return null;
		}

		for (Object2IntMap.Entry<TagKey<ModuleType<?>>> req : this.tagRequirements.object2IntEntrySet()) {
			if (types.stream().filter(type -> type.is(req.getKey())).count() < req.getIntValue()) {
				return req;
			}
		}

		return null;
	}

	public ResourceLocation getId() {
		return id;
	}

	public ModuleItem getItem() {
		return item.get();
	}

	public int getModuleCost() {
		return moduleCost;
	}

	public EnumSet<ModuleSide> getSides() {
		return sides;
	}

	public String getTranslationKey() {
		return translationKey;
	}

	public Component getTranslationText() {
		return translationKeyText;
	}

	public ModuleGroup getGroup() {
		return group;
	}

	public boolean hasRenderer() {
		return hasRenderer;
	}

	public boolean allowsDuplicates() {
		return duplicates;
	}

	public boolean shouldRemoveTop() {
		return noHullTop;
	}

	public BiFunction<CartEntity, ModuleType<T>, T> getFactory() {
		return factory;
	}

	public T create(CartEntity entity) {
		return factory.apply(entity, this);
	}

	public boolean isHull() {
		return this.group == ModuleGroup.HULL;
	}

	public boolean isTool() {
		return this.group == ModuleGroup.TOOL;
	}

	public HullModuleType<T> asHull() throws ClassCastException {
		return (HullModuleType<T>) this;
	}

	public ToolModuleType<T> asTool() throws ClassCastException {
		return (ToolModuleType<T>) this;
	}

	public static CompoundTag toNbt(CartModule module, HolderLookup.Provider provider) {
		CompoundTag compound = new CompoundTag();
		module.writeToNbt(compound, provider);
		compound.putString("id", module.getType().getId().toString());
		return compound;
	}

	public static CartModule fromNbt(CompoundTag compound, @Nullable CartEntity entity, HolderLookup.Provider provider) {
		ResourceLocation id = ResourceLocation.parse(compound.getString("id"));
		ModuleType<?> type = StevesCartsRegistries.MODULE_TYPE_REGISTRY.get(id);
		if (type == null) {
			throw new IllegalArgumentException("Module type " + id + " not found");
		}
		CartModule module = type.create(entity);
		module.readFromNbt(compound, provider);
		return module;
	}

	public static boolean isModule(ItemStack stack) {
		return isModule(stack.getItem());
	}

	public static boolean belongsToGroup(ItemStack stack, ModuleGroup group) {
		return isModule(stack) && ((ModuleItem) stack.getItem()).getType().getGroup() == group;
	}

	public static boolean isModule(Item item) {
		return item instanceof ModuleItem;
	}

	@Override
	public Item asItem() {
		return this.item.get();
	}
}
