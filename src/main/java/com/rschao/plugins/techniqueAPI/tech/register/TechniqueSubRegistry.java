package com.rschao.plugins.techniqueAPI.tech.register;

import com.rschao.plugins.techniqueAPI.TechAPI;
import com.rschao.plugins.techniqueAPI.tech.Technique;
import com.rschao.plugins.techniqueAPI.tech.register.event.SubRegistryCloseEvent;
import com.rschao.plugins.techniqueAPI.tech.register.event.SubRegistryOpenEvent;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class TechniqueSubRegistry {

    private final String regId;
    private final String configFilePath;
    private final String configSection;
    private final boolean usesAwakening;
    private final Function<Player, List<String>> groupIDGetter;
    private final Map<String, List<Technique>> techniques = new java.util.HashMap<>();

    public TechniqueSubRegistry(String regId, String configFilePath, String configSection, boolean usesAwakening, Function<Player, List<String>> groupIDGetter) {
        this.regId = regId;
        this.configFilePath = configFilePath;
        this.configSection = configSection;
        this.usesAwakening = usesAwakening;
        this.groupIDGetter = groupIDGetter;
    }

    public String getRegId() {
        return regId;
    }

    public String getConfigFilePath() {
        return configFilePath;
    }

    public String getConfigSection() {
        return configSection;
    }

    public boolean usesAwakening() {
        return usesAwakening;
    }

    /**
     * Registers a technique for a specific fruit.
     * This method allows you to add a technique to a fruit's list of techniques.
     * @param fruitId the unique identifier of the fruit
     * @param technique the technique to be registered
     */
    protected void registerTechnique(String fruitId, Technique technique) {
        List<Technique> techniques = this.techniques.get(fruitId);
        if (techniques != null) {
            if(techniques.contains(technique)) return;
        }
        this.techniques.computeIfAbsent(fruitId, k -> new ArrayList<>()).add(technique);
        TechRegistry.logTechnique(technique, true);
    }
    /**
     * Retrieves all normal techniques (non-ultimate) for a specific fruit.
     * @param fruitId the unique identifier of the fruit
     * @return a list of normal techniques for the specified fruit
     */
    protected List<Technique> getNormalTechniques(String fruitId) {
        return techniques.getOrDefault(fruitId, List.of())
                .stream().filter(t -> !t.getMeta().isUltimate()).toList();
    }
    /**
     * Retrieves all ultimate techniques for a specific fruit.
     * @param fruitId the unique identifier of the fruit
     * @return a list of ultimate techniques for the specified fruit
     */

    protected List<Technique> getUltimateTechniques(String fruitId) {
        return techniques.getOrDefault(fruitId, List.of())
                .stream().filter(t -> t.getMeta().isUltimate()).toList();
    }
    /**
     * Retrieves all techniques (both normal and ultimate) for a specific fruit.
     * @param fruitId the unique identifier of the fruit
     * @return a list of all techniques for the specified fruit
     */
    protected List<Technique> getAllTechniques(String fruitId) {
        return techniques.getOrDefault(fruitId, List.of());
    }
    /**
     * Unregisters a technique from a specific fruit.
     * This method allows you to remove a technique from a fruit's list of techniques.
     * @param fruitId the unique identifier of the fruit
     * @param technique the technique to be unregistered
     */
    protected void unregisterTechnique(String fruitId, Technique technique) {
        List<Technique> techniques = this.techniques.get(fruitId);
        if (techniques != null) {
            techniques.remove(technique);
            if (techniques.isEmpty()) {
                this.techniques.remove(fruitId);
                TechRegistry.logTechnique(technique, false);
            }
        }
    }

    /**
     * Clears all registered techniques for all fruits.
     * This method removes all techniques from the registry.
     */
    public void clearAllTechniques() {
        techniques.clear();
    }
    /**
     * Retrieves a list of all registered group IDs in this sub-registry.
     * @return a list of all registered group IDs
     */
    public List<String> getRegisteredGroupIds() {
        return new ArrayList<>(techniques.keySet());
    }

    /**
     * Retrieves a technique by its unique identifier.
     * This method searches through all registered techniques and returns the one with the specified ID.
     * @param id the unique identifier of the technique
     * @return the technique with the specified ID, or null if not found
     */
    public Technique getById(String id) {
        for (List<Technique> techniques : techniques.values()) {
            for (Technique technique : techniques) {
                if (technique.getId().equals(id)) {
                    return technique;
                }
            }
        }
        return null;
    }

    public Technique getByName(String name) {
        for (List<Technique> techniques : techniques.values()) {
            for (Technique technique : techniques) {
                if (technique.getDisplayName().equalsIgnoreCase(name)) {
                    return technique;
                }
            }
        }
        return null;
    }

    public List<String> getGroupIDs(Player player) {
        if (groupIDGetter != null) {
            return groupIDGetter.apply(player);
        }
        return List.of();
    }
    /**
     * Opens the registry for the current sub-registry.
     * This method sets the open registry ID in the TechRegistry to the current sub-registry's ID.
     * Calls a SubRegistryOpenEvent to notify listeners that the registry has been opened.
     */
    public void openRegistry() {
        TechRegistry.setOpenRegId(regId);
        SubRegistryOpenEvent event = new SubRegistryOpenEvent(regId);
        TechAPI.INSTANCE.getServer().getPluginManager().callEvent(event);
    }
    /**
     * Closes the registry for the current sub-registry.
     * This method clears the open registry ID in the TechRegistry if it matches the current sub-registry's ID.
     * Calls a SubRegistryCloseEvent to notify listeners that the registry has been closed.
     */
    public void closeRegistry() {
        if(TechRegistry.getOpenRegId() != null && TechRegistry.getOpenRegId().equals(regId)) {
            TechRegistry.setOpenRegId(null);
            SubRegistryCloseEvent event = new SubRegistryCloseEvent(regId);
            TechAPI.INSTANCE.getServer().getPluginManager().callEvent(event);
        }
    }
}
