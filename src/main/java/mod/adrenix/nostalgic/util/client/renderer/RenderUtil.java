package mod.adrenix.nostalgic.util.client.renderer;

import mod.adrenix.nostalgic.util.common.color.Color;
import mod.adrenix.nostalgic.util.common.color.Gradient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Compatibility facade for the 2.x render utility, implemented on top of the 26.3 GUI extractor.
 */
public abstract class RenderUtil {
    /**
     * The 26.3 extractor batches its own draws, so explicit batching is a no-op.
     */
    public static void beginBatching() {}

    /**
     * @see #beginBatching()
     */
    public static void endBatching() {}

    public static void fill(GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, int argb) {
        graphics.fill((int) x0, (int) y0, (int) x1, (int) y1, argb);
    }

    public static void fill(GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, Color color) {
        fill(graphics, x0, y0, x1, y1, color.get());
    }

    public static void hLine(GuiGraphicsExtractor graphics, float x0, float y0, float x1, int argb) {
        graphics.horizontalLine((int) x0, (int) x1, (int) y0, argb);
    }

    public static void vLine(GuiGraphicsExtractor graphics, float x0, float y0, float y1, int argb) {
        graphics.verticalLine((int) x0, (int) y0, (int) y1, argb);
    }

    public static void outline(GuiGraphicsExtractor graphics, float x0, float y0, float width, float height, int argb) {
        graphics.outline((int) x0, (int) y0, (int) width, (int) height, argb);
    }

    public static void gradient(Gradient gradient, GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1) {
        int from = gradient.from().get();
        int to = gradient.to().get();

        // shortcut: horizontal gradients render as a solid fill; only vertical gradients are used today.
        if (gradient.direction() == Gradient.Direction.VERTICAL)
            graphics.fillGradient((int) x0, (int) y0, (int) x1, (int) y1, from, to);
        else
            graphics.fill((int) x0, (int) y0, (int) x1, (int) y1, from);
    }

    public static void blitSprite(Identifier sprite, GuiGraphicsExtractor graphics, float x, float y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, (int) x, (int) y, width, height);
    }
}
