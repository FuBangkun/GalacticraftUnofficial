package micdoodle8.mods.galacticraft.mixin;

import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class GCLateLoader implements ILateMixinLoader {
	@Override
	public List<String> getMixinConfigs() {
		ArrayList<String> configs = new ArrayList<>();
		configs.add("mixins.galacticraft.late.json");
		return configs;
	}
}
