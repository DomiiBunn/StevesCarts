package vswe.stevescarts;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import vswe.stevescarts.block.entity.StevesCartsBlockEntities;
import vswe.stevescarts.entity.StevesCartsEntities;

/**
 * {@link RegisterCapabilitiesEvent} wiring.
 *
 * <ul>
 *     <li>Cart entity exposes an aggregate {@link net.neoforged.neoforge.fluids.capability.IFluidHandler}
 *     over its {@code TankModule}s ({@code CartEntity#getFluidHandler()}).</li>
 *     <li>Cart assembler block entity exposes a (currently inert, empty-faced but wired) item handler.</li>
 * </ul>
 */
public final class StevesCartsCapabilities {

	private StevesCartsCapabilities() {
	}

	public static void register(RegisterCapabilitiesEvent event) {
		event.registerEntity(Capabilities.FluidHandler.ENTITY, StevesCartsEntities.CART.get(),
				(cart, ctx) -> cart.getFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, StevesCartsBlockEntities.CART_ASSEMBLER.get(),
				(be, side) -> new SidedInvWrapper(be, side));
	}
}
