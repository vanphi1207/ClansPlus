package com.cortezromeo.clansplus.storage;

import com.cortezromeo.clansplus.util.MessageUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps data that could not be loaded from being overwritten by the next save.
 */
public final class StorageGuard {

    // clan -> storage number -> slot -> raw base64 exactly as it was read
    private static final Map<String, Map<Integer, Map<Integer, String>>> LOCKED = new ConcurrentHashMap<>();
    // clans whose row could only be partially read
    private static final Set<String> UNSAFE_CLANS = ConcurrentHashMap.newKeySet();

    private StorageGuard() {
    }

    public static void lock(String clanName, int storageNumber, Map<Integer, String> rawItems, Exception cause) {
        LOCKED.computeIfAbsent(clanName, key -> new ConcurrentHashMap<>()).put(storageNumber, new HashMap<>(rawItems));
        MessageUtil.log("&c[ClansPlus] Storage #" + storageNumber + " of clan " + clanName
                + " could not be read and is now LOCKED. Its data is kept untouched.");
        cause.printStackTrace();
    }

    public static boolean isLocked(String clanName, int storageNumber) {
        return getLocked(clanName).containsKey(storageNumber);
    }

    public static Map<Integer, Map<Integer, String>> getLocked(String clanName) {
        return LOCKED.getOrDefault(clanName, Map.of());
    }

    public static void markUnsafe(String clanName) {
        UNSAFE_CLANS.add(clanName);
        MessageUtil.log("&c[ClansPlus] Clan " + clanName + " was only partially loaded. It will NOT be saved until the data is fixed and the server restarts.");
    }

    public static boolean isUnsafe(String clanName) {
        return UNSAFE_CLANS.contains(clanName);
    }

    public static void forget(String clanName) {
        LOCKED.remove(clanName);
        UNSAFE_CLANS.remove(clanName);
    }
}
