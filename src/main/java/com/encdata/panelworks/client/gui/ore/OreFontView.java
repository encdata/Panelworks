package com.encdata.panelworks.client.gui.ore;

import java.util.List;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import org.joml.Matrix4f;

final class OreFontView extends Font {
    private final Font renderer;
    private final ResourceLocation defaultResource;
    private final StringSplitter measurements;

    OreFontView(Font renderer, ResourceLocation defaultResource) {
        super(resource -> { throw new IllegalStateException("font glyphs use the minecraft font renderer"); }, false);
        this.renderer = renderer;
        this.defaultResource = defaultResource;
        measurements = new StringSplitter((codepoint, style) -> renderer.getSplitter().stringWidth(
                (FormattedCharSequence) sink -> sink.accept(0, OreFonts.styleFor(style, defaultResource), codepoint)));
    }

    private FormattedCharSequence withDefaultFont(FormattedCharSequence text) {
        return sink -> text.accept((index, style, codepoint) ->
                sink.accept(index, OreFonts.styleFor(style, defaultResource), codepoint));
    }

    @Override public int width(String text) { return (int) Math.ceil(measurements.stringWidth(text)); }
    @Override public int width(FormattedText text) { return (int) Math.ceil(measurements.stringWidth(text)); }
    @Override public int width(FormattedCharSequence text) { return (int) Math.ceil(measurements.stringWidth(text)); }
    @Override public String plainSubstrByWidth(String text, int pixels, boolean tail) {
        return tail ? measurements.plainTailByWidth(text, pixels, Style.EMPTY)
                : measurements.plainHeadByWidth(text, pixels, Style.EMPTY);
    }
    @Override public String plainSubstrByWidth(String text, int pixels) {
        return plainSubstrByWidth(text, pixels, false);
    }
    @Override public FormattedText substrByWidth(FormattedText text, int pixels) {
        return measurements.headByWidth(text, pixels, Style.EMPTY);
    }
    @Override public int wordWrapHeight(String text, int pixels) {
        return lineHeight * measurements.splitLines(text, pixels, Style.EMPTY).size();
    }
    @Override public int wordWrapHeight(FormattedText text, int pixels) {
        return lineHeight * measurements.splitLines(text, pixels, Style.EMPTY).size();
    }
    @Override public List<FormattedCharSequence> split(FormattedText text, int pixels) {
        return Language.getInstance().getVisualOrder(measurements.splitLines(text, pixels, Style.EMPTY))
                .stream().map(this::withDefaultFont).toList();
    }
    @Override public StringSplitter getSplitter() { return measurements; }

    @Override
    public int drawInBatch(String text, float x, float y, int color, boolean shadow, Matrix4f pose,
                           MultiBufferSource buffers, DisplayMode mode, int background, int light) {
        return drawInBatch(text, x, y, color, shadow, pose, buffers, mode, background, light, isBidirectional());
    }

    @Override
    public int drawInBatch(String text, float x, float y, int color, boolean shadow, Matrix4f pose,
                           MultiBufferSource buffers, DisplayMode mode, int background, int light, boolean bidi) {
        String output = bidi ? bidirectionalShaping(text) : text;
        FormattedCharSequence sequence = sink -> StringDecomposer.iterateFormatted(output, Style.EMPTY, sink);
        return drawInBatch(sequence, x, y, color, shadow, pose, buffers, mode, background, light);
    }

    @Override
    public int drawInBatch(Component text, float x, float y, int color, boolean shadow, Matrix4f pose,
                           MultiBufferSource buffers, DisplayMode mode, int background, int light) {
        return drawInBatch(text.getVisualOrderText(), x, y, color, shadow, pose, buffers, mode, background, light);
    }

    @Override
    public int drawInBatch(FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose,
                           MultiBufferSource buffers, DisplayMode mode, int background, int light) {
        return renderer.drawInBatch(withDefaultFont(text), x, y, color, shadow, pose, buffers, mode, background, light);
    }

    @Override
    public void drawInBatch8xOutline(FormattedCharSequence text, float x, float y, int color, int outline,
                                     Matrix4f pose, MultiBufferSource buffers, int light) {
        renderer.drawInBatch8xOutline(withDefaultFont(text), x, y, color, outline, pose, buffers, light);
    }
}
