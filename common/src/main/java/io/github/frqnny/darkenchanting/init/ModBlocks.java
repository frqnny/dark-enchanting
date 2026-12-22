package io.github.frqnny.darkenchanting.init;

import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.block.DarkConduitBlock;
import io.github.frqnny.darkenchanting.block.DarkEnchanterBlock;
import io.github.frqnny.darkenchanting.block.WallDarkConduitBlock;
import io.github.frqnny.darkenchanting.blockentity.DarkEnchanterBlockEntity;
import io.github.frqnny.darkenchanting.util.PlatformHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {
    public static RegistrySupplier<DarkEnchanterBlock> DARK_ENCHANTER;
    public static RegistrySupplier<DarkConduitBlock> DARK_TORCH;
    public static RegistrySupplier<WallDarkConduitBlock> DARK_TORCH_WALL;
    public static RegistrySupplier<BlockEntityType<DarkEnchanterBlockEntity>> DE_BLOCK_ENTITY;


    public static void init() {
        Registrar<Block> blocks = DarkEnchanting.MANAGER.get().get(Registries.BLOCK);
        DARK_TORCH = blocks.register(DarkConduitBlock.ID, () ->
                new DarkConduitBlock(ParticleTypes.FLAME, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH).setId(ResourceKey.create(Registries.BLOCK, DarkConduitBlock.ID))));
        DARK_TORCH_WALL = blocks.register(WallDarkConduitBlock.ID, () ->
                new WallDarkConduitBlock(ParticleTypes.FLAME, BlockBehaviour.Properties.ofFullCopy(Blocks.WALL_TORCH).setId(ResourceKey.create(Registries.BLOCK, WallDarkConduitBlock.ID))));
        DARK_ENCHANTER = blocks.register(DarkEnchanterBlock.ID, () ->
                new DarkEnchanterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE).requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, DarkEnchanterBlock.ID))));
        Registrar<BlockEntityType<?>> blockEntities = DarkEnchanting.MANAGER.get().get(Registries.BLOCK_ENTITY_TYPE);
        DE_BLOCK_ENTITY = blockEntities.register(DarkEnchanterBlock.ID, () -> PlatformHelper.createBlockEntity(DarkEnchanterBlockEntity::new, DARK_ENCHANTER.get()));
    }
}
