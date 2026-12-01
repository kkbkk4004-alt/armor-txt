package com.exactarmortexture;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tiny JSON config stored at config/exactarmortexture.json. */
public class ExactArmorConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("exactarmortexture.json");

	private static ExactArmorConfig instance = new ExactArmorConfig();

	/** Master switch (also toggled by the keybind). */
	public boolean enabled = true;
	/** Do not draw armor trim overlays on top of the pack's texture. */
	public boolean hideTrims = true;
	/** Do not draw the enchantment glint over the armor. */
	public boolean hideGlint = true;
	/** Draw leather (dyeable) armor without any dye tint, so you see the raw texture. */
	public boolean ignoreDye = true;

	public static ExactArmorConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				ExactArmorConfig loaded = GSON.fromJson(reader, ExactArmorConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (IOException | RuntimeException e) {
				System.err.println("[exactarmortexture] Could not read config, using defaults: " + e);
			}
		}
		save();
	}

	public static void save() {
		try (Writer writer = Files.newBufferedWriter(PATH)) {
			GSON.toJson(instance, writer);
		} catch (IOException e) {
			System.err.println("[exactarmortexture] Could not write config: " + e);
		}
	}
}
