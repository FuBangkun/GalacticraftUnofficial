package micdoodle8.mods.galacticraft.mixin.compatibility;

import com.mojang.authlib.GameProfile;
import micdoodle8.mods.galacticraft.core.entities.player.GCEntityOtherPlayerMP;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces EntityPlayerMP initialization with custom one in Sync Mod
 */
@Pseudo
@Mixin(targets = "me.ichun.mods.sync.common.tileentity.TileEntityShellStorage", remap = false)
public abstract class SyncTileEntityMixin {
	@Redirect(method = "createPlayer", at = @At(value = "NEW", target = "net/minecraft/client/entity/EntityOtherPlayerMP"))
	private static EntityOtherPlayerMP redirectCreatePlayer(World worldIn, GameProfile gameProfileIn) {
		return new GCEntityOtherPlayerMP(worldIn, gameProfileIn);
	}
}