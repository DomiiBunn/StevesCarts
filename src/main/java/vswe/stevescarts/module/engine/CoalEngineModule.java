package vswe.stevescarts.module.engine;

import java.util.function.IntSupplier;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.DynamicLabel;
import vswe.stevescarts.screen.widget.Label;

public class CoalEngineModule extends EngineModule {
	public static final ResourceLocation PACKET_COAL_FUEL_UPDATE = StevesCarts.id("coal_fuel_update");

	private final int fuelSlots;
	private final float fuelMultiplier;
	private final SimpleContainer inventory;
	private int fireIndex = 0;
	private int fuelAmount = 0;
	private int nextPuff = 0;

	// GUI-display fuel value (fed from the server ticker via the S2C bus; mirrors fuelAmount server-side).
	private int fuelDisplay = 0;

	public CoalEngineModule(CartEntity minecart, ModuleType<?> type, int fuelSlots, float fuelMultiplier) {
		super(minecart, type);
		this.fuelSlots = fuelSlots;
		this.fuelMultiplier = fuelMultiplier;
		this.inventory = new SimpleContainer(fuelSlots);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Inventory", this.inventory.createTag(provider));
		nbt.putInt("Fuel", this.fuelAmount);
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.inventory.fromTag(nbt.getList("Inventory", Tag.TAG_COMPOUND), provider);
		this.fuelAmount = nbt.getInt("Fuel");
		super.readFromNbt(nbt, provider);
	}

	@Override
	public boolean canPropel() {
		return this.fuelAmount > 0;
	}

	@Override
	public void onPropel() {
		this.fuelAmount--;
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		Label label = new Label(this.getType().getTranslationText());
		panel.add(label, 0, 0);

		// WItemSlot.of(inventory, 0, fuelSlots, 1) at panel (0,15): one row of fuelSlots cells (18px pitch),
		// each item inset 1px into its cell -> item origin (1 + col*18, 16).
		for (int i = 0; i < this.fuelSlots; i++) {
			panel.addSlot(this.inventory, i, 1 + i * 18, 16,
					stack -> stack.getBurnTime(RecipeType.SMELTING) > 0 && !stack.hasCraftingRemainingItem(), true);
		}

		this.fuelDisplay = this.fuelAmount;
		DynamicLabel fuelLabel = new DynamicLabel("screen.stevescarts.cart.fuel", (IntSupplier) () -> this.fuelDisplay);
		panel.addTicker(() -> {
			if (this.fuelDisplay != this.fuelAmount) {
				this.fuelDisplay = this.fuelAmount;
				panel.sendToClient(PACKET_COAL_FUEL_UPDATE, buf -> buf.writeVarInt(this.fuelDisplay));
			}
		});
		panel.add(fuelLabel, 0, 35);
		panel.setSize(72, 50);
		super.addPriorityButton(panel, 56, 15);
		panel.receiveOnClient(PACKET_COAL_FUEL_UPDATE, buf -> this.fuelDisplay = buf.readVarInt());
	}

	@Override
	public void tick() {
		if (this.fuelAmount <= 0) {
			int nextSlot = -1;
			for (int i = 0; i < this.inventory.getContainerSize(); i++) {
				ItemStack stack = this.inventory.getItem(i);
				if (!stack.isEmpty()) {
					nextSlot = i;
					break;
				}
			}
			if (nextSlot != -1) {
				ItemStack stack = this.inventory.getItem(nextSlot);
				this.fuelAmount = this.getFuel(stack);
				stack.shrink(1);
			}
		}
		if (this.fuelAmount > 0) {
			this.fireIndex++;
			if (this.fireIndex >= 4) {
				this.fireIndex = 0;
			}
		} else {
			this.fireIndex = -1;
		}
		if (this.isPropelling()) {
			if (this.nextPuff <= 0) {
				if (this.getEntity().level().isClientSide()) {
					this.getEntity().level().addParticle(ParticleTypes.SMOKE, this.getEntity().getX(), this.getEntity().getY() + 0.5, this.getEntity().getZ(), 0, 0.05, 0);
				}
				this.nextPuff = 20;
			} else {
				this.nextPuff--;
			}
		}
	}

	public int getFireIndex() {
		return this.fireIndex;
	}

	public int getFuel(ItemStack stack) {
		return (int) (stack.getBurnTime(RecipeType.SMELTING) * this.fuelMultiplier);
	}

	@Override
	public String getDiscriminator() {
		return "coal";
	}
}
