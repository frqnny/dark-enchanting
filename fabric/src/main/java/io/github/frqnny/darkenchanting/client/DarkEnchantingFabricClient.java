package io.github.frqnny.darkenchanting.client;

import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import io.github.frqnny.darkenchanting.client.renderer.DarkEnchanterBlockEntityRenderer;
import io.github.frqnny.darkenchanting.init.ModBlocks;
import net.fabricmc.api.ClientModInitializer;

public final class DarkEnchantingFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DarkEnchantingClient.init();
        BlockEntityRendererRegistry.register(ModBlocks.DE_BLOCK_ENTITY.get(), DarkEnchanterBlockEntityRenderer::new);
    }
}
