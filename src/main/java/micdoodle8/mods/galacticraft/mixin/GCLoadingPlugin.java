package micdoodle8.mods.galacticraft.mixin;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

public class GCLoadingPlugin implements IFMLLoadingPlugin {
    @Override
    public String getAccessTransformerClass() {
        return "micdoodle8.mods.galacticraft.mixin.GCAccessTransformer";
    }
}