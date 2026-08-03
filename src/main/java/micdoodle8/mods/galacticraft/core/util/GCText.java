package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Language;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;
import java.util.List;

/**
 * Localization / text helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 * <p>
 * Client-only: depends on {@link I18n} and {@link Minecraft}. Server code
 * should never call these methods.
 */
@SideOnly(Side.CLIENT)
public class GCText {

    public static String translate(String key) {
        String result = I18n.format(key);
        int comment = result.indexOf('#');
        String ret = (comment > 0) ? result.substring(0, comment).trim() : result;
        for (int i = 0; i < key.length(); ++i) {
            char c = key.charAt(i);
            if (Character.isUpperCase(c)) {
                System.err.println(ret);
            }
        }
        return ret;
    }

    public static List<String> translateWithSplit(String key) {
        String translated = translate(key);
        int comment = translated.indexOf('#');
        translated = (comment > 0) ? translated.substring(0, comment).trim() : translated;
        return Arrays.asList(translated.split("\\$"));
    }

    public static String translateWithFormat(String key, Object... values) {
        String result = I18n.format(key, values);
        int comment = result.indexOf('#');
        String ret = (comment > 0) ? result.substring(0, comment).trim() : result;
        for (int i = 0; i < key.length(); ++i) {
            char c = key.charAt(i);
            if (Character.isUpperCase(c)) {
                System.err.println(ret);
            }
        }
        return ret;
    }

    public static String lowerCaseNoun(String string) {
        Language l = Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage();
        if ("de_DE".equals(l.getLanguageCode())) {
            return string;
        }
        return translate(string).toLowerCase();
    }
}
