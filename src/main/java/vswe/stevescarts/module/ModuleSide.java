package vswe.stevescarts.module;

import net.minecraft.network.chat.Component;

public enum ModuleSide {
	TOP,
	CENTER,
	BOTTOM,
	BACK,
	LEFT,
	RIGHT,
	FRONT;

	public Component asText() {
		return Component.translatable("module.side.stevescarts." + this.name().toLowerCase());
	}
}
