/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import com.google.common.collect.ImmutableMap;
import jakarta.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ICustomModelLoader;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.client.model.obj.OBJModel;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/*
 * Loader for OBJ models.
 * To enable your mod call instance.addDomain(modid).
 * If you need more control over accepted resources - extend the class, and register a new instance with ModelLoaderRegistry.
 */
public class OBJLoaderGC implements ICustomModelLoader {
    public static final OBJLoaderGC instance = new OBJLoaderGC();

    static {
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(instance);
    }

    private final Set<String> enabledDomains = new HashSet<>();
    private final Map<ResourceLocation, IModel> cache = new HashMap<>();
    private IResourceManager manager;

    public void addDomain(String domain) {
        enabledDomains.add(domain.toLowerCase());
    }

    @Override
    public void onResourceManagerReload(@Nonnull IResourceManager resourceManager) {
        this.manager = resourceManager;
        cache.clear();
    }

    @Override
    public boolean accepts(ResourceLocation modelLocation) {
        return enabledDomains.contains(modelLocation.getNamespace()) && modelLocation.getPath().endsWith(".obj");
    }

    @Override
    public IModel loadModel(@Nonnull ResourceLocation modelLocation) throws IOException {
        IModel model = null;
        if (cache.containsKey(modelLocation)) {
            model = cache.get(modelLocation);
        } else {
            String prefix = modelLocation.getPath().contains("models/") ? "" : "models/";
            ResourceLocation file = new ResourceLocation(modelLocation.getNamespace(), prefix + modelLocation.getPath());
            IResource resource = manager.getResource(file);
            if (resource != null) {
                OBJModel.Parser parser = new OBJModel.Parser(resource, manager);
                try {
                    model = parser.parse().process(ImmutableMap.of("flip-v", "true"));
                } finally {
                    resource.getInputStream().close();
                    cache.put(modelLocation, model);
                }
            }
        }
        if (model == null) {
            return ModelLoaderRegistry.getMissingModel();
        }
        return model;
    }
}
