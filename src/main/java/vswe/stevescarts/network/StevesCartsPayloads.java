package vswe.stevescarts.network;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.entity.network.CartUpdateModulesPayload;
import vswe.stevescarts.entity.network.ModuleMessageC2SPayload;
import vswe.stevescarts.entity.network.ModuleMessageS2CPayload;
import vswe.stevescarts.screen.StevesCartsMenu;

/**
 * Central {@link RegisterPayloadHandlersEvent} registrar wiring the three custom payloads.
 *
 * <p>The S2C handler bodies reference {@code Minecraft}; they are registered commonly but only ever
 * execute on the client dist (the JVM lazy-links the client classes), so this is dedicated-server safe.</p>
 */
public final class StevesCartsPayloads {

	private StevesCartsPayloads() {
	}

	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1");
		registrar.playToServer(ModuleMessageC2SPayload.TYPE, ModuleMessageC2SPayload.CODEC, StevesCartsPayloads::c2s);
		registrar.playToClient(ModuleMessageS2CPayload.TYPE, ModuleMessageS2CPayload.CODEC, StevesCartsPayloads::s2c);
		registrar.playToClient(CartUpdateModulesPayload.TYPE, CartUpdateModulesPayload.CODEC, StevesCartsPayloads::cartUpdate);
	}

	private static void c2s(ModuleMessageC2SPayload payload, IPayloadContext ctx) {
		ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp
					&& sp.containerMenu instanceof StevesCartsMenu menu
					&& menu.containerId == payload.containerId()) {
				RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
						Unpooled.wrappedBuffer(payload.data()), sp.registryAccess());
				menu.handleServer(payload.moduleId(), payload.channel(), buf);
			}
		});
	}

	private static void s2c(ModuleMessageS2CPayload payload, IPayloadContext ctx) {
		ctx.enqueueWork(() -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null
					&& mc.player.containerMenu instanceof StevesCartsMenu menu
					&& menu.containerId == payload.containerId()) {
				RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
						Unpooled.wrappedBuffer(payload.data()), mc.player.registryAccess());
				menu.handleClient(payload.moduleId(), payload.channel(), buf);
			}
		});
	}

	private static void cartUpdate(CartUpdateModulesPayload payload, IPayloadContext ctx) {
		ctx.enqueueWork(() -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null) {
				return;
			}
			Entity entity = mc.level.getEntity(payload.entityId());
			if (entity instanceof CartEntity cart) {
				cart.updateModuleData(payload.data(), mc.level.registryAccess());
			} else {
				StevesCarts.LOGGER.error("Received cart module update for non-cart entity id {}", payload.entityId());
			}
		});
	}
}
