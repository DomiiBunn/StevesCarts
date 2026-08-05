package vswe.stevescarts.module;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.StevesCartsRegistries;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;

/**
 * {@link TagKey} constants over the custom {@code ModuleType} registry. NeoForge loads tags for any
 * custom registry created with {@code .sync(true)} from {@code data/stevescarts/tags/stevescarts/module_type/}
 * &mdash; no {@code TagManagerLoader} mixin and no {@code init()} directory mutation.
 */
public class ModuleTags {
	public static final TagKey<ModuleType<?>> CHESTS = of("chests");
	public static final TagKey<ModuleType<?>> HULLS = of("hulls");
	public static final TagKey<ModuleType<?>> INCOMPATIBLE_WITH_ADVANCED_THERMAL_ENGINE = of("incompatible_with_advanced_thermal_engine");
	public static final TagKey<ModuleType<?>> INCOMPATIBLE_WITH_COAL_ENGINE = of("incompatible_with_coal_engine");
	public static final TagKey<ModuleType<?>> INCOMPATIBLE_WITH_THERMAL_ENGINE = of("incompatible_with_thermal_engine");
	public static final TagKey<ModuleType<?>> INCOMPATIBLE_WITH_TINY_COAL_ENGINE = of("incompatible_with_tiny_coal_engine");
	public static final TagKey<ModuleType<?>> INCOMPATIBLE_WITH_TRACK_REMOVER = of("incompatible_with_track_remover");
	public static final TagKey<ModuleType<?>> TANKS = of("tanks");
	public static final TagKey<ModuleType<?>> WOODCUTTERS = of("woodcutters");

	private static TagKey<ModuleType<?>> of(String id) {
		return TagKey.create(StevesCartsRegistries.MODULE_TYPE_KEY, StevesCarts.id(id));
	}

	public static Component toText(TagKey<ModuleType<?>> tag) {
		return Component.translatable("tag." + tag.location().getNamespace() + "." + tag.location().getPath());
	}
}
