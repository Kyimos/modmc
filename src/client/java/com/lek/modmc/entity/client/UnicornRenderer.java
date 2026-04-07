package com.lek.modmc.entity.client;

import com.lek.modmc.ModMc;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.resources.Identifier;

public class UnicornRenderer extends PigRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModMc.MOD_ID, "textures/entity/unicorn.png");

    public UnicornRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.PigRenderState state) {
        return TEXTURE;
    }
}
