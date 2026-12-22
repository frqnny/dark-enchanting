package io.github.frqnny.darkenchanting.item;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TableUpgradeItem extends Item {
    public static final Identifier ID = DarkEnchanting.id("table_upgrade");

    public TableUpgradeItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = world.getBlockState(pos);
        if (state.is(Blocks.ENCHANTING_TABLE)) {
            world.setBlockAndUpdate(pos, ModBlocks.DARK_ENCHANTER.get().defaultBlockState());
            context.getItemInHand().shrink(1);
            return InteractionResult.SUCCESS;
        } else if (context.getPlayer() != null) {
            context.getPlayer().sendOverlayMessage(Component.translatable("message.darkenchanting.table_upgrade"));
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        user.sendOverlayMessage(Component.translatable("message.darkenchanting.table_upgrade"));
        return super.use(world, user, hand);
    }
}
