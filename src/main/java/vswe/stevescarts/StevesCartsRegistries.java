package vswe.stevescarts;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import vswe.stevescarts.module.ModuleType;

/**
 * Single source of truth for the custom {@code ModuleType} registry.
 *
 * <p>The registry is built with {@code .sync(true)} because GUI logic and module tag checks run
 * client-side, so clients must know the full set of module types.</p>
 */
public final class StevesCartsRegistries {
	public static final ResourceKey<Registry<ModuleType<?>>> MODULE_TYPE_KEY =
			ResourceKey.createRegistryKey(StevesCarts.id("module_type"));

	public static final Registry<ModuleType<?>> MODULE_TYPE_REGISTRY =
			new RegistryBuilder<>(MODULE_TYPE_KEY).sync(true).create();

	public static final DeferredRegister<ModuleType<?>> MODULE_TYPES =
			DeferredRegister.create(MODULE_TYPE_KEY, StevesCarts.MODID);

	private StevesCartsRegistries() {
	}

	static void onNewRegistry(NewRegistryEvent event) {
		event.register(MODULE_TYPE_REGISTRY);
	}
}
