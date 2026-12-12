package com.shermansplanet.otherverse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The 1.20.1 ImageButton (one texture sheet, hover/disabled states stacked vertically).
 * 1.20.2+ ImageButton needs WidgetSprites from the GUI atlas, which would mean re-cutting the mod's GUI art.
 */
public class TexturedButton extends Button {
    private final ResourceLocation texture;
    private final int xTexStart, yTexStart, yDiffTex, textureWidth, textureHeight;

    public TexturedButton(int x, int y, int width, int height, int xTexStart, int yTexStart, int yDiffTex,
                          ResourceLocation texture, int textureWidth, int textureHeight, OnPress onPress) {
        this(x, y, width, height, xTexStart, yTexStart, yDiffTex, texture, textureWidth, textureHeight, onPress, CommonComponents.EMPTY);
    }

    public TexturedButton(int x, int y, int width, int height, int xTexStart, int yTexStart, int yDiffTex,
                          ResourceLocation texture, int textureWidth, int textureHeight, OnPress onPress, Component message) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.texture = texture;
        this.xTexStart = xTexStart;
        this.yTexStart = yTexStart;
        this.yDiffTex = yDiffTex;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int v = this.yTexStart;
        if (!this.isActive()) v += this.yDiffTex * 2;
        else if (this.isHoveredOrFocused()) v += this.yDiffTex;
        graphics.blit(this.texture, this.getX(), this.getY(), this.xTexStart, v, this.width, this.height, this.textureWidth, this.textureHeight);
    }

    /**
     * 1.20.1 GuiGraphics#blitNineSliced (removed in 1.20.2): corners drawn as-is, edges and centre tiled.
     * Texture is assumed to be 256x256 like the original call.
     */
    public static void blitNineSliced(GuiGraphics g, ResourceLocation tex, int x, int y, int width, int height,
                                      int left, int top, int right, int bottom, int uWidth, int vHeight, int u, int v) {
        left = Math.min(left, width / 2);
        right = Math.min(right, width / 2);
        top = Math.min(top, height / 2);
        bottom = Math.min(bottom, height / 2);
        int midW = width - left - right, midH = height - top - bottom;
        int srcMidW = uWidth - left - right, srcMidH = vHeight - top - bottom;
        // corners
        g.blit(tex, x, y, u, v, left, top);
        g.blit(tex, x + width - right, y, u + uWidth - right, v, right, top);
        g.blit(tex, x, y + height - bottom, u, v + vHeight - bottom, left, bottom);
        g.blit(tex, x + width - right, y + height - bottom, u + uWidth - right, v + vHeight - bottom, right, bottom);
        // edges + centre
        repeat(g, tex, x + left, y, midW, top, u + left, v, srcMidW, top);
        repeat(g, tex, x + left, y + height - bottom, midW, bottom, u + left, v + vHeight - bottom, srcMidW, bottom);
        repeat(g, tex, x, y + top, left, midH, u, v + top, left, srcMidH);
        repeat(g, tex, x + width - right, y + top, right, midH, u + uWidth - right, v + top, right, srcMidH);
        repeat(g, tex, x + left, y + top, midW, midH, u + left, v + top, srcMidW, srcMidH);
    }

    private static void repeat(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h, int u, int v, int srcW, int srcH) {
        if (w <= 0 || h <= 0 || srcW <= 0 || srcH <= 0) return;
        for (int dx = 0; dx < w; dx += srcW) {
            for (int dy = 0; dy < h; dy += srcH) {
                g.blit(tex, x + dx, y + dy, u, v, Math.min(srcW, w - dx), Math.min(srcH, h - dy));
            }
        }
    }
}
