package vswe.stevescarts.module.addon;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.widget.Label;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.ToggleButton;

public class BrakeModule extends CartModule implements Configurable, Toggleable {
	private boolean active = false;

	public BrakeModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putBoolean("active", this.active);
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.active = nbt.getBoolean("active");
		super.readFromNbt(nbt, provider);
	}

	@Override
	public boolean shouldMove() {
		return !this.active;
	}

	@Override
	public boolean isActive() {
		return this.active;
	}

	public static final ResourceLocation PACKET_BRAKE = StevesCarts.id("brake");
	public static final ResourceLocation PACKET_REVERSE = StevesCarts.id("reverse");

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		Label label = new Label(this.getType().getTranslationText());
		panel.add(label, 0, 0);
		ToggleButton brakeButton = new ToggleButton(ToggleButton.BG_NORMAL, ToggleButton.BG_HOVERED,
			ToggleButton.FG_STOP, ToggleButton.FG_CONTINUE, Component.translatable("screen.stevescarts.cart.brake"));
		panel.add(brakeButton, 0, 10, 24, 12);
		brakeButton.onPress(() -> {
			brakeButton.changeTexture();
			panel.sendToServer(PACKET_BRAKE, buf -> buf.writeBoolean(brakeButton.hasSecondTexture()));
		});
		if (this.active) {
			brakeButton.changeTexture();
		}
		ToggleButton reverseButton = new ToggleButton(ToggleButton.BG_NORMAL, ToggleButton.BG_HOVERED,
			ToggleButton.FG_REVERSE, Component.translatable("screen.stevescarts.cart.reverse"));
		panel.add(reverseButton, 0, 23, 24, 12);
		reverseButton.onPress(() -> panel.sendToServer(PACKET_REVERSE, buf -> {}));
		panel.setSize(30, 50);
		panel.receiveOnServer(PACKET_BRAKE, buf -> this.active = buf.readBoolean());
		panel.receiveOnServer(PACKET_REVERSE, buf -> this.getEntity().reverse());
	}
}
