package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.client.audio.MusicTicker;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MusicTicker.class)
public class MusicTickerMixin {
    @ModifyVariable(method = "update", at = @At(value = "STORE", ordinal = 0), name = "musicType")
    private MusicTicker.MusicType modifyMusicType(MusicTicker.MusicType musicType) {
        if (FMLClientHandler.instance().getWorldClient() != null && FMLClientHandler.instance().getWorldClient().provider instanceof IGalacticraftWorldProvider) {
            return ClientProxyCore.MUSIC_TYPE_MARS;
        }
        return musicType;
    }
}