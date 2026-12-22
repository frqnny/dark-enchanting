package io.github.frqnny.darkenchanting.block;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public class WallDarkConduitBlock extends WallTorchBlock {
    public static final Identifier ID = DarkEnchanting.id("wall_dark_conduit");

    public WallDarkConduitBlock(SimpleParticleType simpleParticleType, Properties settings) {
        super(simpleParticleType, settings);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        Direction direction = state.getValue(FACING);
        double d = (double) pos.getX() + 0.5D;
        double e = (double) pos.getY() + 0.8D;
        double f = (double) pos.getZ() + 0.5D;
        Direction direction2 = direction.getOpposite();
        world.addParticle(ParticleTypes.ENCHANT, d + 0.27D * (double) direction2.getStepX(), e + 0.22D, f + 0.27D * (double) direction2.getStepZ(), 0.0D, -0.3D, 0.0D);
        world.addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), d + 0.27D * (double) direction2.getStepX(), e + 0.22D, f + 0.27D * (double) direction2.getStepZ(), 0.0D, 0.0D, 0.0D);
    }
}