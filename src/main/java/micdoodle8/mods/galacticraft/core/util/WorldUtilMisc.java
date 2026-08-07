package micdoodle8.mods.galacticraft.core.util;

import com.google.common.collect.Lists;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.mixin.WorldProviderAccessor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;

import java.util.List;

/**
 * Miscellaneous small helpers extracted from the monolithic
 * {@code WorldUtil}; see the decoupling plan. These are low-coupling,
 * mostly-pure functions (gravity multiplier, pad
 * updates, time-of-day adjustment, checklist keys).
 */
public class WorldUtilMisc {

    public static float getGravityFactor(Entity entity) {
        if (entity.world.provider instanceof IGalacticraftWorldProvider customProvider) {
            float returnValue = MathHelper.sqrt(0.08F / (0.08F - customProvider.getGravity()));
            if (returnValue > 2.5F) {
                returnValue = 2.5F;
            }
            if (returnValue < 0.75F) {
                returnValue = 0.75F;
            }
            return returnValue;
        }
        return 1F;
    }

    public static WorldServer getStartWorld(WorldServer unchanged) {
        if (ConfigManagerCore.challengeSpawnHandling) {
            WorldProvider wp = DimensionRegistry.getProviderForNameServer("planet.asteroids");
            WorldServer worldNew = (wp == null) ? null : (WorldServer) ((WorldProviderAccessor) wp).getWorld();
            if (worldNew != null) {
                return worldNew;
            }
        }
        return unchanged;
    }

    private static void insertChecklistEntries(CelestialNode body, List<CelestialNode> bodiesDone, List<List<String>> checklistValues) {
        if (body.isReachable()) {
            int insertPos = 0;
            for (CelestialNode prevBody : bodiesDone) {
                if (body.getTierRequirement() >= prevBody.getTierRequirement()) {
                    insertPos++;
                }
            }
            List<String> checklist = Lists.newArrayList();
            checklist.add(body.getTranslationKey());
            checklist.addAll(body.getChecklistKeys());
            checklistValues.add(insertPos, checklist);
            bodiesDone.add(body);
        }
    }

    public static List<List<String>> getAllChecklistKeys() {
        List<List<String>> checklistValues = Lists.newArrayList();
        List<CelestialNode> bodiesDone = Lists.newArrayList();

        for (CelestialNode n : UniversalRegistry.getAllReachableNodes()) {
            insertChecklistEntries(n, bodiesDone, checklistValues);
        }

        return checklistValues;
    }

    public static void markAdjacentPadForUpdate(World worldIn, BlockPos pos) {
        BlockPos offsetPos;
        for (int dX = -2; dX <= 2; dX++) {
            for (int dZ = -2; dZ <= 2; dZ++) {
                offsetPos = pos.add(dX, 0, dZ);
                final IBlockState blockState = worldIn.getBlockState(offsetPos);

                if (blockState.getBlock() == GCBlocks.landingPadFull) {
                    worldIn.notifyBlockUpdate(offsetPos, blockState, blockState, 3);
                }
            }
        }
    }

    public static void setNextMorning(WorldServer world) {
        if (world.provider instanceof WorldProviderSpace) {
            long current = ((WorldProviderSpace) world.provider).preTickTime;
            long dayLength = ((WorldProviderSpace) world.provider).getDayLength();
            if (dayLength <= 0) {
                return;
            }
            world.setWorldTime(current - current % dayLength + dayLength);
        } else {
            long newTime = world.getWorldTime();
            for (WorldServer worldServer : GCDimensionUtil.getWorldServerList(world)) {
                if (worldServer == world) {
                    continue;
                }
                if (worldServer.provider instanceof WorldProviderSpace) {
                    ((WorldProviderSpace) worldServer.provider).adjustTime(newTime);
                }
            }
        }
    }
}
