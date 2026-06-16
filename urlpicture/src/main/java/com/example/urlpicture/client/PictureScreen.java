package com.example.urlpicture.client;

import com.example.urlpicture.block.PictureBlockEntity;
import com.example.urlpicture.net.ModNetworking;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class PictureScreen extends Screen {
    private final BlockPos pos;
    private TextFieldWidget urlField;

    public PictureScreen(BlockPos pos) {
        super(Text.literal("URL-картина"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.urlField = new TextFieldWidget(this.textRenderer, cx - 150, cy - 10, 300, 20, Text.literal("URL"));
        this.urlField.setMaxLength(ModNetworking.MAX_URL_LENGTH);

        // подставить текущий URL, если он уже задан
        if (this.client != null && this.client.world != null
                && this.client.world.getBlockEntity(pos) instanceof PictureBlockEntity be) {
            this.urlField.setText(be.getUrl());
        }

        // и рисуется, и принимает клики/ввод через систему виджетов
        addDrawableChild(this.urlField);
        setInitialFocus(this.urlField);

        // Кнопка "Применить" — явно активная
        ButtonWidget applyBtn = new ButtonWidget(cx - 100, cy + 20, 95, 20,
                Text.literal("Применить"), btn -> apply());
        applyBtn.active = true;
        addDrawableChild(applyBtn);

        // Кнопка "Очистить"
        ButtonWidget clearBtn = new ButtonWidget(cx + 5, cy + 20, 95, 20,
                Text.literal("Очистить"), btn -> {
            this.urlField.setText("");
            apply();
        });
        clearBtn.active = true;
        addDrawableChild(clearBtn);
    }

    private void apply() {
        String url = this.urlField.getText().trim();
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeString(url);
        ClientPlayNetworking.send(ModNetworking.SET_URL, buf);
        close();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Enter — тоже применяет ссылку
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            apply();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, this.textRenderer,
                Text.literal("Вставьте прямую ссылку на изображение (PNG / JPG)"),
                this.width / 2, this.height / 2 - 34, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
