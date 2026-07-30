package micdoodle8.mods.galacticraft.mixin;

import com.google.common.collect.Lists;
import micdoodle8.mods.galacticraft.api.entity.IAntiGrav;
import micdoodle8.mods.galacticraft.api.item.IArmorGravity;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.SkyProviderEarth;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.LinkedList;
import java.util.List;

public final class GCMixinBridge {
    public static final List<Block> spawnListAE2_GC = new LinkedList<>();
    private static final List<int[]> freeSmallArrays2 = Lists.newArrayList();
    private static final List<int[]> inUseSmallArrays2 = Lists.newArrayList();
    private static final List<int[]> freeLargeArrays2 = Lists.newArrayList();
    private static final List<int[]> inUseLargeArrays2 = Lists.newArrayList();
    public static final ThreadLocal<BufferBuilder> renderBuilder = new ThreadLocal<>();
    private static int intCacheSize2 = 256;

    private GCMixinBridge() {
    }

    public static double getGravityForEntity(Entity entity) {
        if (entity.world != null && entity.world.provider instanceof IGalacticraftWorldProvider customProvider) {
            if (entity instanceof EntityChicken && !OxygenUtil.isAABBInBreathableAirBlock(entity.world, entity.getEntityBoundingBox())) {
                return 0.08D;
            }

            if (entity instanceof EntityPlayer player && player.inventory != null) {
                var armorModLowGrav = 100;
                var armorModHighGrav = 100;

                for (var armorPiece : player.getArmorInventoryList()) {
                    if (!armorPiece.isEmpty() && armorPiece.getItem() instanceof IArmorGravity gravityItem) {
                        armorModLowGrav -= gravityItem.gravityOverrideIfLow(player);
                        armorModHighGrav -= gravityItem.gravityOverrideIfHigh(player);
                    }
                }

                armorModLowGrav = Math.clamp(armorModLowGrav, 0, 100);
                armorModHighGrav = Math.clamp(armorModHighGrav, 0, 100);

                var gravity = customProvider.getGravity();
                if (gravity > 0) {
                    return 0.08D - (gravity * armorModLowGrav) / 100.0D;
                }
                return 0.08D - (gravity * armorModHighGrav) / 100.0D;
            }
            return 0.08D - customProvider.getGravity();
        } else if (entity instanceof IAntiGrav) {
            return 0.0D;
        } else {
            return 0.08D;
        }
    }

    public static double armorDamageHook(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer player) {
            var stats = GCPlayerStats.get(player);
            if (stats != null) {
                var shield = stats.getShieldControllerInSlot();
                if (shield != null && !shield.isEmpty() && shield.getItem() == VenusItems.basicItem && shield.getItemDamage() == 0) {
                    return 0.0D;
                }
            }
        }
        return 1.0D;
    }

    @SideOnly(Side.CLIENT)
    public static Vec3d getFogColorHook(World world) {
        var client = FMLClientHandler.instance().getClient();
        var player = client.player;

        if (player != null && world.provider.getSkyRenderer() instanceof SkyProviderEarth) {
            var var20 = ((float) player.posY - Constants.EARTH_SKYPROVIDER_STARTHEIGHT) / 1000.0F;
            var20 = MathHelper.sqrt(var20);

            var vec = world.getFogColor(1.0F);
            var factor = Math.max(1.0F - var20 * 1.29F, 0.0F);

            return new Vec3d(vec.x * factor, vec.y * factor, vec.z * factor);
        }

        return world.getFogColor(1.0F);
    }

    public static int[] getIntCache(int size) {
        if (MapUtil.backgroundMapping(Thread.currentThread())) {
            return getIntCacheGC(size);
        }
        return net.minecraft.world.gen.layer.IntCache.getIntCache(size);
    }

    public static void resetIntCache() {
        if (MapUtil.backgroundMapping(Thread.currentThread())) {
            resetIntCacheGC();
            return;
        }
        net.minecraft.world.gen.layer.IntCache.resetIntCache();
    }

    private static int[] getIntCacheGC(int size) {
        if (size <= 256) {
            if (freeSmallArrays2.isEmpty()) {
                var aint4 = new int[256];
                inUseSmallArrays2.add(aint4);
                return aint4;
            } else {
                var aint3 = freeSmallArrays2.removeLast();
                inUseSmallArrays2.add(aint3);
                return aint3;
            }
        } else if (size > intCacheSize2) {
            intCacheSize2 = size;
            freeLargeArrays2.clear();
            inUseLargeArrays2.clear();
            var aint2 = new int[intCacheSize2];
            inUseLargeArrays2.add(aint2);
            return aint2;
        } else if (freeLargeArrays2.isEmpty()) {
            var aint1 = new int[intCacheSize2];
            inUseLargeArrays2.add(aint1);
            return aint1;
        } else {
            var aint = freeLargeArrays2.removeLast();
            inUseLargeArrays2.add(aint);
            return aint;
        }
    }

    public static void resetIntCacheGC() {
        if (!freeLargeArrays2.isEmpty()) {
            freeLargeArrays2.removeLast();
        }
        if (!freeSmallArrays2.isEmpty()) {
            freeSmallArrays2.removeLast();
        }
        freeLargeArrays2.addAll(inUseLargeArrays2);
        freeSmallArrays2.addAll(inUseSmallArrays2);
        inUseLargeArrays2.clear();
        inUseSmallArrays2.clear();
    }
}