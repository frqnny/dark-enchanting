package io.github.frqnny.darkenchanting.init;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static final TagKey<Block> BOOKSHELVES = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "bookshelves"));
    public static final TagKey<Enchantment> DISABLED = TagKey.create(Registries.ENCHANTMENT, DarkEnchanting.id("disabled"));
    public static final TagKey<Enchantment> LEGACY_DISABLED = TagKey.create(Registries.ENCHANTMENT, DarkEnchanting.id("enchantment/disabled"));
    public static final TagKey<Block> CRYING_OBSIDIAN = TagKey.create(Registries.BLOCK, DarkEnchanting.id("crying_obsidian"));

    public static void init() {
    }
}
