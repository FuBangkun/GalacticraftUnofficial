package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.planets.IPlanetsFluids;
import micdoodle8.mods.galacticraft.planets.sol.helper.SolHelper;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumRarity;
import net.minecraftforge.fluids.Fluid;

import java.awt.Color;

public class SolFluids implements IPlanetsFluids {
    public static final SolFluids INSTANCE = new SolFluids();

    public static Fluid solPlasma;

    @Override
    public void registerFluids() {
        solPlasma = buildFluid("sol_plasma")
                .textures("sol_plasma_still", "sol_plasma_flow")
                .density((int) Math.round(SolHelper.realDensityToForgeDensity(1410.0)))
                .viscosity((int) Math.round(SolHelper.realViscosityToForgeViscosity(0.000041)))
                .temperature(5778)
                .color(Color.YELLOW)
                .sounds(SoundEvents.ITEM_BUCKET_FILL_LAVA, SoundEvents.ITEM_BUCKET_EMPTY_LAVA)
                .rarity(EnumRarity.RARE)
                .register();
    }
}