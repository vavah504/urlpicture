
package com.example.urlpicture.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Кэш изображений по URL. На клиенте скачивает картинку, превращает её в
 * динамическую текстуру и возвращает Identifier для рендера.
 * Пишет подробный лог в latest.log с префиксом [urlpicture].
 */
@Environment(EnvType.CLIENT)
public final class TextureCache {
    private static final Logger LOG = LoggerFactory.getLogger("urlpicture");

    private static final int MAX_BYTES = 8 * 1024 * 1024;  // 8 МБ лимит
    private static final int TIMEOUT_MS = 30000;           // 30 секунд (для медленной сети)

    private static final Map<String, Identifier> READY = new ConcurrentHashMap<>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

    private TextureCache() {}

    /** Вернёт Identifier текстуры, либо null если ещё грузится / не удалось. */
    public static Identifier get(String url) {
        if (url == null || url.isEmpty()) return null;
        Identifier ready = READY.get(url);
        if (ready != null) return ready;
        if (FAILED.contains(url)) return null;
        if (LOADING.add(url)) {
            LOG.info("[urlpicture] Начинаю загрузку картинки: {}", url);
            startDownload(url);
        }
        return null;
    }

    private static void startDownload(String url) {
        CompletableFuture.runAsync(() -> {
            try {
                byte[] data = fetch(url);
                LOG.info("[urlpicture] Скачано {} байт, создаю текстуру…", data.length);

                MinecraftClient.getInstance().execute(() -> {
                    try {
                        NativeImage image = NativeImage.read(new ByteArrayInputStream(data));
                        NativeImageBackedTexture tex = new NativeImageBackedTexture(image);
                        String name = "urlpicture/" + Integer.toHexString(url.hashCode());
                        Identifier id = MinecraftClient.getInstance()
                                .getTextureManager().registerDynamicTexture(name, tex);
                        READY.put(url, id);
                        LOG.info("[urlpicture] Текстура готова ({}x{}): {}",
                                image.getWidth(), image.getHeight(), id);
                    } catch (Throwable t) {
                        FAILED.add(url);
                        LOG.error("[urlpicture] Не удалось создать текстуру из данных. "
                                + "Возможно, это не картинка PNG/JPG (ссылка ведёт на страницу, а не на файл).", t);
                    } finally {
                        LOADING.remove(url);
                    }
                });
            } catch (Throwable t) {
                FAILED.add(url);
                LOADING.remove(url);
                LOG.error("[urlpicture] Ошибка при скачивании картинки по ссылке: {}", url, t);
            }
        });
    }

    private static byte[] fetch(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        String proto = url.getProtocol();
        if (!"http".equals(proto) && !"https".equals(proto)) {
            throw new IOException("Недопустимый протокол: " + proto + " (нужен http или https)");
        }
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setConnectTimeout(TIMEOUT_MS);
        con.setReadTimeout(TIMEOUT_MS);
        con.setInstanceFollowRedirects(true);
        con.setRequestProperty("User-Agent", "Mozilla/5.0 (Minecraft-URLPicture/1.0)");
        con.setRequestProperty("Accept", "image/*");

        int code = con.getResponseCode();
        LOG.info("[urlpicture] HTTP-ответ: {} {}", code, con.getResponseMessage());

        String ctype = con.getContentType();
        if (ctype != null) {
            LOG.info("[urlpicture] Content-Type: {}", ctype);
        }

        if (code / 100 != 2) {
            throw new IOException("Сервер ответил кодом HTTP " + code
                    + " (ссылка недоступна или ведёт не на файл картинки)");
        }

        int declared = con.getContentLength();
        if (declared > MAX_BYTES) {
            throw new IOException("Файл слишком большой: " + declared + " байт (лимит " + MAX_BYTES + ")");
        }

        try (InputStream in = con.getInputStream();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] tmp = new byte[8192];
            int total = 0, r;
            while ((r = in.read(tmp)) != -1) {
                total += r;
                if (total > MAX_BYTES) {
                    throw new IOException("Файл слишком большой (превышен лимит " + MAX_BYTES + " байт)");
                }
                bos.write(tmp, 0, r);
            }
            if (total == 0) {
                throw new IOException("Сервер вернул пустой ответ (0 байт)");
            }
            return bos.toByteArray();
        } finally {
            con.disconnect();
        }
    }
}