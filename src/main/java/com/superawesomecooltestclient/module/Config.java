package com.superawesomecooltestclient.module;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.superawesomecooltestclient.SuperAwesomeCoolTestClient;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir()
			.resolve(SuperAwesomeCoolTestClient.MOD_ID + ".json");

	public static void load() {
		if (!Files.exists(FILE)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			for (Module m : Modules.ALL) {
				if (root.has(m.id)) m.enabled = root.get(m.id).getAsBoolean();
			}
			HighlighterModule h = Modules.HIGHLIGHTER;
			if (root.has("hue")) h.hue = root.get("hue").getAsFloat();
			if (root.has("saturation")) h.saturation = root.get("saturation").getAsFloat();
			if (root.has("brightness")) h.brightness = root.get("brightness").getAsFloat();
			if (root.has("rainbow")) h.rainbow = root.get("rainbow").getAsBoolean();
			if (root.has("auto_crystal_rate")) Modules.AUTO_CRYSTAL.rate =
					Math.max(1, Math.min(20, root.get("auto_crystal_rate").getAsInt()));
		} catch (Exception e) {
			SuperAwesomeCoolTestClient.LOGGER.warn("Could not load config", e);
		}
	}

	public static void save() {
		JsonObject root = new JsonObject();
		for (Module m : Modules.ALL) root.addProperty(m.id, m.enabled);
		HighlighterModule h = Modules.HIGHLIGHTER;
		root.addProperty("hue", h.hue);
		root.addProperty("saturation", h.saturation);
		root.addProperty("brightness", h.brightness);
		root.addProperty("rainbow", h.rainbow);
		root.addProperty("auto_crystal_rate", Modules.AUTO_CRYSTAL.rate);
		try {
			Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			SuperAwesomeCoolTestClient.LOGGER.warn("Could not save config", e);
		}
	}

	private Config() {}
}
