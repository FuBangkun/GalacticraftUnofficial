/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeAdaptive;
import micdoodle8.mods.galacticraft.api.world.*;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome.SpawnListEntry;
import org.apache.commons.lang3.builder.EqualsBuilder;

import java.util.*;
import java.util.function.Predicate;

public abstract class CelestialBody extends CelestialObject implements Comparable<CelestialBody> {
	public AtmosphereInfo atmosphere = new AtmosphereInfo(false, false, false, 0.0F, 0.0F, 1.0F);
	public LinkedList<Biome> biomesToGenerate;
	public BiomeGenBaseGC[] biomesToAdapt;
	/**
	 * -- GETTER --
	 * Used for rendering planet's location on the map. <p> Value of 2.0F would result in the planet being rendered twice as large as earth.
	 */
	@Getter
	protected float relativeSize = 1.0F;
	/**
	 * -- GETTER --
	 * Used for rendering planet's location on the map. <p> Value of 2.0F would result in an ellipse with twice the radius of the overworld.
	 */
	@Getter
	protected ScalableDistance relativeDistanceFromCenter = new ScalableDistance(1.0F);
	/**
	 * -- GETTER --
	 * Multiplier for length of time relative to earth that this planet takes to orbit fully. <p> Value of 2.0F would result in the planet rotating twice as slow (and therefore take twice as long) as the earth takes to revolve around the sun.
	 */
	@Getter
	protected float relativeOrbitTime = 1.0F;
	/**
	 * -- GETTER --
	 * Used for rendering planet's location on the map. <p> Value of 1π would result in the planet being rendered directly accross from the original position <p> Value of 2π is a full rotation and therefore would be rendered at the same spot as the original position
	 */
	@Getter
	protected float phaseShift = 0.0F;
	@Getter
	protected int dimensionID = -1;
	protected Class<? extends WorldProvider> providerClass;
	@Setter
	@Getter
	protected String dimensionSuffix;
	protected boolean autoRegisterDimension = false;
	@Getter
	protected boolean isReachable = false;
	protected boolean forceStaticLoad = true;
	protected int tierRequired = 0;
	protected LinkedList<Biome> biomeInfo;
	protected LinkedList<SpawnListEntry> mobInfo;

	protected ResourceLocation celestialBodyIcon;

	@Getter
	protected float ringColorR = 1.0F;
	@Getter
	protected float ringColorG = 1.0F;
	@Getter
	protected float ringColorB = 1.0F;

	protected ArrayList<String> checklistKeys = new ArrayList<>();

	public CelestialBody(String bodyName) {
		super(bodyName);
	}

	public CelestialBody(String type, String bodyName) {
		this(CelestialType.create(type), bodyName);
	}

	public CelestialBody(CelestialType type, String bodyName) {
		super(type, bodyName);
	}

	public static Predicate<CelestialBody> filterReachable() {
		return CelestialBody::isReachable;
	}

	public int getID() {
		return dimensionID;
	}

	@Override
	public void setOwnerId(String ownerId) {
		super.setOwnerId(ownerId);
	}

	public int getTierRequirement() {
		return this.tierRequired;
	}

	public CelestialBody setTierRequired(int tierRequired) {
		this.tierRequired = tierRequired;
		return this;
	}

	public CelestialBody setRelativeSize(float relativeSize) {
		this.relativeSize = relativeSize;
		return this;
	}

	public CelestialBody setRelativeDistanceFromCenter(ScalableDistance relativeDistanceFromCenter) {
		this.relativeDistanceFromCenter = relativeDistanceFromCenter;
		return this;
	}

	public CelestialBody setPhaseShift(float phaseShift) {
		this.phaseShift = phaseShift;
		return this;
	}

	public CelestialBody setRelativeOrbitTime(float relativeOrbitTime) {
		this.relativeOrbitTime = relativeOrbitTime;
		return this;
	}

	public CelestialBody setAtmosphere(AtmosphereInfo atmos) {
		this.atmosphere = atmos;
		return this;
	}

	public CelestialBody setDimensionInfo(int dimID, Class<? extends WorldProvider> providerClass) {
		return this.setDimensionInfo(dimID, providerClass, true);
	}

	public CelestialBody setDimensionInfo(int providerId, Class<? extends WorldProvider> providerClass, boolean autoRegister) {
		this.dimensionID = providerId;
		this.providerClass = providerClass;
		this.autoRegisterDimension = autoRegister;
		this.isReachable = true;
		return this;
	}

	public boolean shouldAutoRegister() {
		return this.autoRegisterDimension;
	}

	public Class<? extends WorldProvider> getWorldProvider() {
		return this.providerClass;
	}

	/**
	 * Use this to list the atmospheric gases on the celestial body, starting with the most abundant Do not include trace gases (anything less than 0.25%) (Do not use for stars!)
	 */
	public CelestialBody atmosphereComponents(EnumAtmosphericGas... gasses) {
		this.atmosphere.composition.addAll(Arrays.asList(gasses));
		return this;
	}

	/**
	 * Use this to list the atmospheric gases on the celestial body, starting with the most abundant Do not include trace gases (anything less than 0.25%) (Do not use for stars!)
	 */
	public CelestialBody atmosphereComponents(Collection<EnumAtmosphericGas> collection) {
		this.atmosphere.composition.addAll(collection);
		return this;
	}

	/**
	 * Use this to list the atmospheric gases on the celestial body, starting with the most abundant Do not include trace gases (anything less than 0.25%) (Do not use for stars!)
	 */
	public CelestialBody atmosphereComponent(EnumAtmosphericGas gas) {
		this.atmosphere.composition.add(gas);
		return this;
	}

	public CelestialBody setRingColorRGB(float ringColorR, float ringColorG, float ringColorB) {
		this.ringColorR = ringColorR;
		this.ringColorG = ringColorG;
		this.ringColorB = ringColorB;
		return this;
	}

	public ResourceLocation getBodyIcon() {
		return this.celestialBodyIcon;
	}

	public CelestialBody setBodyIcon(ResourceLocation planetIcon) {
		this.celestialBodyIcon = planetIcon;
		return this;
	}

	public boolean getForceStaticLoad() {
		return this.forceStaticLoad;
	}

	public CelestialBody setForceStaticLoad(boolean force) {
		this.forceStaticLoad = force;
		return this;
	}

	public void addChecklistKeys(String... keys) {
		this.checklistKeys.addAll(Arrays.asList(keys));
	}

	public List<String> getChecklistKeys() {
		return this.checklistKeys;
	}

	@Override
	public int hashCode() {
		return this.getTranslationKey().hashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other instanceof CelestialBody) {
			return new EqualsBuilder().append(this.getTranslationKey(), ((CelestialBody) other).getTranslationKey()).isEquals();
		}

		return false;
	}

	@Override
	public int compareTo(CelestialBody other) {
		ScalableDistance thisDistance = this.getRelativeDistanceFromCenter();
		ScalableDistance otherDistance = other.getRelativeDistanceFromCenter();
		return Float.compare(thisDistance.unScaledDistance, otherDistance.unScaledDistance);
	}

	public void setUnreachable() {
		this.isReachable = false;
	}

	public void setBiomeInfo(Biome... biomes) {
		this.biomeInfo = new LinkedList<>();
		this.biomesToGenerate = new LinkedList<>();
		LinkedList<BiomeGenBaseGC> adaptiveBiomes = new LinkedList<>();
		int index = 0;
		for (Biome b : biomes) {
			this.biomeInfo.add(b);
			if (b instanceof BiomeGenBaseGC && ((BiomeGenBaseGC) b).isAdaptiveBiome) {
				this.biomesToGenerate.add(BiomeAdaptive.register(index++, (BiomeGenBaseGC) b));
				adaptiveBiomes.add((BiomeGenBaseGC) b);
			} else {
				this.biomesToGenerate.add(b);
			}
		}
		this.biomesToAdapt = adaptiveBiomes.toArray(new BiomeGenBaseGC[0]);
	}

	public List<Biome> getBiomes() {
		return this.biomeInfo;
	}

	public void addMobInfo(SpawnListEntry entry) {
		if (this.mobInfo == null) {
			this.mobInfo = new LinkedList<>();
		}
		this.mobInfo.add(entry);
	}

	public void initialiseMobSpawns() {
		if (this.biomeInfo != null && this.mobInfo != null) {
			for (Biome biome : this.biomeInfo) {
				if (biome instanceof IMobSpawnBiome) {
					((IMobSpawnBiome) biome).initialiseMobLists(this.mobInfo);
				}
			}
		}
	}

	public List<Block> getSurfaceBlocks() {
		if (this.providerClass != null && IGalacticraftWorldProvider.class.isAssignableFrom(this.providerClass)) {
			try {
				return ((IGalacticraftWorldProvider) this.providerClass.newInstance()).getSurfaceBlocks();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	public static class ScalableDistance {

		public final float unScaledDistance;
		public final float scaledDistance;

		public ScalableDistance(float unScaledDistance, float scaledDistance) {
			this.unScaledDistance = unScaledDistance;
			this.scaledDistance = scaledDistance;
		}

		public ScalableDistance(float distance) {
			this(distance, distance);
		}
	}
}
