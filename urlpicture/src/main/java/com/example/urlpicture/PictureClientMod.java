package com.example.urlpicture;

import com.example.urlpicture.client.PictureBlockEntityRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

@Environment(EnvType.CLIENT)
public class PictureClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(
                PictureMod.PICTURE_BLOCK_ENTITY,
                PictureBlockEntityRenderer::new
        );
    }
}
