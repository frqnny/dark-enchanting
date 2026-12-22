package io.github.frqnny.darkenchanting.config;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import java.util.Optional;

public record ConfigEnchantment(String enchantmentId, boolean activated, float personalFactor,
                                float personalReceiveFactor) {
    private ConfigEnchantment(String enchantmentId, float personalFactor, boolean activated, float personalReceiveFactor) {
        this(enchantmentId, activated, personalFactor, personalReceiveFactor);
    }

    public static ConfigEnchantment of(String enchantmentId, float personalFactor, boolean activated, float personalReceiveFactor) {
        return new ConfigEnchantment(enchantmentId, personalFactor, activated, personalReceiveFactor);
    }

    public static Optional<ConfigEnchantment> getConfigEnchantmentFor(Identifier id) {
        DarkEnchantingConfig config = DarkEnchanting.CONFIG;

        for (ConfigEnchantment configEnchantment : config.configEnchantments) {
            if (id.toString().equals(configEnchantment.enchantmentId)) {
                return Optional.of(configEnchantment);
            }
        }

        return Optional.empty();
    }

    public static Optional<ConfigEnchantment> getConfigEnchantmentFor(Level world, Enchantment enchantment) {
        var registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        return getConfigEnchantmentFor(registry.getKey(enchantment));
    }
}
