package com.example.urlpicture.client;

import com.example.urlpicture.block.PictureBlock;
import com.example.urlpicture.block.PictureBlockEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3f;

@Environment(EnvType.CLIENT)
public class PictureBlockEntityRenderer implements BlockEntityRenderer<PictureBlockEntity> {

    // полная яркость, чтобы картинка всегда была хорошо видна
    private static final int FULL_LIGHT = 0x00F000F0;

    public PictureBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {}

    @Override
    public void render(PictureBlockEntity be, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        String url = be.getUrl();
        if (url == null || url.isEmpty()) return;

        Identifier tex = TextureCache.get(url);
        if (tex == null) return;  // ещё грузится или не удалось

        Direction facing = be.getCachedState().get(PictureBlock.FACING);

        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);

        switch (facing) {
            case NORTH -> { /* лицо к -Z, поворот не нужен */ }
            case SOUTH -> matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(180));
            case WEST  -> matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(90));
            case EAST  -> matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(-90));
            default -> {}
        }

        float z = -0.5f - 0.001f;   // чуть перед лицевой гранью
        float min = -0.5f + 0.0625f; // отступ-рамка 1 px
        float max =  0.5f - 0.0625f;

        Matrix4f m = matrices.peek().getPositionMatrix();
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getText(tex));

        // против часовой при взгляде со стороны -Z
        vertex(vc, m, min, min, z, 0f, 1f);
        vertex(vc, m, max, min, z, 1f, 1f);
        vertex(vc, m, max, max, z, 1f, 0f);
        vertex(vc, m, min, max, z, 0f, 0f);

        matrices.pop();
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float z, float u, float v) {
        vc.vertex(m, x, y, z).color(255, 255, 255, 255).texture(u, v).light(FULL_LIGHT).next();
    }
}
