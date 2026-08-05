package vswe.stevescarts.module.engine;

import net.minecraft.world.level.material.Fluids;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;

public class AdvancedThermalEngineModule extends ThermalEngineModule {

	public AdvancedThermalEngineModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public boolean canPropel() {
		return super.canPropel() && this.checkSimulate(Fluids.WATER, 15);
	}

	@Override
	public void onPropel() {
		super.onPropel();
		this.consume(Fluids.WATER, 15);
	}
}
