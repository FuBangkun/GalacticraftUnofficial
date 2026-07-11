/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.resources.I18n;

import java.util.function.Predicate;

public abstract class CelestialObject implements ICelestial {
	protected final String bodyName;
	@Getter
	@Setter
	public String ownerId;
	@Setter
	private CelestialType type;

	public CelestialObject(CelestialType type, String bodyName) {
		this(bodyName);
		this.type = type;
	}

	public CelestialObject(String bodyName) {
		this.bodyName = bodyName;
	}

	public static Predicate<CelestialObject> filter(String modId) {
		return celestialObject -> celestialObject.getOwnerId().equals(modId);
	}

	@Override
	public String getName() {
		return this.bodyName;
	}

	public String getTranslationKey() {
		return this.getCelestialType().toString() + "." + bodyName;
	}

	@Override
	public CelestialType getCelestialType() {
		return this.type;
	}

	public String getTranslatedName() {
		return I18n.format(this.getTranslationKey());
	}

	public boolean isEqualTo(CelestialType celestialType, String name) {
		return type.equals(celestialType) && bodyName.equalsIgnoreCase(name);
	}
}
