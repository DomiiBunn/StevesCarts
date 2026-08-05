package vswe.stevescarts.entity.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import vswe.stevescarts.StevesCarts;

/**
 * Server &rarr; client "modules changed" sync, sent to all players tracking a cart when its screen
 * closes. Replaces the old {@code CartUpdateS2CPacket}.
 */
public record CartUpdateModulesPayload(int entityId, CompoundTag data) implements CustomPacketPayload {

	public static final Type<CartUpdateModulesPayload> TYPE = new Type<>(StevesCarts.id("update_modules"));

	public static final StreamCodec<RegistryFriendlyByteBuf, CartUpdateModulesPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CartUpdateModulesPayload::entityId,
			ByteBufCodecs.TRUSTED_COMPOUND_TAG, CartUpdateModulesPayload::data,
			CartUpdateModulesPayload::new);

	@Override
	public Type<CartUpdateModulesPayload> type() {
		return TYPE;
	}
}
