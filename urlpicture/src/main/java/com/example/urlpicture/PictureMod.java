package com.example.urlpicture;

import com.example.urlpicture.block.PictureBlock;
import com.example.urlpicture.block.PictureBlockEntity;
import com.example.urlpicture.net.ModNetworking;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;

import net.minecraft.block.Block;
import net.minecraft.block.Material;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class PictureMod implements ModInitializer {
    public static final String MOD_ID = "urlpicture";

    public static Block PICTURE_BLOCK;
    public static Item PICTURE_ITEM;
    public static BlockEntityType<PictureBlockEntity> PICTURE_BLOCK_ENTITY;

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        PICTURE_BLOCK = Registry.register(
                Registry.BLOCK, id("picture"),
                new PictureBlock(FabricBlockSettings.of(Material.WOOD).strength(1.0f).nonOpaque())
        );

        PICTURE_ITEM = Registry.register(
                Registry.ITEM, id("picture"),
                new BlockItem(PICTURE_BLOCK, new FabricItemSettings().group(ItemGroup.DECORATIONS))
        );

        PICTURE_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE, id("picture"),
                FabricBlockEntityTypeBuilder.create(PictureBlockEntity::new, PICTURE_BLOCK).build()
        );

        ModNetworking.registerServerReceivers();
    }
}
