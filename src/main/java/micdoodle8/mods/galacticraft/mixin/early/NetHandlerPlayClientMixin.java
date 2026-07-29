package micdoodle8.mods.galacticraft.mixin.early;

import com.mojang.authlib.GameProfile;
import micdoodle8.mods.galacticraft.core.entities.player.GCEntityOtherPlayerMP;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NetHandlerPlayClient.class)
public abstract class NetHandlerPlayClientMixin {
	@Redirect(method = "handleSpawnPlayer", at = @At(value = "NEW", target = "net/minecraft/client/entity/EntityOtherPlayerMP"))
	private EntityOtherPlayerMP replaceEntityOtherPlayerMP(World worldIn, GameProfile gameProfileIn) {
		return new GCEntityOtherPlayerMP(worldIn, gameProfileIn);
	}
}
