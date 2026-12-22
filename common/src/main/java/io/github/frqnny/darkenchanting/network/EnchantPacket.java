package io.github.frqnny.darkenchanting.network;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantPacket(int menuId, int stateId, BlockPos pos,
                            Object2IntMap<Holder<Enchantment>> enchantments) implements CustomPacketPayload {
    public static final Identifier APPLY_ENCHANTMENTS = DarkEnchanting.id("apply_enchantments");
    public static final CustomPacketPayload.Type<EnchantPacket> PACKET_ID = new CustomPacketPayload.Type<>(APPLY_ENCHANTMENTS);

    private static final StreamCodec<RegistryFriendlyByteBuf, Object2IntMap<Holder<Enchantment>>> ENCHANTMENTS =
            ByteBufCodecs.map(Object2IntOpenHashMap::new, ByteBufCodecs.holderRegistry(Registries.ENCHANTMENT),
                    ByteBufCodecs.VAR_INT, 1024);
    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantPacket> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EnchantPacket::menuId,
            ByteBufCodecs.VAR_INT, EnchantPacket::stateId,
            BlockPos.STREAM_CODEC, EnchantPacket::pos,
            ENCHANTMENTS, EnchantPacket::enchantments,
            EnchantPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }
}
