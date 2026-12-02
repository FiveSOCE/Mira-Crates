package com.mira.crates.service;

import com.mira.crates.MiraCratesPlugin;
import com.mira.crates.model.CrateLocation;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.TextDisplay;
import org.bukkit.persistence.PersistentDataType;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * MiraCrates owns temporary DecentHolograms labels, not permanent DH config files.
 * Locations are the source of truth and are synchronized on startup/reload.
 */
public final class CrateHologramService {
    private final MiraCratesPlugin plugin;
    private final DefinitionService definitions;
    private final CrateLocationService locations;
    private final NamespacedKey legacyMarkerKey;
    private final NamespacedKey legacyBlockKey;
    private final Set<String> ownedHolograms = new HashSet<>();
    private final boolean enabled;
    private final double height;

    public CrateHologramService(MiraCratesPlugin plugin, DefinitionService definitions, CrateLocationService locations) {
        this.plugin = plugin;
        this.definitions = definitions;
        this.locations = locations;
        this.legacyMarkerKey = new NamespacedKey("miracrates", "crate_hologram");
        this.legacyBlockKey = new NamespacedKey("miracrates", "crate_hologram_block");
        this.enabled = plugin.getConfig().getBoolean("holograms.enabled", true);
        this.height = plugin.getConfig().getDouble("holograms.height", 1.65D);
    }

    public boolean available() {
        return enabled && Bukkit.getPluginManager().isPluginEnabled("DecentHolograms");
    }

    public void syncAll() {
        removeAllOwned();
        if (!enabled) return;
        if (!available()) {
            plugin.getLogger().warning("Crate holograms are enabled, but DecentHolograms is not installed/enabled. Crates will work without holograms.");
            return;
        }

        java.util.List<Block> stale = new ArrayList<>();
        for (CrateLocation crateLocation : new ArrayList<>(locations.all())) {
            World world = Bukkit.getWorld(crateLocation.world());
            if (world == null) continue;

            Block block = world.getBlockAt(crateLocation.x(), crateLocation.y(), crateLocation.z());
            boolean validBlock = block.getState() instanceof org.bukkit.block.ShulkerBox;
            boolean validDefinition = definitions.crate(crateLocation.crateId()).isPresent();
            if (!validBlock || !validDefinition) {
                stale.add(block);
                continue;
            }
            create(block, crateLocation.crateId());
        }

        for (Block block : stale) locations.remove(block);
    }

    public void create(Block block, String crateId) {
        if (!available()) return;
        remove(block);

        String displayName = definitions.crate(crateId)
                .map(crate -> crate.displayName())
                .orElse(crateId);
        Location location = block.getLocation().add(0.5D, height, 0.5D);
        String name = hologramName(block);
        try {
            DHAPI.createHologram(name, location, false, Collections.singletonList(displayName));
            ownedHolograms.add(name);
        } catch (RuntimeException | LinkageError e) {
            plugin.getLogger().warning("Unable to create DecentHolograms crate label " + name + ": " + e.getMessage());
        }
    }

    public void remove(Block block) {
        String name = hologramName(block);
        removeDecentHologram(name);
        ownedHolograms.remove(name);
        // Remove stale vanilla TextDisplay labels created by earlier MiraCrates releases.
        String key = blockKey(block);
        for (TextDisplay display : block.getWorld().getEntitiesByClass(TextDisplay.class)) {
            String stored = display.getPersistentDataContainer().get(legacyBlockKey, PersistentDataType.STRING);
            Byte marker = display.getPersistentDataContainer().get(legacyMarkerKey, PersistentDataType.BYTE);
            if (marker != null && marker == (byte) 1 && key.equals(stored)) display.remove();
        }
    }

    public void removeAllOwned() {
        // Handles labels that survived a plugin reload as well as labels from this instance.
        for (String name : new HashSet<>(ownedHolograms)) removeDecentHologram(name);
        ownedHolograms.clear();
        for (CrateLocation crateLocation : new ArrayList<>(locations.all())) {
            World world = Bukkit.getWorld(crateLocation.world());
            if (world != null) {
                removeDecentHologram(hologramName(world.getBlockAt(crateLocation.x(), crateLocation.y(), crateLocation.z())));
            }
        }
        // Clean up old marker-tagged TextDisplays even if the crate itself has been removed.
        for (World world : Bukkit.getWorlds()) {
            for (TextDisplay display : world.getEntitiesByClass(TextDisplay.class)) {
                Byte marker = display.getPersistentDataContainer().get(legacyMarkerKey, PersistentDataType.BYTE);
                if (marker != null && marker == (byte) 1) display.remove();
            }
        }
    }

    public void shutdown() {
        removeAllOwned();
    }

    private void removeDecentHologram(String name) {
        if (!Bukkit.getPluginManager().isPluginEnabled("DecentHolograms")) return;
        try {
            Hologram hologram = DHAPI.getHologram(name);
            if (hologram != null) DHAPI.removeHologram(name);
        } catch (RuntimeException | LinkageError e) {
            plugin.getLogger().warning("Unable to remove DecentHolograms crate label " + name + ": " + e.getMessage());
        }
    }

    private static String hologramName(Block block) {
        UUID id = UUID.nameUUIDFromBytes(blockKey(block).getBytes(StandardCharsets.UTF_8));
        return "miracrates_" + id.toString().replace("-", "");
    }

    private static String blockKey(Block block) {
        return block.getWorld().getName() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
    }
}
