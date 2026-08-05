package vswe.stevescarts.entity.network;

import java.util.function.Consumer;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import vswe.stevescarts.StevesCarts;

/**
 * Server &rarr; client per-module (or menu-level, {@code moduleId == -1}) message.
 *
 * <p>Pushed from {@code broadcastChanges()} tickers to the viewing player. Identical wire shape to
 * {@link ModuleMessageC2SPayload}; only the {@link Type} id differs.</p>
 */
public record ModuleMessageS2CPayload(int containerId, int moduleId, ResourceLocation channel, byte[] data)
		implements CustomPacketPayload {

	public static final Type<ModuleMessageS2CPayload> TYPE = new Type<>(StevesCarts.id("module_msg_s2c"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ModuleMessageS2CPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ModuleMessageS2CPayload::containerId,
			ByteBufCodecs.VAR_INT, ModuleMessageS2CPayload::moduleId,
			ResourceLocation.STREAM_CODEC, ModuleMessageS2CPayload::channel,
			ByteBufCodecs.BYTE_ARRAY, ModuleMessageS2CPayload::data,
			ModuleMessageS2CPayload::new);

	@Override
	public Type<ModuleMessageS2CPayload> type() {
		return TYPE;
	}

	/**
	 * Buffers the writer closure into a {@code byte[]}. Always invoked server-side (tickers), so the
	 * registry access is sourced from the running server.
	 */
	public static ModuleMessageS2CPayload of(int containerId, int moduleId, ResourceLocation channel,
			Consumer<RegistryFriendlyByteBuf> writer) {
		RegistryAccess access = ServerLifecycleHooks.getCurrentServer().registryAccess();
		RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
		writer.accept(buf);
		byte[] data = new byte[buf.readableBytes()];
		buf.readBytes(data);
		return new ModuleMessageS2CPayload(containerId, moduleId, channel, data);
	}
}
