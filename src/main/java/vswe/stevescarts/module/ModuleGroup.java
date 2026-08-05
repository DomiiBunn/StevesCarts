package vswe.stevescarts.module;

import vswe.stevescarts.module.hull.HullModule;

import net.minecraft.network.chat.Component;

public enum ModuleGroup {
	HULL(1, 0xFFFFFF, Component.translatable("module.stevescarts.category.hull.title")),
	ENGINE(5, 0xFFA500, Component.translatable("module.stevescarts.category.engines.title")) {
		@Override
		public int getMax(ModuleType<? extends HullModule> type) {
			return type.asHull().getHullData().maxEngines();
		}
	},
	TOOL(1, 0x3A243B, Component.translatable("module.stevescarts.category.tool.title")),
	ATTACHMENT(6, 0x0A3DC9, Component.translatable("module.stevescarts.category.attachments.title")),
	STORAGE(4, 0x7A0800, Component.translatable("module.stevescarts.category.storage.title")),
	ADDON(12, 0x056608, Component.translatable("module.stevescarts.category.addons.title")) {
		@Override
		public int getMax(ModuleType<? extends HullModule> type) {
			return type.asHull().getHullData().maxAddons();
		}
	};

	private final int maxMax;
	private final int textColor;
	private final Component translation;

	ModuleGroup(int maxMax, int textColor, Component translation) {
		this.maxMax = maxMax;
		this.textColor = textColor;
		this.translation = translation;
	}

	public int getMax(ModuleType<? extends HullModule> type) {
		return this.getMaxMax();
	}

	public int getMaxMax() {
		return this.maxMax;
	}

	public int getTextColor() {
		return textColor;
	}

	public Component getTranslation() {
		return translation;
	}
}
