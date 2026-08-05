package vswe.stevescarts.module.attachment;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;
import vswe.stevescarts.screen.widget.ToggleButton;
import vswe.stevescarts.screen.widget.Widget;

/**
 * GUI button that mounts / dismounts the opening player onto the cart. Two-way sync over the module bus:
 * {@code seat_click} (C2S, current riding state) triggers the server to (dis)mount the player, which then
 * pushes {@code seat_update} (S2C, new riding state) back so the button re-skins.
 */
public class SeatModule extends CartModule implements Configurable {
	public static final ResourceLocation PACKET_SEAT_CLICK = StevesCarts.id("seat_click");
	public static final ResourceLocation PACKET_SEAT_UPDATE = StevesCarts.id("seat_update");

	public SeatModule(CartEntity entity, ModuleType<?> type) {
		super(entity, type);
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		CartEntity cart = this.getEntity();
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);

		final boolean canRide = cart.getFirstPassenger() == null || cart.hasPassenger(player);
		final boolean[] riding = { cart.hasPassenger(player) };

		ToggleButton seatButton = new ToggleButton(
				ToggleButton.SEAT_BG_NORMAL,
				ToggleButton.SEAT_BG_HOVERED,
				ToggleButton.SEAT_BG_CANT_RIDE,
				new Widget.TexRegion[] { ToggleButton.SEAT_FG_MOUNT, ToggleButton.SEAT_FG_DISMOUNT, ToggleButton.SEAT_FG_CANT_RIDE },
				null);
		seatButton.setEnabled(canRide);
		seatButton.setFgIndex(canRide ? (riding[0] ? 1 : 0) : 2);
		seatButton.onPress(() -> panel.sendToServer(PACKET_SEAT_CLICK, buf -> buf.writeBoolean(riding[0])));
		panel.add(seatButton, 0, 15, 24, 12);
		panel.setSize(50, 27);

		panel.receiveOnServer(PACKET_SEAT_CLICK, buf -> {
			boolean isRiding = buf.readBoolean();
			if (isRiding) {
				player.stopRiding();
				panel.sendToClient(PACKET_SEAT_UPDATE, b -> b.writeBoolean(false));
			} else {
				player.startRiding(cart);
				panel.sendToClient(PACKET_SEAT_UPDATE, b -> b.writeBoolean(true));
			}
		});

		panel.receiveOnClient(PACKET_SEAT_UPDATE, buf -> {
			riding[0] = buf.readBoolean();
			seatButton.setFgIndex(canRide ? (riding[0] ? 1 : 0) : 2);
		});
	}
}
