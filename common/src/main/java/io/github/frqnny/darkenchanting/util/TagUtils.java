package io.github.frqnny.darkenchanting.util;

import io.github.frqnny.darkenchanting.init.ModTags;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

public class TagUtils {

    public static boolean isEnchantmentDisabled(Level world, Enchantment enchantment) {
        Registry<Enchantment> registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var regEntry = registry.wrapAsHolder(enchantment);
        return regEntry.is(ModTags.DISABLED) || regEntry.is(ModTags.LEGACY_DISABLED);
    }

    public static boolean isEnchantmentTreasure(Level world, Enchantment enchantment) {
        Registry<Enchantment> registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var regEntry = registry.wrapAsHolder(enchantment);
        return regEntry.is(EnchantmentTags.TREASURE);
    }

    public static boolean isEnchantmentCurse(Level world, Enchantment enchantment) {
        Registry<Enchantment> registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var regEntry = registry.wrapAsHolder(enchantment);
        return regEntry.is(EnchantmentTags.CURSE);
    }
}
