package vswe.stevescarts.module.engine;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluids;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;

public class ThermalEngineModule extends EngineModule {

	public ThermalEngineModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		Label label = new Label(this.getType().getTranslationText());
		panel.add(label, 0, 0);
		super.addPriorityButton(panel, 0, 11);
		panel.setSize(72, 30);
	}

	@Override
	public boolean canPropel() {
		return checkSimulate(Fluids.LAVA, 15);
	}

	@Override
	public void onPropel() {
		consume(Fluids.LAVA, 15);
	}

	protected boolean checkSimulate(net.minecraft.world.level.material.Fluid fluid, int amount) {
		IFluidHandler handler = this.getEntity().getFluidHandler();
		return handler.drain(new FluidStack(fluid, amount), IFluidHandler.FluidAction.SIMULATE).getAmount() == amount;
	}

	protected void consume(net.minecraft.world.level.material.Fluid fluid, int amount) {
		IFluidHandler handler = this.getEntity().getFluidHandler();
		handler.drain(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
	}

	@Override
	protected String getDiscriminator() {
		return "thermal";
	}
}
