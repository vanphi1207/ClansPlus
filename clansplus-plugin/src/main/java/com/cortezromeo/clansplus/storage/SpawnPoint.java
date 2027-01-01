package com.cortezromeo.clansplus.storage;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

/**
 * A Location that remembers its world by name, so a spawn in a world that is not loaded yet is not lost.
 */
public class SpawnPoint extends Location {

    private final String worldName;

    public SpawnPoint(String worldName, double x, double y, double z) {
        super(null, x, y, z);
        this.worldName = worldName;
    }

    @Override
    public World getWorld() {
        return Bukkit.getWorld(worldName);
    }

    public String getWorldName() {
        return worldName;
    }

    public static String worldNameOf(Location location) {
        if (location instanceof SpawnPoint spawnPoint)
            return spawnPoint.getWorldName();
        return location.getWorld().getName();
    }

    public static Location of(Location location) {
        if (location == null || location instanceof SpawnPoint || location.getWorld() == null)
            return location;
        SpawnPoint spawnPoint = new SpawnPoint(location.getWorld().getName(), location.getX(), location.getY(), location.getZ());
        spawnPoint.setYaw(location.getYaw());
        spawnPoint.setPitch(location.getPitch());
        return spawnPoint;
    }
}
