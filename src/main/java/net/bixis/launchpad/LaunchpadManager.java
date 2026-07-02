package net.bixis.launchpad;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.bukkit.block.Block;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class LaunchpadManager {

    private final BixisLaunchpadPlugin plugin;
    private final File dataFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private final Map<String, Launchpad> byLocation = new HashMap<>();
    private final List<Launchpad> all = new ArrayList<>();
    private int nextId = 1;

    public LaunchpadManager(BixisLaunchpadPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "launchpads.json");
        load();
    }

    private static String key(Block block) {
        return block.getWorld().getName() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
    }

    public Launchpad getAt(Block block) {
        return byLocation.get(key(block));
    }

    public boolean register(Block block, double horizontal, double vertical) {
        String k = key(block);
        if (byLocation.containsKey(k)) return false;
        Launchpad lp = new Launchpad(
                nextId++,
                block.getWorld().getName(),
                block.getX(), block.getY(), block.getZ(),
                horizontal, vertical
        );
        byLocation.put(k, lp);
        all.add(lp);
        save();
        return true;
    }

    public boolean remove(Block block) {
        Launchpad lp = byLocation.remove(key(block));
        if (lp == null) return false;
        all.remove(lp);
        save();
        return true;
    }

    public List<Launchpad> getAll() {
        return Collections.unmodifiableList(all);
    }

    public Launchpad getById(int id) {
        return all.stream().filter(l -> l.getId() == id).findFirst().orElse(null);
    }

    private void load() {
        if (!dataFile.exists()) return;
        try (Reader reader = new FileReader(dataFile)) {
            Type type = new TypeToken<List<Launchpad>>() {}.getType();
            List<Launchpad> loaded = gson.fromJson(reader, type);
            if (loaded == null) return;
            for (Launchpad lp : loaded) {
                byLocation.put(lp.getKey(), lp);
                all.add(lp);
                if (lp.getId() >= nextId) nextId = lp.getId() + 1;
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load launchpads.json: " + e.getMessage());
        }
    }

    private void save() {
        plugin.getDataFolder().mkdirs();
        try (Writer writer = new FileWriter(dataFile)) {
            gson.toJson(all, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save launchpads.json: " + e.getMessage());
        }
    }
}
