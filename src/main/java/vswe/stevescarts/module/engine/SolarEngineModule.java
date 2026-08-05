package vswe.stevescarts.module.engine;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.DynamicLabel;
import vswe.stevescarts.screen.widget.Label;
import vswe.stevescarts.util.LongProperty;
import vswe.stevescarts.util.TrialAnimator;

public class SolarEngineModule extends EngineModule {
	public static final ResourceLocation PACKET_SOLAR_POWER_UPDATE = StevesCarts.id("solar_power_update");

	private final TrialAnimator animator = new TrialAnimator();
	private final LongProperty power = LongProperty.create();
	private final long maxPower;

	public SolarEngineModule(CartEntity minecart, ModuleType<?> type, long maxPower) {
		super(minecart, type);
		this.maxPower = maxPower;
		power.accept(0L);
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		Label label = new Label(this.getType().getTranslationText());
		panel.add(label, 0, 0);
		super.addPriorityButton(panel, 0, 11);
		DynamicLabel powerLabel = new DynamicLabel("screen.stevescarts.cart.power", this.power);
		panel.add(powerLabel, 17, 12);
		panel.setSize(72, 30);
		panel.addTicker(() -> {
			if (this.power.hasChanged()) {
				panel.sendToClient(PACKET_SOLAR_POWER_UPDATE, buf -> buf.writeVarLong(this.power.getAsLong()));
			}
		});
		panel.receiveOnClient(PACKET_SOLAR_POWER_UPDATE, buf -> this.power.accept(buf.readVarLong()));
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putLong("Power", this.power.getAsLong());
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.power.accept(nbt.getLong("Power"));
		super.readFromNbt(nbt, provider);
	}

	@Override
	public boolean canPropel() {
		return this.animator.getThirdProgress(1.0F) == 1.0F && this.power.getAsLong() > 10L;
	}

	@Override
	public void tick() {
		int skyLight = this.getSkyLight();
		this.animator.setOpen(skyLight > 5);
		this.animator.step();
		// Power is server-authoritative: the client's displayed value comes purely from the S2C sync
		// (below in configure()). Accumulating it on the client too would fight the sync and make the
		// power readout jump around.
		if (this.getEntity().level().isClientSide()) {
			return;
		}
		if (skyLight > 5 && this.animator.getThirdProgress(1.0F) == 1.0F) {
			this.power.inc((long) (((skyLight - 5) / 5.0) * 10));
			if (this.power.getAsLong() > this.maxPower) {
				this.power.accept(this.maxPower);
			}
		}
	}

	@Override
	public void onPropel() {
		// Server-authoritative (see tick()); onPropel runs on both sides via the propel loop.
		if (this.getEntity().level().isClientSide()) {
			return;
		}
		this.power.inc(-10L);
	}

	@Override
	protected String getDiscriminator() {
		return "solar";
	}

	public float getTranslation(float tickDelta) {
		return Mth.lerp(this.animator.getFirstProgress(tickDelta) - this.animator.getThirdProgress(tickDelta), -4.0F, -13.0F);
	}

	public float getRotation(float tickDelta) {
		return Mth.lerp(this.animator.getSecondProgress(tickDelta), 0.0F, 1.5707964f);
	}

	public int getSkyLight() {
		if (this.getEntity() == null) {
			return 0;
		}
		Level level = this.getEntity().level();
		if (level == null) {
			return 0;
		}
		return Mth.clamp(
				Math.round((level.getBrightness(LightLayer.SKY, this.getEntity().blockPosition()) - level.getSkyDarken()) * Mth.cos(level.getSunAngle(1.0f))),
				0,
				15
		);
	}

	public boolean shouldShowActive() {
		return this.animator.getThirdProgress(1.0F) == 1.0F;
	}
}
