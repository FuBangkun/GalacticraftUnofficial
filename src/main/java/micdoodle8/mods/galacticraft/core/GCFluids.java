/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import buildcraft.api.fuels.BuildcraftFuelRegistry;
import buildcraft.api.mj.MjAPI;

import java.util.Objects;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.blocks.MaterialOleaginous;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.items.ItemBucketGC;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemTier3Rocket;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemTier2Rocket;
import micdoodle8.mods.galacticraft.planets.moon.MoonItems;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityMeteorChunk;
import micdoodle8.mods.galacticraft.planets.moon.items.ItemTier1Rocket;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.*;
import net.minecraft.entity.IProjectile;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public class GCFluids {
    public static Fluid fluidOil;
    public static Fluid fluidFuel;
    public static Fluid fluidOxygenGas;
    public static Fluid fluidHydrogenGas;
    public static Material materialOil = new MaterialOleaginous(MapColor.BROWN);

    public static void registerFluids() {
        fluidOxygenGas = registerFluid("oxygen", 1, 13, 295, true, "oxygen_gas");
        fluidHydrogenGas = registerFluid("hydrogen", 1, 1, 295, true, "hydrogen_gas");
    }

    public static void registerOilandFuel() {
        // Oil:
        if (!FluidRegistry.isFluidRegistered("oil")) {
            var flowingOil = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/oil_flow");
            var stillOil = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/oil_still");
            FluidRegistry.registerFluid(new Fluid("oil", stillOil, flowingOil).setDensity(800).setViscosity(1500));
        } else {
            Galacticraft.LOGGER.info("Galacticraft oil is not default, issues may occur.");
        }

        fluidOil = FluidRegistry.getFluid("oil");

        if (fluidOil.getBlock() == null) {
            GCBlocks.registerOil();
            fluidOil.setBlock(GCBlocks.crudeOil);
        } else {
            GCBlocks.crudeOil = fluidOil.getBlock();
        }

        if (GCBlocks.crudeOil != null && !FluidRegistry.getBucketFluids().contains(fluidOil)) {
            FluidRegistry.addBucketForFluid(GCFluids.fluidOil);
            GCItems.bucketOil = new ItemBucketGC(GCBlocks.crudeOil, fluidOil);
            GCItems.bucketOil.setTranslationKey("bucket_oil");
            GCItems.registerItem(GCItems.bucketOil);
            EventHandlerGC.bucketList.put(GCBlocks.crudeOil, GCItems.bucketOil);
        }

        // Fuel:
        if (!FluidRegistry.isFluidRegistered("fuel")) {
            var flowingFuel = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/fuel_flow");
            var stillFuel = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/fuel_still");
            FluidRegistry.registerFluid(new Fluid("fuel", stillFuel, flowingFuel).setDensity(400).setViscosity(900));
        } else {
            Galacticraft.LOGGER.info("Galacticraft fuel is not default, issues may occur.");
        }

        fluidFuel = FluidRegistry.getFluid("fuel");

        if (fluidFuel.getBlock() == null) {
            GCBlocks.registerFuel();
            GCFluids.fluidFuel.setBlock(GCBlocks.fuel);
        } else {
            GCBlocks.fuel = fluidFuel.getBlock();
        }

        if (GCBlocks.fuel != null && !FluidRegistry.getBucketFluids().contains(fluidFuel)) {
            FluidRegistry.addBucketForFluid(GCFluids.fluidFuel);
            GCItems.bucketFuel = new ItemBucketGC(GCBlocks.fuel, fluidFuel);
            GCItems.bucketFuel.setTranslationKey("bucket_fuel");
            GCItems.registerItem(GCItems.bucketFuel);
            EventHandlerGC.bucketList.put(GCBlocks.fuel, GCItems.bucketFuel);
        }
    }

    private static Fluid registerFluid(String fluidName, int density, int viscosity, int temperature, boolean gaseous, String fluidTexture) {
        var returnFluid = FluidRegistry.getFluid(fluidName);

        if (returnFluid == null) {
            var texture = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/" + fluidTexture);
            FluidRegistry.registerFluid(new Fluid(fluidName, texture, texture)
                    .setDensity(density)
                    .setViscosity(viscosity)
                    .setTemperature(temperature)
                    .setGaseous(gaseous));
            returnFluid = FluidRegistry.getFluid(fluidName);
        } else {
            returnFluid.setGaseous(gaseous);
        }

        return returnFluid;
    }

    public static void registerDispenserBehaviours() {
        var bucketDispenseBehavior = new BehaviorDefaultDispenseItem() {
            private final BehaviorDefaultDispenseItem dispenseBehavior = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                // Java 16+ Pattern Matching for instanceof
                if (stack.getItem() instanceof ItemBucketGC itembucket) {
                    var blockpos = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
                    if (itembucket.tryPlaceContainedLiquid(null, source.getWorld(), blockpos)) {
                        return new ItemStack(Items.BUCKET);
                    }
                }
                return this.dispenseBehavior.dispense(source, stack);
            }
        };

        Stream.of(GCItems.bucketFuel, GCItems.bucketOil, VenusItems.bucketSulphuricAcid)
                .filter(Objects::nonNull)
                .forEach(item -> BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(item, bucketDispenseBehavior));

        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(MoonItems.meteorChunk, new BehaviorProjectileDispense() {
            @Override
            protected IProjectile getProjectileEntity(World worldIn, IPosition position, ItemStack stack) {
                var meteor = new EntityMeteorChunk(worldIn);
                meteor.setPosition(position.getX(), position.getY(), position.getZ());
                if (stack.getItemDamage() > 0) {
                    meteor.setFire(20);
                    meteor.isHot = true;
                }
                meteor.canBePickedUp = 1;
                return meteor;
            }

            @Override
            protected float getProjectileVelocity() {
                return 1.0F;
            }
        });

        // Local functional interface (Java 16+) cleanly abstracts the exact matching method signature
        @FunctionalInterface
        interface RocketPlacer {
            boolean place(ItemStack stack, World world, TileEntity tile, float cx, float cy, float cz);
        }

        // Local class seamlessly implementing custom dispatch behavior directly inside scope
        class RocketDispenseBehavior extends BehaviorDefaultDispenseItem {
            private final RocketPlacer placer;

            RocketDispenseBehavior(RocketPlacer placer) {
                this.placer = placer;
            }

            @Override
            public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                var world = source.getWorld();
                var pos = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING), 2);
                var iblockstate = world.getBlockState(pos);

                if (iblockstate.getBlock() == GCBlocks.landingPadFull && GCBlocks.landingPadFull.getMetaFromState(iblockstate) == 0) {
                    float centerX = pos.getX() + 0.5F;
                    float centerY = pos.getY() + 0.4F;
                    float centerZ = pos.getZ() + 0.5F;
                    if (placer.place(stack, world, world.getTileEntity(pos), centerX, centerY, centerZ)) {
                        stack.splitStack(1);
                    }
                }
                return stack;
            }
        }

        // Leverages static Method References to bind the logic inside Dispenser Behaviors dynamically
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(MoonItems.rocketTier1, new RocketDispenseBehavior(ItemTier1Rocket::placeRocketOnPad));
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(MarsItems.rocketMars, new RocketDispenseBehavior(ItemTier2Rocket::placeRocketOnPad));
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(MarsItems.rocketCargo, new RocketDispenseBehavior(ItemCargoRocket::placeRocketOnPad));
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(AsteroidsItems.tier3Rocket, new RocketDispenseBehavior(ItemTier3Rocket::placeRocketOnPad));
    }

    public static void registerBCFuel() {
        BuildcraftFuelRegistry.fuel.addFuel(GCFluids.fluidFuel, 5 * MjAPI.MJ, 9000);
    }
}