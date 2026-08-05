package vswe.stevescarts.data;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;

import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.item.CartComponentItem;
import vswe.stevescarts.module.ModuleItem;

/**
 * Flat ({@code item/generated}) item models for every component item and module item.
 *
 * <p>Ports the Fabric {@code generateItemModels} pass: iterate the item registry and emit a flat
 * model (layer0 = {@code stevescarts:item/<name>}) for each {@link CartComponentItem} and
 * {@link ModuleItem}. Block items and the cart item are handled elsewhere (block-item models in
 * {@link StevesCartsModelProvider}, the cart item keeps its hand-authored BEWLR model).</p>
 */
public class StevesCartsItemModelProvider extends ItemModelProvider {

	public StevesCartsItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
		super(output, StevesCarts.MODID, existingFileHelper);
	}

	@Override
	protected void registerModels() {
		BuiltInRegistries.ITEM.stream()
				.filter(item -> item instanceof CartComponentItem || item instanceof ModuleItem)
				.filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(StevesCarts.MODID))
				.forEach(this::basicItem);
	}
}
