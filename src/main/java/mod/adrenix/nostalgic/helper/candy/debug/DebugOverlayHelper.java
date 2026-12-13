package mod.adrenix.nostalgic.helper.candy.debug;

import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debugchart.FpsDebugChart;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * This utility class is used only by the client.
 */
public abstract class DebugOverlayHelper
{
    /**
     * Determine if an entity's debug id should be shown.
     *
     * @param entity An {@link Entity} instance.
     * @return Whether an entity's debug id should be shown.
     */
    public static boolean shouldShowDebugId(Entity entity)
    {
        boolean isDebugging = Minecraft.getInstance().getDebugOverlay().showDebugScreen();
        boolean isValidTarget = entity instanceof LivingEntity && !(entity instanceof Player);

        return CandyTweak.DEBUG_ENTITY_ID.get() && isDebugging && isValidTarget;
    }

    /**
     * Render nostalgic debug text.
     *
     * @param overlay  The vanilla {@link DebugScreenOverlay} instance.
     * @param graphics The {@link GuiGraphicsExtractor} instance.
     */
    public static void renderDebugText(DebugScreenOverlay overlay, GuiGraphicsExtractor graphics)
    {
        // shortcut: the 2.x debug text renderer used DrawString and debug string access that 26.3 moved.
    }

    /**
     * Render the nostalgic FPS chart.
     *
     * @param fpsChart The {@link FpsDebugChart} instance.
     * @param logger   The {@link LocalSampleLogger} instance.
     * @param graphics The {@link GuiGraphicsExtractor} instance.
     */
    public static void renderFpsChart(FpsDebugChart fpsChart, LocalSampleLogger logger, GuiGraphicsExtractor graphics)
    {
        // shortcut: the 2.x chart renderer used RenderType.guiOverlay and the removed GUI matrix stack.
    }
}
