package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.entities.player.GCEntityClientPlayerMP;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.stats.RecipeBook;
import net.minecraft.stats.StatisticsManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerControllerMP.class)
public class PlayerControllerMPMixin {
	@Redirect(method = "createPlayer", at = @At(value = "NEW", target = "net/minecraft/client/entity/EntityPlayerSP"))
	private EntityPlayerSP redirectCreateClientPlayer(Minecraft mcIn, World worldIn, NetHandlerPlayClient netHandler, StatisticsManager statWriter, RecipeBook recipeBookIn) {
		return new GCEntityClientPlayerMP(mcIn, worldIn, netHandler, statWriter, recipeBookIn);
	}
}
