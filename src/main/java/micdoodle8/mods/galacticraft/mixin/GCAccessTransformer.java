/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.mixin;

import net.minecraftforge.fml.common.asm.transformers.AccessTransformer;

import java.io.IOException;

public class GCAccessTransformer extends AccessTransformer {
	public GCAccessTransformer() throws IOException {
		super("META-INF/galacticraft_at.cfg");
	}
}
