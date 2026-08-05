package vswe.stevescarts.module.addon;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.ToggleButton;

public class InvisibilityModule extends CartModule implements Configurable {
	public InvisibilityModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	public static final ResourceLocation PACKET_TOGGLE_INVISIBILITY = StevesCarts.id("toggle_invisibility");

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
//		Label label = new Label(this.getType().getTranslationText()); TODO
//		panel.add(label, 0, 0);
		ToggleButton button = new ToggleButton(ToggleButton.BG_NORMAL, ToggleButton.BG_HOVERED,
			ToggleButton.FG_INVISIBLE, ToggleButton.FG_UNINVISIBLE, Component.translatable("screen.stevescarts.cart.invisibility"));
		panel.add(button, 0, 0, 25, 10);
		if (this.getEntity().isInvisible()) {
			button.changeTexture();
		}
		button.onPress(() -> panel.sendToServer(PACKET_TOGGLE_INVISIBILITY, buf -> {}));
		panel.receiveOnServer(PACKET_TOGGLE_INVISIBILITY, buf -> this.getEntity().setInvisible(!this.getEntity().isInvisible()));
	}
}
