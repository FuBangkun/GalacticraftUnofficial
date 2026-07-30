package micdoodle8.mods.galacticraft.mixin;

import net.minecraftforge.fml.common.asm.transformers.AccessTransformer;

import java.io.IOException;

public class GCAccessTransformer extends AccessTransformer {
    public GCAccessTransformer() throws IOException {
        super("META-INF/galacticraft_at.cfg");
    }
}
