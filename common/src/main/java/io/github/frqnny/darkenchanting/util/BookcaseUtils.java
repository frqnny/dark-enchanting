package io.github.frqnny.darkenchanting.util;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.init.ModBlocks;
import io.github.frqnny.darkenchanting.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class BookcaseUtils {
    private static final int INNER_CAP = 15;
    private static final int OUTER_CAP = 29;
    private static final List<BlockPos> INNER = ring(2);
    private static final List<BlockPos> OUTER = ring(4);

    private static List<BlockPos> ring(int radius) {
        List<BlockPos> offsets = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) != radius) continue;
                if (radius == 4 && (x == 0 || z == 0)) continue;
                offsets.add(new BlockPos(x, 0, z));
            }
        }
        // Preserve the original outer shelf scoring: these two corners count twice.
        if (radius == 4) {
            offsets.add(new BlockPos(-4, 0, -4));
            offsets.add(new BlockPos(4, 0, 4));
        }
        return offsets;
    }

    public static boolean checkInnerObsidianRing(Level world, BlockPos pos) {
        // All eight paths must be clear for the full inner ring to qualify.
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;
                if (!world.isEmptyBlock(pos.offset(x, 0, z)) || !world.isEmptyBlock(pos.offset(x, 1, z))) {
                    return false;
                }
            }
        }
        return hasBase(world, pos, INNER);
    }

    public static boolean checkOuterObsidianRing(Level world, BlockPos pos) {
        return hasBase(world, pos, OUTER);
    }

    private static boolean hasBase(Level world, BlockPos pos, List<BlockPos> ring) {
        BlockPos base = pos.below();
        for (BlockPos offset : ring) {
            if (!world.getBlockState(base.offset(offset)).is(ModTags.CRYING_OBSIDIAN)) return false;
        }
        return true;
    }

    private static int countShelves(Level world, BlockPos pos, List<BlockPos> ring, int cap) {
        int count = 0;
        for (int y = 0; y <= 5; y++) {
            BlockPos layer = pos.above(y);
            for (BlockPos offset : ring) {
                if (world.getBlockState(layer.offset(offset)).is(ModTags.BOOKSHELVES) && ++count == cap) {
                    return cap;
                }
            }
        }
        return count;
    }

    public static int getBookshelfCount(Level world, BlockPos pos) {
        return checkInnerObsidianRing(world, pos) ? countShelves(world, pos, INNER, INNER_CAP) : 0;
    }

    public static int getBookshelfCount2(Level world, BlockPos pos) {
        return checkOuterObsidianRing(world, pos) ? countShelves(world, pos, OUTER, OUTER_CAP) : 0;
    }

    public static Stats inspect(Level world, BlockPos pos) {
        boolean inner = checkInnerObsidianRing(world, pos);
        boolean outer = checkOuterObsidianRing(world, pos);
        boolean conduits = checkConduits(world, pos);
        int first = inner ? countShelves(world, pos, INNER, INNER_CAP) : 0;
        int second = outer ? countShelves(world, pos, OUTER, OUTER_CAP) : 0;
        return new Stats(inner, outer, conduits, first, second);
    }

    public static int applyDiscount(int originalCost, Level world, BlockPos pos) {
        return applyDiscount(originalCost, getDiscount(world, pos));
    }

    public static int applyDiscount(int originalCost, double discount) {
        return (int) Math.ceil(originalCost * (1D - discount));
    }

    public static double getDiscount(Level world, BlockPos pos) {
        return inspect(world, pos).discount();
    }

    public static double getConduitDiscount(Level world, BlockPos pos) {
        return inspect(world, pos).conduitDiscount();
    }

    public static boolean checkConduits(Level world, BlockPos pos) {
        for (int x = -4; x <= 4; x += 8) {
            for (int z = -4; z <= 4; z += 8) {
                if (!world.getBlockState(pos.offset(x, 5, z)).is(ModBlocks.DARK_TORCH.get())
                        || !checkObsidianTower(world, pos, x, z)) return false;
            }
        }
        return true;
    }

    public static boolean checkObsidianTower(Level world, BlockPos pos, int x, int z) {
        for (int y = 0; y < 5; y++) {
            if (!world.getBlockState(pos.offset(x, y, z)).is(Blocks.OBSIDIAN)) return false;
        }
        return true;
    }

    public record Stats(boolean innerRing, boolean outerRing, boolean conduits, int innerShelves, int outerShelves) {
        public double discount() {
            double half = DarkEnchanting.CONFIG.bookshelvesDiscount / 2D;
            return innerShelves / (double) INNER_CAP * half + outerShelves / (double) OUTER_CAP * half
                    + conduitDiscount();
        }

        public double conduitDiscount() {
            return innerShelves == INNER_CAP && outerShelves == OUTER_CAP && conduits
                    ? DarkEnchanting.CONFIG.conduitDiscount : 0;
        }
    }
}
