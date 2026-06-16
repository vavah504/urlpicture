package com.example.urlpicture.net;

import com.example.urlpicture.PictureMod;
import com.example.urlpicture.block.PictureBlockEntity;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class ModNetworking {
    // пакет клиент -> сервер: установить URL картины
    public static final Identifier SET_URL = PictureMod.id("set_url");

    public static final int MAX_URL_LENGTH = 512;

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(SET_URL, (server, player, handler, buf, responseSender) -> {
            BlockPos pos = buf.readBlockPos();
            String url = buf.readString(MAX_URL_LENGTH);

            server.execute(() -> {
                // базовые проверки безопасности
                if (url.length() > MAX_URL_LENGTH) return;
                if (!url.isEmpty() && !(url.startsWith("http://") || url.startsWith("https://"))) return;
                // игрок должен иметь право менять блок в этой точке
                if (!player.getWorld().canPlayerModifyAt(player, pos)) return;
                // блок должен быть близко (анти-чит на дальность)
                if (player.getBlockPos().getSquaredDistance(pos) > 64 * 64) return;

                if (player.getWorld().getBlockEntity(pos) instanceof PictureBlockEntity be) {
                    be.setUrl(url);
                }
            });
        });
    }
}
