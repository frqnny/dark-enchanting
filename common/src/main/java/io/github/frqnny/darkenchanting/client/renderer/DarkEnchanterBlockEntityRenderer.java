package io.github.frqnny.darkenchanting.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.blockentity.DarkEnchanterBlockEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.EnchantTableRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class DarkEnchanterBlockEntityRenderer implements BlockEntityRenderer<DarkEnchanterBlockEntity, EnchantTableRenderState> {
    private static final SpriteId BOOK_TEX = new SpriteId(TextureAtlas.LOCATION_BLOCKS, DarkEnchanting.id("entity/book1"));
    private final BookModel book;
    private final SpriteGetter sprites;

    public DarkEnchanterBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        book = new BookModel(ctx.bakeLayer(ModelLayers.BOOK));
        sprites = ctx.sprites();
    }

    @Override
    public EnchantTableRenderState createRenderState() {
        return new EnchantTableRenderState();
    }

    @Override
    public void extractRenderState(DarkEnchanterBlockEntity entity, EnchantTableRenderState state, float delta,
                                   Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, delta, cameraPos, overlay);
        state.time = entity.ticks + delta;
        state.flip = Mth.lerp(delta, entity.pageAngle, entity.nextPageAngle);
        state.open = Mth.lerp(delta, entity.pageTurningSpeed, entity.nextPageTurningSpeed);
        float rotation = entity.bookRotation - entity.bookRotationPrev;
        while (rotation >= Math.PI) rotation -= Mth.TWO_PI;
        while (rotation < -Math.PI) rotation += Mth.TWO_PI;
        state.yRot = entity.bookRotationPrev + rotation * delta;
    }

    @Override
    public void submit(EnchantTableRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5F, 0.75F, 0.5F);
        pose.translate(0.0F, 0.1F + Mth.sin(state.time * 0.1F) * 0.01F, 0.0F);
        pose.rotate(Axis.YP, -state.yRot);
        pose.rotateDegrees(Axis.ZP, 80.0F);
        float left = Mth.frac(state.flip + 0.25F) * 1.6F - 0.3F;
        float right = Mth.frac(state.flip + 0.75F) * 1.6F - 0.3F;
        BookModel.State animation = BookModel.State.forAnimation(state.time,
                Math.clamp(left, 0.0F, 1.0F), Math.clamp(right, 0.0F, 1.0F), state.open);
        collector.submitModel(book, animation, pose, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, BOOK_TEX, sprites, 0);
        if (state.breakProgress != null) {
            collector.order(1).submitCrumblingOverlay(book, animation, pose, BOOK_TEX.renderType(book.renderType()),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        pose.popPose();
    }
}
