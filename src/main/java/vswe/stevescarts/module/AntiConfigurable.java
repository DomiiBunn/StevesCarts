package vswe.stevescarts.module;

import net.minecraft.world.entity.player.Player;

import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;

public interface AntiConfigurable extends Configurable {
	@Override
	default void configure(ModulePanel panel, CartMenu menu, Player player) {
	}

	@Override
	default boolean shouldSkip() {
		return true;
	}
}
