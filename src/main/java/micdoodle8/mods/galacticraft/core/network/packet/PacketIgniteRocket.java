package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ItemParachute;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: request rocket ignition.
 */
public class PacketIgniteRocket extends PacketBase implements IPacket.Serverbound {
    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketIgniteRocket() {
        super();
    }

    public PacketIgniteRocket(int dimensionID) {
        super(dimensionID);
    }

    public PacketIgniteRocket(World world) {
        super(world);
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        World world = resolveWorld(Side.SERVER, player);
        if (world.isRemote || player.isDead || player.getRidingEntity() == null
                || player.getRidingEntity().isDead
                || !(player.getRidingEntity() instanceof EntityTieredRocket ship)) {
            return;
        }

        if (ship.launchPhase == EnumLaunchPhase.LANDING.ordinal()) {
            return;
        }

        GCPlayerStats stats = GCPlayerStats.get(player);
        if (ship.hasValidFuel()) {
            ItemStack stack = stats.getExtendedInventory().getStackInSlot(4);
            if (stack.getItem() instanceof ItemParachute || stats.getLaunchAttempts() > 0 || player.capabilities.isCreativeMode) {
                ship.igniteCheckingCooldown();
                stats.setLaunchAttempts(0);
            } else if (stats.getChatCooldown() == 0 && stats.getLaunchAttempts() == 0) {
                player.sendMessage(new TextComponentString(GCText.translate("gui.rocket.warning.noparachute")));
                stats.setChatCooldown(80);
                stats.setLaunchAttempts(1);
            }
        } else if (stats.getChatCooldown() == 0) {
            player.sendMessage(new TextComponentString(GCText.translate("gui.rocket.warning.nofuel")));
            stats.setChatCooldown(250);
        }
    }
}
