package vswe.stevescarts.module;

import net.minecraft.world.entity.player.Player;

import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;

public interface Configurable {
	void configure(ModulePanel panel, CartMenu menu, Player player);

	default boolean shouldSkip() {
		return false;
	}
}
