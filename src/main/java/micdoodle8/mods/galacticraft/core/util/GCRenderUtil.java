package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.client.gui.FontRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Client-side rendering helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 * <p>
 * Client-only: depends on {@link FontRenderer}. Server code should never call
 * these methods.
 */
@SideOnly(Side.CLIENT)
public class GCRenderUtil {

    public static void drawStringRightAligned(String string, int x, int y, int color, FontRenderer fontRendererObj) {
        fontRendererObj.drawString(string, x - fontRendererObj.getStringWidth(string), y, color);
    }

    public static void drawStringCentered(String string, int x, int y, int color, FontRenderer fontRendererObj) {
        fontRendererObj.drawString(string, x - fontRendererObj.getStringWidth(string) / 2, y, color);
    }
}
