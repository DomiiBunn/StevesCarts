package vswe.stevescarts.module.tool;

import org.jetbrains.annotations.Nullable;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleType;

/**
 * Cosmetic no-op marker module (§1.5 / D9). It is a plain {@link CartModule} &mdash; not a {@code Worker} and
 * not {@code Configurable} &mdash; carrying no logic, no GUI and no NBT of its own. Its only gameplay role is a
 * registration-side requirement that a woodcutter be mounted (enforced via the {@code woodcutters} tag), which
 * mirrors the 1.12 {@code ModuleTreeTap} that likewise did nothing beyond existing on the cart.
 */
public class TreeTapModule extends CartModule {

	public TreeTapModule(@Nullable CartEntity entity, ModuleType<?> type) {
		super(entity, type);
	}
}
