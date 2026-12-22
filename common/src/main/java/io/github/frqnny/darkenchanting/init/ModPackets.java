package io.github.frqnny.darkenchanting.init;

import dev.architectury.networking.NetworkManager;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.network.EnchantPacket;
import io.github.frqnny.darkenchanting.network.RepairPacket;
import io.github.frqnny.darkenchanting.screen.DarkEnchanterScreenHandler;
import io.github.frqnny.darkenchanting.util.BookcaseUtils;
import io.github.frqnny.darkenchanting.util.CostUtils;
import io.github.frqnny.darkenchanting.util.EnchantingUtils;
import io.github.frqnny.darkenchanting.util.EnchantingUtils.Failure;
import io.github.frqnny.darkenchanting.util.PlayerUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;

public class ModPackets {
    private static final Map<ServerPlayer, Long> LAST_WARNING = new WeakHashMap<>();

    public static void init() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, EnchantPacket.PACKET_ID, EnchantPacket.PACKET_CODEC,
                (packet, context) -> context.queue(() -> handle((ServerPlayer) context.getPlayer(),
                        packet.menuId(), packet.stateId(), packet.pos(), packet.enchantments())));
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, RepairPacket.PACKET_ID, RepairPacket.PACKET_CODEC,
                (packet, context) -> context.queue(() -> handle((ServerPlayer) context.getPlayer(),
                        packet.menuId(), packet.stateId(), packet.pos(), null)));
    }

    private static void handle(ServerPlayer player, int menuId, int stateId, BlockPos requestedPos,
                               @Nullable Object2IntMap<Holder<Enchantment>> requested) {
        boolean repair = requested == null;
        if (!(player.containerMenu instanceof DarkEnchanterScreenHandler menu) || menu.containerId != menuId) {
            reject(player, null, repair, Failure.CLOSED);
            return;
        }
        if (!menu.stillValid(player) || !player.isAlive() || player.isSpectator()) {
            reject(player, menu, repair, Failure.TABLE);
            return;
        }
        BlockPos pos = menu.getPos();
        if (!pos.equals(requestedPos)) {
            reject(player, menu, repair, Failure.POSITION);
            return;
        }
        if (menu.getStateId() != stateId) {
            reject(player, menu, repair, Failure.STALE);
            return;
        }

        ItemStack stack = menu.getEnchantStack();
        if (stack.isEmpty() || stack.getCount() != 1 || !menu.inv.canPlaceItem(0, stack)) {
            reject(player, menu, repair, Failure.ITEM);
            return;
        }

        var level = player.level();
        ItemStack result = stack.copy();
        int baseCost;
        if (repair) {
            if (!stack.isDamageableItem() || !stack.isDamaged()) {
                reject(player, menu, true, Failure.UNDAMAGED);
                return;
            }
            baseCost = CostUtils.getRepairCost(stack);
            result.setDamageValue(0);
        } else {
            var current = EnchantingUtils.getEnchantmentMap(stack);
            Failure failure = EnchantingUtils.validate(level, stack, requested, current);
            if (failure != null) {
                reject(player, menu, false, failure);
                return;
            }
            baseCost = CostUtils.getExperienceCost(level, requested, current);
            EnchantingUtils.applyChanges(result, requested);
        }

        int cost = BookcaseUtils.applyDiscount(baseCost, level, pos);
        int available = PlayerUtils.getTotalExperience(player);
        if (cost == Integer.MIN_VALUE || (long) available - cost > Integer.MAX_VALUE
                || (cost < 0 && (repair || DarkEnchanting.CONFIG.takingOffLevelsCostsXP || baseCost >= 0))) {
            reject(player, menu, repair, Failure.COST);
            return;
        }
        if (!player.isCreative() && cost > available) {
            reject(player, menu, repair, Failure.XP);
            return;
        }

        PlayerUtils.syncExperience(player, available);
        PlayerUtils.modifyExperience(player, -cost);
        menu.getSlot(0).set(result);
        if (!repair) {
            player.awardStat(Stats.ENCHANT_ITEM);
            CriteriaTriggers.ENCHANTED_ITEM.trigger(player, result, 1);
        }
        player.closeContainer();
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS,
                1.0F, level.getRandom().nextFloat() * 0.2F + 0.9F);
    }

    private static void reject(ServerPlayer player, @Nullable DarkEnchanterScreenHandler menu, boolean repair, Failure failure) {
        if (menu != null) {
            if (failure.suspicious() || failure == Failure.TABLE) player.closeContainer();
            else menu.sendAllDataToRemote();
        }
        String operation = repair ? "repair" : "enchant";
        String reason = failure.name().toLowerCase(Locale.ROOT);
        Component detail = Component.translatable("message.darkenchanting.reason." + reason);
        player.sendSystemMessage(Component.translatable("message.darkenchanting.rejected." + operation, detail));

        if (!failure.suspicious()) return;
        long now = System.nanoTime();
        Long last = LAST_WARNING.get(player);
        if (last != null && now - last < TimeUnit.SECONDS.toNanos(30)) return;
        LAST_WARNING.put(player, now);

        String name = player.getGameProfile().name();
        DarkEnchanting.LOGGER.warn("Rejected invalid {} packet from {} ({}): {}", operation, name, player.getUUID(), reason);
        var server = player.level().getServer();
        if (server.isDedicatedServer()) {
            var players = server.getPlayerList();
            Component warning = Component.translatable("message.darkenchanting.operator", name, detail);
            for (var recipient : players.getPlayers()) {
                if (players.isOp(recipient.nameAndId())) recipient.sendSystemMessage(warning);
            }
        }
    }
}
