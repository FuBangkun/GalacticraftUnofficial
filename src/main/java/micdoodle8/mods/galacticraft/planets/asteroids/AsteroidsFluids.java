package micdoodle8.mods.galacticraft.planets.asteroids;

import micdoodle8.mods.galacticraft.planets.IPlanetsFluids;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public class AsteroidsFluids implements IPlanetsFluids {
    public static final AsteroidsFluids INSTANCE = new AsteroidsFluids();

    public static Fluid fluidMethaneGas;
    public static Fluid fluidOxygenGas;
    public static Fluid fluidNitrogenGas;
    public static Fluid fluidLiquidMethane;
    public static Fluid fluidLiquidOxygen;
    public static Fluid fluidLiquidNitrogen;
    public static Fluid fluidLiquidArgon;
    public static Fluid fluidAtmosphericGases;

    @Override
    public void registerFluids() {
        fluidMethaneGas = buildFluid("methane").density(1).viscosity(11).gaseous(true).register();
        fluidAtmosphericGases = buildFluid("atmosphericgases").density(1).viscosity(13).gaseous(true).register();

        fluidLiquidMethane = buildFluid("liquidmethane").density(450).viscosity(120).temperature(109).register();
        fluidLiquidOxygen = buildFluid("liquidoxygen").density(1141).viscosity(140).temperature(90).register();
        fluidLiquidNitrogen = buildFluid("liquidnitrogen").density(808).viscosity(130).temperature(90).register();
        fluidLiquidArgon = buildFluid("liquidargon").density(900).viscosity(100).temperature(87).register();

        fluidNitrogenGas = buildFluid("nitrogen").density(1).viscosity(12).gaseous(true).register();

        buildFluid("carbondioxide").density(2).viscosity(20).gaseous(true).register();
        buildFluid("argon").density(1).viscosity(4).gaseous(true).register();
        buildFluid("helium").density(1).viscosity(1).gaseous(true).register();

        fluidOxygenGas = FluidRegistry.getFluid("oxygen");
    }
}