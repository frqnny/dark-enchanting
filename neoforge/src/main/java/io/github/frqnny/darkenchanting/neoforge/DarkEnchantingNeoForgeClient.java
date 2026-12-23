package io.github.frqnny.darkenchanting.neoforge;

import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.block.DarkEnchanterBlock;
import io.github.frqnny.darkenchanting.blockentity.DarkEnchanterBlockEntity;
import io.github.frqnny.darkenchanting.client.DarkEnchantingClient;
import io.github.frqnny.darkenchanting.client.renderer.DarkEnchanterBlockEntityRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.EnchantTableRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = DarkEnchanting.MOD_ID, dist = Dist.CLIENT)
public final class DarkEnchantingNeoForgeClient {

    public DarkEnchantingNeoForgeClient(IEventBus modBus) {
        DarkEnchantingClient.init();
        modBus.addListener(this::registerRenderers);
    }

    private void registerRenderers(RegisterEvent event) {
        BlockEntityRendererProvider<DarkEnchanterBlockEntity, EnchantTableRenderState> provider =
                DarkEnchanterBlockEntityRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, DarkEnchanterBlock.ID,
                () -> provider);
    }
}