package micdoodle8.mods.galacticraft.core.util;

import com.google.common.collect.Lists;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.mixin.early.WorldProviderAccessor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;

import java.util.List;

/**
 * Miscellaneous small helpers extracted from the monolithic
 * {@code WorldUtil}; see the decoupling plan. These are low-coupling,
 * mostly-pure functions (gravity multiplier, footprint positioning, pad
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

    public static Vector3 getFootprintPosition(World world, float rotation, Vector3 startPosition, BlockVec3 playerCenter) {
        Vector3 position = startPosition.clone();
        float footprintScale = 0.375F;

        int mainPosX = position.intX();
        int mainPosY = position.intY();
        int mainPosZ = position.intZ();
        BlockPos posMain = new BlockPos(mainPosX, mainPosY, mainPosZ);

        // If the footprint is hovering over air...
        if (world.getBlockState(posMain).getBlock().isAir(world.getBlockState(posMain), world, posMain)) {
            position.x += (playerCenter.x - mainPosX);
            position.z += (playerCenter.z - mainPosZ);

            BlockPos pos1 = new BlockPos(position.intX(), position.intY(), position.intZ());
            // If the footprint is still over air....
            if (world.getBlockState(pos1).getBlock().isAir(world.getBlockState(pos1), world, pos1)) {
                for (EnumFacing direction : EnumFacing.VALUES) {
                    BlockPos offsetPos = posMain.offset(direction);
                    if (direction != EnumFacing.DOWN && direction != EnumFacing.UP) {
                        if (!world.getBlockState(offsetPos).getBlock().isAir(world.getBlockState(offsetPos), world, offsetPos)) {
                            position.x += direction.getXOffset();
                            position.z += direction.getZOffset();
                            break;
                        }
                    }
                }
            }
        }

        mainPosX = position.intX();
        mainPosZ = position.intZ();

        double x0 = (Math.sin((45 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double x1 = (Math.sin((135 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double x2 = (Math.sin((225 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double x3 = (Math.sin((315 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double z0 = (Math.cos((45 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;
        double z1 = (Math.cos((135 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;
        double z2 = (Math.cos((225 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;
        double z3 = (Math.cos((315 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;

        double xMin = Math.min(Math.min(x0, x1), Math.min(x2, x3));
        double xMax = Math.max(Math.max(x0, x1), Math.max(x2, x3));
        double zMin = Math.min(Math.min(z0, z1), Math.min(z2, z3));
        double zMax = Math.max(Math.max(z0, z1), Math.max(z2, z3));

        if (xMin < mainPosX) {
            position.x += mainPosX - xMin;
        }

        if (xMax > mainPosX + 1) {
            position.x -= xMax - (mainPosX + 1);
        }

        if (zMin < mainPosZ) {
            position.z += mainPosZ - zMin;
        }

        if (zMax > mainPosZ + 1) {
            position.z -= zMax - (mainPosZ + 1);
        }

        return position;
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
