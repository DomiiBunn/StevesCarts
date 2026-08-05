package vswe.stevescarts.data;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import vswe.stevescarts.block.StevesCartsBlocks;

/**
 * Block loot tables: every {@link StevesCartsBlocks} block drops itself.
 *
 * <p>Ports the Fabric {@code StevesCartsLootTableProvider} onto the vanilla
 * {@link LootTableProvider} + {@link BlockLootSubProvider} pair. The sub-provider overrides
 * {@link BlockLootSubProvider#getKnownBlocks()} to return exactly the mod's blocks (a NeoForge/vanilla
 * requirement that Fabric did not enforce), then {@code dropSelf}s each.</p>
 */
public class StevesCartsLootTableProvider extends LootTableProvider {

	public StevesCartsLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, Set.of(), List.of(
				new LootTableProvider.SubProviderEntry(StevesCartsBlockLoot::new, LootContextParamSets.BLOCK)
		), registries);
	}

	private static List<Block> modBlocks() {
		return StevesCartsBlocks.BLOCKS.getEntries().stream()
				.map(holder -> (Block) holder.get())
				.collect(Collectors.toList());
	}

	private static final class StevesCartsBlockLoot extends BlockLootSubProvider {
		private StevesCartsBlockLoot(HolderLookup.Provider registries) {
			super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
		}

		@Override
		protected void generate() {
			modBlocks().forEach(this::dropSelf);
		}

		@Override
		protected Iterable<Block> getKnownBlocks() {
			return modBlocks();
		}
	}
}
