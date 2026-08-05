package vswe.stevescarts.entity.network;

import java.util.function.Consumer;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import vswe.stevescarts.StevesCarts;

/**
 * Client &rarr; server per-module (or menu-level, {@code moduleId == -1}) message.
 *
 * <p>Routing key is {@code containerId} (locates the open menu) + {@code moduleId} + {@code channel}.
 * The payload carries an opaque {@code byte[]} written/read through the {@code Consumer<RegistryFriendlyByteBuf>}
 * closures, preserving Cotton's {@code buf ->} ergonomics.</p>
 */
public record ModuleMessageC2SPayload(int containerId, int moduleId, ResourceLocation channel, byte[] data)
		implements CustomPacketPayload {

	public static final Type<ModuleMessageC2SPayload> TYPE = new Type<>(StevesCarts.id("module_msg_c2s"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ModuleMessageC2SPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ModuleMessageC2SPayload::containerId,
			ByteBufCodecs.VAR_INT, ModuleMessageC2SPayload::moduleId,
			ResourceLocation.STREAM_CODEC, ModuleMessageC2SPayload::channel,
			ByteBufCodecs.BYTE_ARRAY, ModuleMessageC2SPayload::data,
			ModuleMessageC2SPayload::new);

	@Override
	public Type<ModuleMessageC2SPayload> type() {
		return TYPE;
	}

	/**
	 * Buffers the writer closure into a {@code byte[]}. Always invoked client-side (widget clicks),
	 * so the registry access is sourced from the client.
	 */
	public static ModuleMessageC2SPayload of(int containerId, int moduleId, ResourceLocation channel,
			Consumer<RegistryFriendlyByteBuf> writer) {
		RegistryAccess access = Minecraft.getInstance().player.registryAccess();
		RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
		writer.accept(buf);
		byte[] data = new byte[buf.readableBytes()];
		buf.readBytes(data);
		return new ModuleMessageC2SPayload(containerId, moduleId, channel, data);
	}
}
