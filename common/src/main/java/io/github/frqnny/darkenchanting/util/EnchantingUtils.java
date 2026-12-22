package io.github.frqnny.darkenchanting.util;

import io.github.frqnny.darkenchanting.config.ConfigEnchantment;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class EnchantingUtils {
    private static boolean disabled(Level level, Enchantment enchantment) {
        return TagUtils.isEnchantmentDisabled(level, enchantment)
                || ConfigEnchantment.getConfigEnchantmentFor(level, enchantment).filter(config -> !config.activated()).isPresent();
    }

    public static boolean canEdit(Level level, ItemStack stack, Enchantment enchantment) {
        return !disabled(level, enchantment) && enchantment.getMaxLevel() >= 1 && enchantment.canEnchant(stack);
    }

    public static boolean compatible(Holder<Enchantment> candidate, Object2IntMap<Holder<Enchantment>> proposed) {
        for (var entry : proposed.object2IntEntrySet()) {
            if (entry.getIntValue() > 0 && !candidate.equals(entry.getKey())
                    && !Enchantment.areCompatible(candidate, entry.getKey())) {
                return false;
            }
        }
        return true;
    }

    // Only explicit changes are editable. Omitted or unchanged enchantments survive, including legacy levels.
    @Nullable
    public static Failure validate(Level level, ItemStack stack, Object2IntMap<Holder<Enchantment>> requested,
                                   Object2IntMap<Holder<Enchantment>> current) {
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var proposed = new Object2IntOpenHashMap<>(current);
        boolean changed = false;
        for (var entry : requested.object2IntEntrySet()) {
            var holder = entry.getKey();
            int target = entry.getIntValue();
            if (holder.unwrapKey().flatMap(registry::get).orElse(null) != holder) return Failure.UNKNOWN;
            if (target == current.getInt(holder)) continue;
            var enchantment = holder.value();
            if (target < 0 || target > Math.min(255, enchantment.getMaxLevel())
                    || (target > 0 && target < enchantment.getMinLevel())) return Failure.LEVEL;
            if (disabled(level, enchantment)) return Failure.DISABLED;
            if (!enchantment.canEnchant(stack)) return Failure.UNSUPPORTED;
            proposed.put(holder, target);
            changed = true;
        }
        if (!changed) return Failure.NO_CHANGE;

        // Check after all removals so replacing mutually exclusive enchantments works in either order.
        for (var entry : requested.object2IntEntrySet()) {
            if (entry.getIntValue() > 0 && entry.getIntValue() != current.getInt(entry.getKey())
                    && !compatible(entry.getKey(), proposed)) return Failure.CONFLICT;
        }
        return null;
    }

    public static void applyChanges(ItemStack result, Object2IntMap<Holder<Enchantment>> requested) {
        var updated = new ItemEnchantments.Mutable(result.getEnchantments());
        for (var entry : requested.object2IntEntrySet()) {
            if (result.getEnchantments().getLevel(entry.getKey()) != entry.getIntValue()) {
                updated.set(entry.getKey(), entry.getIntValue());
            }
        }
        result.set(DataComponents.ENCHANTMENTS, updated.toImmutable());
    }

    public static Object2IntMap<Holder<Enchantment>> getEnchantmentMap(ItemStack stack) {
        Object2IntMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
        var stackEnchantments = stack.getEnchantments().entrySet();
        for (var entry : stackEnchantments) {
            enchantments.put(entry.getKey(), entry.getIntValue());
        }
        return enchantments;
    }

    public enum Failure {
        CLOSED, STALE, TABLE, ITEM, NO_CHANGE, UNDAMAGED, XP, COST,
        POSITION, LEVEL, DISABLED, UNSUPPORTED, CONFLICT, UNKNOWN;

        public boolean suspicious() {
            return switch (this) {
                case POSITION, LEVEL, DISABLED, UNSUPPORTED, CONFLICT, UNKNOWN -> true;
                default -> false;
            };
        }
    }
}
