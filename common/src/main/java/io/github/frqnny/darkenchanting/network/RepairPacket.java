package io.github.frqnny.darkenchanting.network;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RepairPacket(int menuId, int stateId, BlockPos pos) implements CustomPacketPayload {
    public static final Identifier APPLY_REPAIR = DarkEnchanting.id("apply_repair");
    public static final StreamCodec<RegistryFriendlyByteBuf, RepairPacket> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RepairPacket::menuId,
            ByteBufCodecs.VAR_INT, RepairPacket::stateId,
            BlockPos.STREAM_CODEC, RepairPacket::pos,
            RepairPacket::new
    );
    public static final CustomPacketPayload.Type<RepairPacket> PACKET_ID = new CustomPacketPayload.Type<>(APPLY_REPAIR);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }
}
