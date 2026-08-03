package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * Block-position geometry helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCBlockPosHelper {

    /**
     * Call this to obtain a seeded random which will be the SAME on client and
     * server. This means EntityItems won't jump position, for example.
     */
    public static Random getRandom(BlockPos pos) {
        long blockSeed = (((long) pos.getY() << 28) + pos.getX() + 30000000 << 28) + pos.getZ() + 30000000;
        return new Random(blockSeed);
    }

    /**
     * Returns the angle of the compass (0 - 360 degrees) needed to reach the
     * given position offset
     */
    public static float getAngleForRelativePosition(double nearestX, double nearestZ) {
        return ((float) MathHelper.atan2(nearestX, -nearestZ) * Constants.RADIANS_TO_DEGREES + 360F) % 360F;
    }

    // For performance
    public static List<BlockPos> getPositionsAdjoining(BlockPos pos) {
        LinkedList<BlockPos> result = new LinkedList<>();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (y > 0) {
            result.add(new BlockPos(x, y - 1, z));
        }
        if (y < 255) {
            result.add(new BlockPos(x, y + 1, z));
        }
        result.add(new BlockPos(x, y, z - 1));
        result.add(new BlockPos(x, y, z + 1));
        result.add(new BlockPos(x - 1, y, z));
        result.add(new BlockPos(x + 1, y, z));
        return result;
    }

    // For performance
    public static void getPositionsAdjoining(int x, int y, int z, List<BlockPos> result) {
        result.clear();
        if (y > 0) {
            result.add(new BlockPos(x, y - 1, z));
        }
        if (y < 255) {
            result.add(new BlockPos(x, y + 1, z));
        }
        result.add(new BlockPos(x, y, z - 1));
        result.add(new BlockPos(x, y, z + 1));
        result.add(new BlockPos(x - 1, y, z));
        result.add(new BlockPos(x + 1, y, z));
    }

    public static void getPositionsAdjoiningLoaded(int x, int y, int z, List<BlockPos> result, World world) {
        result.clear();
        if (y > 0) {
            result.add(new BlockPos(x, y - 1, z));
        }
        if (y < 255) {
            result.add(new BlockPos(x, y + 1, z));
        }
        BlockPos pos = new BlockPos(x, y, z - 1);
        if ((z & 15) > 0 || world.isBlockLoaded(pos, false)) {
            result.add(pos);
        }
        pos = new BlockPos(x, y, z + 1);
        if ((z & 15) < 15 || world.isBlockLoaded(pos, false)) {
            result.add(pos);
        }
        pos = new BlockPos(x - 1, y, z);
        if ((x & 15) > 0 || world.isBlockLoaded(pos, false)) {
            result.add(pos);
        }
        pos = new BlockPos(x + 1, y, z);
        if ((x & 15) < 15 || world.isBlockLoaded(pos, false)) {
            result.add(pos);
        }
    }

    // For performance
    public static void getPositionsAdjoining(BlockPos pos, List<BlockPos> result) {
        result.clear();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (y > 0) {
            result.add(new BlockPos(x, y - 1, z));
        }
        if (y < 255) {
            result.add(new BlockPos(x, y + 1, z));
        }
        result.add(new BlockPos(x, y, z - 1));
        result.add(new BlockPos(x, y, z + 1));
        result.add(new BlockPos(x - 1, y, z));
        result.add(new BlockPos(x + 1, y, z));
    }
}
