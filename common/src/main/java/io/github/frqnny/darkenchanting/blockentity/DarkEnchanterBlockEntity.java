package io.github.frqnny.darkenchanting.blockentity;

import dev.architectury.registry.menu.ExtendedMenuDataProvider;
import io.github.frqnny.darkenchanting.init.ModBlocks;
import io.github.frqnny.darkenchanting.screen.DarkEnchanterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class DarkEnchanterBlockEntity extends BlockEntityWithBook implements ExtendedMenuDataProvider<BlockPos> {
    public DarkEnchanterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DE_BLOCK_ENTITY.get(), pos, state);
    }


    @Override
    public Component getDisplayName() {
        return Component.translatable("block.darkenchanting.dark_enchanter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        return new DarkEnchanterMenu(syncId, inv, this.worldPosition, ContainerLevelAccess.create(this.level, this.worldPosition));
    }

    @Override
    public BlockPos getExtraData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, BlockPos> getExtraDataCodec() {
        return BlockPos.STREAM_CODEC;
    }
}
