package vswe.stevescarts.block.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.block.StevesCartsBlocks;

/**
 * Block-entity registration hub. Replaces the Fabric {@code FabricBlockEntityTypeBuilder} +
 * {@code Registry.register} pattern with a NeoForge {@link DeferredRegister}. The block type is
 * resolved lazily (at registry-bake time, after blocks are registered), so {@code build(null)} is safe.
 */
public final class StevesCartsBlockEntities {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, StevesCarts.MODID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CartAssemblerBlockEntity>> CART_ASSEMBLER =
			BLOCK_ENTITIES.register("cart_assembler", () ->
					BlockEntityType.Builder.of(CartAssemblerBlockEntity::new, StevesCartsBlocks.CART_ASSEMBLER.get()).build(null));

	private StevesCartsBlockEntities() {
	}

	public static void register(IEventBus bus) {
		BLOCK_ENTITIES.register(bus);
	}
}
