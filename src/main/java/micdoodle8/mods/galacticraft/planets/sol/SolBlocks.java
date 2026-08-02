package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.sol.blocks.BlockSolPlasma;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraftforge.fluids.FluidRegistry;

public class SolBlocks implements IPlanetsBlocks {
    public static final SolBlocks INSTANCE = new SolBlocks();

    public static final MaterialLiquid materialSolPlasma = new MaterialLiquid(MapColor.YELLOW);
    public static Block blockSolPlasma;

    @Override
    public void initBlocks() {
        if (SolFluids.solPlasma.getBlock() == null) {
            blockSolPlasma = new BlockSolPlasma(SolFluids.solPlasma, materialSolPlasma).setTranslationKey("sol_plasma");
            ((BlockSolPlasma) blockSolPlasma).setQuantaPerBlock(3);
        } else {
            blockSolPlasma = SolFluids.solPlasma.getBlock();
        }
    }

    @Override
    public void registerBlocks() {
        if (blockSolPlasma != null) {
            GCBlocks.register(Reference.MOD_ID, blockSolPlasma, ItemBlockDesc.class);
            SolFluids.solPlasma.setBlock(blockSolPlasma);
            FluidRegistry.addBucketForFluid(SolFluids.solPlasma);
        }
    }
}