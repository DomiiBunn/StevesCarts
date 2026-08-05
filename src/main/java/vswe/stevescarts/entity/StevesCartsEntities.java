package vswe.stevescarts.entity;

import vswe.stevescarts.StevesCarts;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Entity registration hub. The single {@link CartEntity} type is registered via {@link DeferredRegister}
 * onto the mod event bus in the {@code StevesCarts} constructor.
 *
 * <p>Minecarts are not {@code LivingEntity}s and carry no attribute supplier, so there is intentionally
 * no attribute registration here. The entity's aggregate fluid capability is wired in
 * {@code StevesCartsCapabilities} via {@code RegisterCapabilitiesEvent}.</p>
 */
public final class StevesCartsEntities {

	public static final DeferredRegister<EntityType<?>> ENTITIES =
			DeferredRegister.create(Registries.ENTITY_TYPE, StevesCarts.MODID);

	public static final DeferredHolder<EntityType<?>, EntityType<CartEntity>> CART =
			ENTITIES.register("cart", () ->
					EntityType.Builder.<CartEntity>of(CartEntity::new, MobCategory.MISC)
							.sized(1.0f, 1.0f)
							.build("cart"));

	private StevesCartsEntities() {
	}
}
