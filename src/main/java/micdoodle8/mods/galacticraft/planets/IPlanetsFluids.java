package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.Reference;
import net.minecraft.item.EnumRarity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import java.awt.Color;

public interface IPlanetsFluids {
    void registerFluids();

    default FluidSpec buildFluid(String name) {
        return new FluidSpec(name, name, name, 1000, 1000, 295, false, null, null, null, null);
    }

    record FluidSpec(String name, String still, String flowing, int density, int viscosity, int temperature, boolean gaseous, Color color, SoundEvent fillSound, SoundEvent emptySound, EnumRarity rarity) {
        public FluidSpec textures(String still, String flowing) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public FluidSpec density(int density) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public FluidSpec viscosity(int viscosity) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public FluidSpec temperature(int temperature) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public FluidSpec gaseous(boolean gaseous) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public FluidSpec color(Color color) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public FluidSpec sounds(SoundEvent fill, SoundEvent empty) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fill, empty, rarity);
        }

        public FluidSpec rarity(EnumRarity rarity) {
            return new FluidSpec(name, still, flowing, density, viscosity, temperature, gaseous, color, fillSound, emptySound, rarity);
        }

        public Fluid register() {
            Fluid existing = FluidRegistry.getFluid(name);

            if (existing != null) {
                existing.setGaseous(gaseous);
                return existing;
            }

            ResourceLocation stillLoc = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/" + still);
            ResourceLocation flowLoc  = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/" + flowing);

            Fluid fluid = (color != null) ? new Fluid(name, stillLoc, flowLoc, color) : new Fluid(name, stillLoc, flowLoc);

            fluid.setDensity(density).setViscosity(viscosity).setTemperature(temperature).setGaseous(gaseous);

            if (fillSound != null) {
                fluid.setFillSound(fillSound);
            }
            if (emptySound != null) {
                fluid.setEmptySound(emptySound);
            }
            if (rarity != null) {
                fluid.setRarity(rarity);
            }

            FluidRegistry.registerFluid(fluid);
            return FluidRegistry.getFluid(name);
        }
    }
}