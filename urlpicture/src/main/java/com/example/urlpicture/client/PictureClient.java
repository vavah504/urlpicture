package com.example.urlpicture.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public final class PictureClient {
    private PictureClient() {}

    public static void openScreen(BlockPos pos) {
        MinecraftClient.getInstance().setScreen(new PictureScreen(pos));
    }
}
