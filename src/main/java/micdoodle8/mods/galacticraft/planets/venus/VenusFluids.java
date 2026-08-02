package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.planets.IPlanetsFluids;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraftforge.fluids.Fluid;

public class VenusFluids implements IPlanetsFluids {
    public static final VenusFluids INSTANCE = new VenusFluids();

    public static Fluid sulphuricAcid;
    public static final MaterialLiquid acidMaterial = new MaterialLiquid(MapColor.EMERALD);

    @Override
    public void registerFluids() {
        sulphuricAcid = buildFluid("sulphuricacid")
                .textures("sulphuric_acid_still", "sulphuric_acid_flow")
                .density(6229)
                .viscosity(1400)
                .register();
    }
}