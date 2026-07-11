package micdoodle8.mods.galacticraft.mixin.early;

import com.mojang.authlib.GameProfile;
import micdoodle8.mods.galacticraft.core.entities.player.GCEntityPlayerMP;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces EntityPlayerMP initialization with custom ones
 */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
	@Redirect(method = "createPlayerForUser", at = @At(value = "NEW", target = "net/minecraft/entity/player/EntityPlayerMP"))
	private EntityPlayerMP redirectCreatePlayer(MinecraftServer server, WorldServer worldIn, GameProfile profile, net.minecraft.server.management.PlayerInteractionManager interactionManagerIn) {
		return new GCEntityPlayerMP(server, worldIn, profile, interactionManagerIn);
	}

	@Redirect(method = "recreatePlayerEntity", at = @At(value = "NEW", target = "net/minecraft/entity/player/EntityPlayerMP"))
	private EntityPlayerMP redirectRespawnPlayer(MinecraftServer server, WorldServer worldIn, GameProfile profile, net.minecraft.server.management.PlayerInteractionManager interactionManagerIn) {
		return new GCEntityPlayerMP(server, worldIn, profile, interactionManagerIn);
	}
}