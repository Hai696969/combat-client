package com.example.bighitboxes.module;

import com.example.bighitboxes.module.modules.AutoTotemModule;
import com.example.bighitboxes.module.modules.HitboxesModule;
import com.example.bighitboxes.module.modules.KillAuraModule;
import com.example.bighitboxes.module.modules.TriggerbotModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ModuleManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("bighitboxes.json");

	private static ModuleManager instance;

	public final HitboxesModule hitboxes = new HitboxesModule();
	public final AutoTotemModule autoTotem = new AutoTotemModule();
	public final TriggerbotModule triggerbot = new TriggerbotModule();
	public final KillAuraModule killAura = new KillAuraModule();

	public final List<Module> modules = List.of(hitboxes, autoTotem, triggerbot, killAura);

	public static ModuleManager get() {
		if (instance == null) {
			instance = new ModuleManager();
			instance.load();
		}
		return instance;
	}

	public void tick() {
		for (Module m : modules) {
			if (m.enabled) m.onTick();
		}
	}

	private void load() {
		try {
			if (!Files.exists(PATH)) return;
			JsonObject root = JsonParser.parseString(Files.readString(PATH)).getAsJsonObject();
			for (Module m : modules) {
				if (!root.has(m.name)) continue;
				JsonObject o = root.getAsJsonObject(m.name);
				if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
				if (!o.has("settings")) continue;
				JsonObject ss = o.getAsJsonObject("settings");
				for (Setting s : m.settings) {
					if (!ss.has(s.name)) continue;
					JsonElement e = ss.get(s.name);
					if (s.isBool) s.setBool(e.getAsBoolean());
					else s.setNum(e.getAsDouble());
				}
			}
		} catch (Exception e) {
			System.err.println("[BigHitboxes] Failed to load config: " + e);
		}
	}

	public void save() {
		try {
			JsonObject root = new JsonObject();
			for (Module m : modules) {
				JsonObject o = new JsonObject();
				o.addProperty("enabled", m.enabled);
				JsonObject ss = new JsonObject();
				for (Setting s : m.settings) {
					if (s.isBool) ss.addProperty(s.name, s.getBool());
					else ss.addProperty(s.name, s.getNum());
				}
				o.add("settings", ss);
				root.add(m.name, o);
			}
			Files.writeString(PATH, GSON.toJson(root));
		} catch (Exception e) {
			System.err.println("[BigHitboxes] Failed to save config: " + e);
		}
	}
}
