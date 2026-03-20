package com.bundlex.gui;

import com.bundlex.update.UpdateInfo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.List;

public final class ModUpdateAlertScreen extends Screen {
    private static final Identifier LOGO_TEXTURE = Identifier.of("bundlex", "textures/gui/update_logo.png");

    private final TitleScreen parent;
    private final UpdateInfo updateInfo;
    private int boxX;
    private int boxY;
    private int boxW;
    private int boxH;

    public ModUpdateAlertScreen(TitleScreen parent, UpdateInfo updateInfo) {
        super(Text.translatable("screen.bundlex.update_alert.title"));
        this.parent = parent;
        this.updateInfo = updateInfo;
    }

    @Override
    protected void init() {
        this.boxW = 308;
        this.boxH = 182;
        this.boxX = (this.width - this.boxW) / 2;
        this.boxY = (this.height - this.boxH) / 2;

        int buttonY = this.boxY + this.boxH - 36;
        int leftButtonX = this.boxX + 14;
        int rightButtonX = this.boxX + this.boxW - 132;

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("screen.bundlex.update_alert.button.update"), button -> this.openUpdateAndCloseGame())
                .dimensions(leftButtonX, buttonY, 118, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("screen.bundlex.update_alert.button.later"), button -> this.closePopup())
                .dimensions(rightButtonX, buttonY, 118, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, argb(255, 0, 0, 0));

        long now = Util.getMeasuringTimeMs();
        int pulse = (int) ((Math.sin(now / 140.0) + 1.0) * 16.0);
        int outer = argb(220, 18 + pulse / 4, 8, 28 + pulse / 3);
        int inner = argb(215, 38, 18, 53);
        int glow = argb(180, 168, 84 + pulse, 220);
        int accent = argb(255, 181, 90, 235);

        context.fill(this.boxX - 2, this.boxY - 2, this.boxX + this.boxW + 2, this.boxY + this.boxH + 2, outer);
        context.fill(this.boxX, this.boxY, this.boxX + this.boxW, this.boxY + this.boxH, inner);

        context.fillGradient(this.boxX + 1, this.boxY + 1, this.boxX + this.boxW - 1, this.boxY + 34, glow, argb(20, 181, 90, 235));
        context.fill(this.boxX + 1, this.boxY + 35, this.boxX + this.boxW - 1, this.boxY + 36, accent);

        int portraitX = this.boxX + 14;
        int portraitY = this.boxY + 48;
        int portraitW = 82;
        int portraitH = 82;
        context.fill(portraitX - 1, portraitY - 1, portraitX + portraitW + 1, portraitY + portraitH + 1, argb(240, 132, 64, 176));
        context.fill(portraitX, portraitY, portraitX + portraitW, portraitY + portraitH, argb(245, 30, 22, 40));
        context.fillGradient(portraitX + 2, portraitY + 2, portraitX + portraitW - 2, portraitY + portraitH - 2, argb(220, 100, 50, 138), argb(110, 45, 28, 62));

        if (this.client != null && this.client.getResourceManager().getResource(LOGO_TEXTURE).isPresent()) {
            int logoSize = portraitW - 10;
            if (!this.tryDrawLogoTextureCompat(context, portraitX + 5, portraitY + 5, logoSize)) {
                this.drawLogoFallback(context, portraitX, portraitY);
            }
        } else {
            this.drawLogoFallback(context, portraitX, portraitY);
        }

        context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("screen.bundlex.update_alert.mod_name"), this.boxX + this.boxW / 2, this.boxY + 10, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("screen.bundlex.update_alert.title"), this.boxX + this.boxW / 2, this.boxY + 22, 0xFFD9D9D9);

        int textX = this.boxX + 110;
        int textMaxWidth = this.boxX + this.boxW - 14 - textX;
        int textY = this.boxY + 56;
        textY = this.drawWrappedText(context, Text.translatable("screen.bundlex.update_alert.line1"), textX, textY, textMaxWidth, 0xFFFFFFFF);
        textY = this.drawWrappedText(
                context,
                Text.translatable("screen.bundlex.update_alert.line2", this.updateInfo.currentVersion(), this.updateInfo.latestVersion()),
                textX,
                textY,
                textMaxWidth,
                0xFFE6D7FF
        );
        textY = this.drawWrappedText(context, Text.translatable("screen.bundlex.update_alert.line3"), textX, textY, textMaxWidth, 0xFFD9D9D9);
        this.drawWrappedText(context, Text.translatable("screen.bundlex.update_alert.line4"), textX, textY + 2, textMaxWidth, 0xFFB3B3B3);

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void close() {
        this.closePopup();
    }

    private void closePopup() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private void openUpdateAndCloseGame() {
        Util.getOperatingSystem().open(URI.create(this.updateInfo.releaseUrl()));
        if (this.client != null) {
            this.client.scheduleStop();
        }
    }

    private int drawWrappedText(DrawContext context, Text text, int x, int y, int maxWidth, int color) {
        List<OrderedText> lines = this.textRenderer.wrapLines(text, Math.max(10, maxWidth));
        for (OrderedText line : lines) {
            context.drawTextWithShadow(this.textRenderer, line, x, y, color);
            y += this.textRenderer.fontHeight + 1;
        }
        return y + 2;
    }

    private boolean tryDrawLogoTextureCompat(DrawContext context, int x, int y, int size) {
        try {
            Method oldTextureMethod = DrawContext.class.getMethod(
                    "drawTexture",
                    Identifier.class,
                    int.class,
                    int.class,
                    float.class,
                    float.class,
                    int.class,
                    int.class,
                    int.class,
                    int.class
            );
            oldTextureMethod.invoke(context, LOGO_TEXTURE, x, y, 0.0F, 0.0F, size, size, size, size);
            return true;
        } catch (Exception ignored) {
        }

        try {
            Class<?> renderPipelineClass = Class.forName("com.mojang.blaze3d.pipeline.RenderPipeline");
            Class<?> pipelinesClass = Class.forName("net.minecraft.client.gl.RenderPipelines");
            Field guiTextured = pipelinesClass.getField("GUI_TEXTURED");
            Object pipeline = guiTextured.get(null);

            Method newTextureMethod = DrawContext.class.getMethod(
                    "drawTexture",
                    renderPipelineClass,
                    Identifier.class,
                    int.class,
                    int.class,
                    float.class,
                    float.class,
                    int.class,
                    int.class,
                    int.class,
                    int.class
            );
            newTextureMethod.invoke(context, pipeline, LOGO_TEXTURE, x, y, 0.0F, 0.0F, size, size, size, size);
            return true;
        } catch (Exception ignored) {
        }

        return false;
    }

    private void drawLogoFallback(DrawContext context, int portraitX, int portraitY) {
        context.fill(portraitX + 24, portraitY + 22, portraitX + 58, portraitY + 56, argb(220, 214, 162, 255));
        context.fill(portraitX + 30, portraitY + 28, portraitX + 52, portraitY + 50, argb(255, 89, 44, 123));
    }

    private static int argb(int a, int r, int g, int b) {
        return (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255);
    }
}
