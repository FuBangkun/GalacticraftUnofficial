package micdoodle8.mods.galacticraft.planets.sol.blocks;

import jakarta.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class BlockSolPlasma extends BlockFluidClassic {
    public BlockSolPlasma(Fluid fluid, Material material) {
        super(fluid, material);
        this.setLightLevel(1.0F);
        this.setLightOpacity(255);
    }

    @SideOnly(Side.CLIENT)
    @Nonnull
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.SOLID;
    }

    @Override
    public void onEntityCollision(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, Entity entityIn) {
        entityIn.attackEntityFrom((new DamageSource("sol_plasma")).setFireDamage(), 100.0F);
        entityIn.setFire(15);
        super.onEntityCollision(worldIn, pos, state, entityIn);
    }

    @Override
    public void updateTick(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull Random rand) {
        if (!world.isRemote) {
            for (EnumFacing facing : EnumFacing.VALUES) {
                BlockPos targetPos = pos.offset(facing);
                IBlockState targetState = world.getBlockState(targetPos);
                Block targetBlock = targetState.getBlock();

                if (targetBlock != this && targetBlock != Blocks.AIR && targetBlock != Blocks.BEDROCK && targetBlock != Blocks.OBSIDIAN) {
                    if (targetBlock.getBlockHardness(targetState, world, targetPos) >= 0.0F) {
                        world.setBlockToAir(targetPos);
                    }
                }
            }
        }

        super.updateTick(world, pos, state, rand);
    }
}