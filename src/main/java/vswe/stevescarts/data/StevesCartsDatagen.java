package vswe.stevescarts.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Datagen entry point. Replaces the Fabric {@code DataGeneratorEntrypoint} with a
 * {@link GatherDataEvent} listener (registered on the mod event bus from the {@code StevesCarts}
 * constructor; Dist-agnostic — client/server providers are gated by
 * {@link GatherDataEvent#includeClient()} / {@link GatherDataEvent#includeServer()}).
 *
 * <p>Wired providers (run via {@code runData}):</p>
 * <ul>
 *   <li>{@link StevesCartsModelProvider} &mdash; blockstates, block models, block-item models (client).</li>
 *   <li>{@link StevesCartsItemModelProvider} &mdash; flat component/module item models (client).</li>
 *   <li>{@link StevesCartsRecipeProvider} &mdash; crafting recipes (server).</li>
 *   <li>{@link StevesCartsLootTableProvider} &mdash; block loot tables (server).</li>
 * </ul>
 */
public final class StevesCartsDatagen {

	private StevesCartsDatagen() {
	}

	public static void gatherData(GatherDataEvent event) {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
		ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

		generator.addProvider(event.includeClient(), new StevesCartsModelProvider(output, existingFileHelper));
		generator.addProvider(event.includeClient(), new StevesCartsItemModelProvider(output, existingFileHelper));
		generator.addProvider(event.includeServer(), new StevesCartsRecipeProvider(output, lookup));
		generator.addProvider(event.includeServer(), new StevesCartsLootTableProvider(output, lookup));
	}
}
