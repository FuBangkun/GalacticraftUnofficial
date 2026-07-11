package micdoodle8.mods.galacticraft.mixin;

import com.google.common.collect.Lists;
import micdoodle8.mods.galacticraft.api.entity.IAntiGrav;
import micdoodle8.mods.galacticraft.api.item.IArmorGravity;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.SkyProviderOverworld;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.LinkedList;
import java.util.List;

public class GCMixinBridge {
	public static final List<Block> spawnListAE2_GC = new LinkedList<>();
	public static ThreadLocal<BufferBuilder> renderBuilder = new ThreadLocal<>();
	private static int intCacheSize2 = 256;
	private static final List<int[]> freeSmallArrays2 = Lists.newArrayList();
	private static final List<int[]> inUseSmallArrays2 = Lists.newArrayList();
	private static final List<int[]> freeLargeArrays2 = Lists.newArrayList();
	private static final List<int[]> inUseLargeArrays2 = Lists.newArrayList();

	public static double getGravityForEntity(Entity entity) {
		if (entity.world != null && entity.world.provider instanceof IGalacticraftWorldProvider) {
			if (entity instanceof EntityChicken && !OxygenUtil.isAABBInBreathableAirBlock(entity.world, entity.getEntityBoundingBox())) {
				return 0.08D;
			}

			final IGalacticraftWorldProvider customProvider = (IGalacticraftWorldProvider) entity.world.provider;
			if (entity instanceof EntityPlayer) {
				EntityPlayer player = (EntityPlayer) entity;
				if (player.inventory != null) {
					int armorModLowGrav = 100;
					int armorModHighGrav = 100;
					for (ItemStack armorPiece : player.getArmorInventoryList()) {
						if (!armorPiece.isEmpty() && armorPiece.getItem() instanceof IArmorGravity) {
							armorModLowGrav -= ((IArmorGravity) armorPiece.getItem()).gravityOverrideIfLow(player);
							armorModHighGrav -= ((IArmorGravity) armorPiece.getItem()).gravityOverrideIfHigh(player);
						}
					}
					armorModLowGrav = Math.max(0, Math.min(100, armorModLowGrav));
					armorModHighGrav = Math.max(0, Math.min(100, armorModHighGrav));

					if (customProvider.getGravity() > 0) {
						return 0.08D - (customProvider.getGravity() * armorModLowGrav) / 100;
					}
					return 0.08D - (customProvider.getGravity() * armorModHighGrav) / 100;
				}
			}
			return 0.08D - customProvider.getGravity();
		} else if (entity instanceof IAntiGrav) {
			return 0;
		} else {
			return 0.08D;
		}
	}

	public static double armorDamageHook(EntityLivingBase entity) {
		if (entity instanceof EntityPlayer) {
			GCPlayerStats stats = GCPlayerStats.get(entity);
			if (stats != null) {
				ItemStack shield = stats.getShieldControllerInSlot();
				if (shield != null && !shield.isEmpty() && shield.getItem() == VenusItems.basicItem && shield.getItemDamage() == 0) {
					return 0D;
				}
			}
		}
		return 1D;
	}

	@SideOnly(Side.CLIENT)
	public static Vec3d getFogColorHook(World world) {
		EntityPlayerSP player = FMLClientHandler.instance().getClient().player;
		if (world.provider.getSkyRenderer() instanceof SkyProviderOverworld) {
			float var20 = ((float) (player.posY) - Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT) / 1000.0F;
			var20 = MathHelper.sqrt(var20);

			Vec3d vec = world.getFogColor(1.0F);

			return new Vec3d(vec.x * Math.max(1.0F - var20 * 1.29F, 0.0F), vec.y * Math.max(1.0F - var20 * 1.29F, 0.0F), vec.z * Math.max(1.0F - var20 * 1.29F, 0.0F));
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
				int[] aint4 = new int[256];
				inUseSmallArrays2.add(aint4);
				return aint4;
			} else {
				int[] aint3 = freeSmallArrays2.remove(freeSmallArrays2.size() - 1);
				inUseSmallArrays2.add(aint3);
				return aint3;
			}
		} else if (size > intCacheSize2) {
			intCacheSize2 = size;
			freeLargeArrays2.clear();
			inUseLargeArrays2.clear();
			int[] aint2 = new int[intCacheSize2];
			inUseLargeArrays2.add(aint2);
			return aint2;
		} else if (freeLargeArrays2.isEmpty()) {
			int[] aint1 = new int[intCacheSize2];
			inUseLargeArrays2.add(aint1);
			return aint1;
		} else {
			int[] aint = freeLargeArrays2.remove(freeLargeArrays2.size() - 1);
			inUseLargeArrays2.add(aint);
			return aint;
		}
	}

	public static void resetIntCacheGC() {
		if (!freeLargeArrays2.isEmpty()) { freeLargeArrays2.remove(freeLargeArrays2.size() - 1); }
		if (!freeSmallArrays2.isEmpty()) { freeSmallArrays2.remove(freeSmallArrays2.size() - 1); }
		freeLargeArrays2.addAll(inUseLargeArrays2);
		freeSmallArrays2.addAll(inUseSmallArrays2);
		inUseLargeArrays2.clear();
		inUseSmallArrays2.clear();
	}
}
