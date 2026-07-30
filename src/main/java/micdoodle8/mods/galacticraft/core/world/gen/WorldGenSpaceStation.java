package micdoodle8.mods.galacticraft.core.world.gen;

import micdoodle8.mods.galacticraft.Reference;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

import java.util.Random;

public class WorldGenSpaceStation extends WorldGenerator {
    private static final ResourceLocation STRUCTURE_LOC = new ResourceLocation(Reference.MOD_ID, "space_station");

    @Override
    public boolean generate(World world, Random rand, BlockPos pos) {
        if (!(world instanceof WorldServer worldServer)) {
            return false;
        }

        MinecraftServer server = world.getMinecraftServer();
        if (server == null) {
            return false;
        }

        TemplateManager templateManager = worldServer.getStructureTemplateManager();
        Template template = templateManager.getTemplate(server, STRUCTURE_LOC);

        if (template == null) {
            return false;
        }

        PlacementSettings settings = new PlacementSettings().setMirror(Mirror.NONE).setRotation(Rotation.NONE).setIgnoreEntities(false);

        template.addBlocksToWorld(world, pos, settings);

        return true;
    }
}