package vswe.stevescarts;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import vswe.stevescarts.screen.CartAssemblerMenu;
import vswe.stevescarts.screen.CartMenu;

/**
 * Menu type registration. Both menus are built with the buffer constructor via
 * {@link IMenuTypeExtension#create} so the entity id / block pos rides the open packet.
 */
public final class StevesCartsMenus {

	public static final DeferredRegister<MenuType<?>> MENUS =
			DeferredRegister.create(Registries.MENU, StevesCarts.MODID);

	public static final DeferredHolder<MenuType<?>, MenuType<CartMenu>> CART =
			MENUS.register("cart", () -> IMenuTypeExtension.create(CartMenu::new));

	public static final DeferredHolder<MenuType<?>, MenuType<CartAssemblerMenu>> CART_ASSEMBLER =
			MENUS.register("cart_assembler", () -> IMenuTypeExtension.create(CartAssemblerMenu::new));

	private StevesCartsMenus() {
	}
}
