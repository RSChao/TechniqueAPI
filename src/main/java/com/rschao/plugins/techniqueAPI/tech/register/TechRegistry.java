package com.rschao.plugins.techniqueAPI.tech.register;

import java.util.*;
import java.util.logging.Logger;

import com.rschao.plugins.techniqueAPI.TechAPI;
import com.rschao.plugins.techniqueAPI.tech.Technique;
import com.rschao.plugins.techniqueAPI.tech.register.event.SubRegistryCloseEvent;
import com.rschao.plugins.techniqueAPI.tech.register.event.SubRegistryCreateEvent;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class TechRegistry {
    private static final String DEFAULT_REGISTRY_ID = "default";
    private static final Map<String, List<Technique>> fruitTechniques = new HashMap<>();
    private static final List<TechniqueSubRegistry> subRegistries = new ArrayList<>();
    private static String openRegId;
    /**
     * Registers a technique for a specific fruit.
     * This method allows you to add a technique to a fruit's list of techniques.
     * @param fruitId the unique identifier of the fruit
     * @param technique the technique to be registered
     */
    public static void registerTechnique(String fruitId, Technique technique) {
        TechniqueSubRegistry openRegistry = getSubRegistry(openRegId);
        if (openRegistry == null) {
            for(TechniqueSubRegistry subReg : subRegistries){
                if(subReg.getRegisteredGroupIds().contains(fruitId)){
                    openRegistry = subReg;
                    break;
                }
            }
            if(openRegistry == null) {
                throw new IllegalStateException(
                        "No TechniqueSubRegistry is currently open!"
                );
            }
        } if (openRegId == null || !openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
            openRegistry.registerTechnique(fruitId, technique);
        }

        List<Technique> techniques = fruitTechniques.get(fruitId);
        if (techniques != null && techniques.contains(technique)) return;
        fruitTechniques.computeIfAbsent(fruitId, k -> new ArrayList<>()).add(technique);
        if(openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
            logTechnique(technique, true);
        }
    }
    /**
     * Retrieves all normal techniques (non-ultimate) for a specific fruit.
     * @param fruitId the unique identifier of the fruit
     * @return a list of normal techniques for the specified fruit
     */
    public static List<Technique> getNormalTechniques(String fruitId) {
        TechniqueSubRegistry openRegistry = getSubRegistry(openRegId);
        if (openRegistry == null) {
            for(TechniqueSubRegistry subReg : subRegistries){
                if(subReg.getRegisteredGroupIds().contains(fruitId)){
                    openRegistry = subReg;
                    break;
                }
            }
            if(openRegistry == null) {
                throw new IllegalStateException(
                        "No TechniqueSubRegistry is currently open!"
                );
            }
        } if (openRegId != null && !openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
            return openRegistry.getNormalTechniques(fruitId);
        }
        return fruitTechniques.getOrDefault(fruitId, List.of())
            .stream().filter(t -> !t.getMeta().isUltimate()).toList();
    }
    /**
     * Retrieves all ultimate techniques for a specific fruit.
     * @param fruitId the unique identifier of the fruit
     * @return a list of ultimate techniques for the specified fruit
     */

    public static List<Technique> getUltimateTechniques(String fruitId) {
        TechniqueSubRegistry openRegistry = getSubRegistry(openRegId);
        if (openRegistry == null) {
            for(TechniqueSubRegistry subReg : subRegistries){
                if(subReg.getRegisteredGroupIds().contains(fruitId)){
                    openRegistry = subReg;
                    break;
                }
            }
            if(openRegistry == null) {
                throw new IllegalStateException(
                        "No TechniqueSubRegistry is currently open!"
                );
            }
        } if (openRegId != null && !openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
            return openRegistry.getUltimateTechniques(fruitId);
        }
        return fruitTechniques.getOrDefault(fruitId, List.of())
            .stream().filter(t -> t.getMeta().isUltimate()).toList();
    }
    /**
     * Retrieves all techniques (both normal and ultimate) for a specific fruit.
     * @param fruitId the unique identifier of the fruit
     * @return a list of all techniques for the specified fruit
     */
    //a method to get all techniques (normal and ultimates) from a fruit
    public static List<Technique> getAllTechniques(String fruitId) {
        TechniqueSubRegistry openRegistry = getSubRegistry(openRegId);
        if (openRegistry == null) {
            for(TechniqueSubRegistry subReg : subRegistries){
                if(subReg.getRegisteredGroupIds().contains(fruitId)){
                    openRegistry = subReg;
                    break;
                }
            }
            if(openRegistry == null) {
                throw new IllegalStateException(
                        "No TechniqueSubRegistry is currently open!"
                );
            }
        } if (openRegId != null && !openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
            return openRegistry.getAllTechniques(fruitId);
        }
        return fruitTechniques.getOrDefault(fruitId, List.of());
    }
    /**
     * Unregisters a technique from a specific fruit.
     * This method allows you to remove a technique from a fruit's list of techniques.
     * @param fruitId the unique identifier of the fruit
     * @param technique the technique to be unregistered
     */
    public static void unregisterTechnique(String fruitId, Technique technique) {
        TechniqueSubRegistry openRegistry = getSubRegistry(openRegId);
        if (openRegistry == null) {
            for(TechniqueSubRegistry subReg : subRegistries){
                if(subReg.getRegisteredGroupIds().contains(fruitId)){
                    openRegistry = subReg;
                    break;
                }
            }
            if(openRegistry == null) {
                throw new IllegalStateException(
                        "No TechniqueSubRegistry is currently open!"
                );
            }
        } if (openRegId != null && !openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
            openRegistry.unregisterTechnique(fruitId, technique);
        }
        List<Technique> techniques = fruitTechniques.get(fruitId);
        if (techniques != null) {
            techniques.remove(technique);
            if (techniques.isEmpty()) {
                fruitTechniques.remove(fruitId);
                if(openRegId != null && openRegId.equalsIgnoreCase(DEFAULT_REGISTRY_ID)) {
                    logTechnique(technique, true);
                }
            }
        }
    }
    /**
     * Retrieves the ID of the currently open registry.
     * @return the ID of the open registry, or null if none is open
     */
    public static @Nullable String getOpenRegId() {
        return openRegId;
    }

    protected static void setOpenRegId(String regId) {
        openRegId = regId;
    }

    /**
     * Clears all registered techniques for all fruits.
     * This method removes all techniques from the registry.
     */
    public static void clearAllTechniques() {
        fruitTechniques.clear();
    }

    /**
     * Retrieves a technique by its unique identifier.
     * This method searches through all registered techniques and returns the one with the specified ID.
     * @param id the unique identifier of the technique
     * @return the technique with the specified ID, or null if not found
     */
    public static Technique getById(String id) {
        for (List<Technique> techniques : fruitTechniques.values()) {
            for (Technique technique : techniques) {
                if (technique.getId().equals(id)) {
                    return technique;
                }
            }
        }
        return null;
    }

    public static Technique getByName(String name) {
        for (List<Technique> techniques : fruitTechniques.values()) {
            for (Technique technique : techniques) {
                if (technique.getDisplayName().equalsIgnoreCase(name)) {
                    return technique;
                }
            }
        }
        return null;
    }

    protected static void logTechnique(Technique t, boolean isRegistering){
        Logger l = Logger.getLogger("TechAPI");

        if(isRegistering) l.info("Registered Technique: " + t.getDisplayName() + " (ID: " + t.getId() + ", Ultimate: " + t.getMeta().isUltimate() + ")");
        else l.info("Unregistered Technique: " + t.getDisplayName() + " (ID: " + t.getId() + ", Ultimate: " + t.getMeta().isUltimate() + ")");
    }
    /**
     * Summarizes the registered techniques for all fruits.
     * This method logs a summary of the number of techniques, normal techniques, and ultimate techniques for each registered group.
     */
    public static void summarizeTechniques(){
        Logger l = Logger.getLogger("TechAPI");
        int amnt = 0;

        l.info("=== Technique Summary ===");
        for(TechniqueSubRegistry sr : subRegistries){
            amnt+= sr.getRegisteredGroupIds().size();
            for(String fruitId : sr.getRegisteredGroupIds()){
                l.info("ID: " + fruitId);
                l.info("    Techniques: " + sr.getAllTechniques(fruitId).size());
                for (String string : Arrays.asList("    Non-Ultis: " + sr.getNormalTechniques(fruitId).size(),
                "    Ultis: " + sr.getUltimateTechniques(fruitId).size())) {
                    l.info(string);
                }
            }
        }
        l.info("=== End of Summary ===");
        l.info("Total Registered Groups: " + amnt);
    }
    /**
     * Summarizes the registered techniques for a specific fruit and sends the summary to a player.
     * @param p the player to send the summary to
     * @param fruitId the unique identifier of the fruit
     */
    public static void summarizeGroupTechniques(Player p, String fruitId){
        if(!fruitTechniques.containsKey(fruitId)){
            p.sendMessage("No techniques registered for group ID: " + fruitId);
            return;
        }
        p.sendMessage("=== Group Technique Summary ===");
        p.sendMessage("ID: " + fruitId);
        for(Technique technique : fruitTechniques.get(fruitId)){
            p.sendMessage("===============================");
            p.sendMessage("    ID: " + technique.getId());
            p.sendMessage("    Name " + technique.getDisplayName());
            p.sendMessage("    Ultimate: " + technique.getMeta().isUltimate());
            p.sendMessage("    Description: ");
            for(String line : technique.getMeta().getDescription()){
                p.sendMessage("        " + line);
            }
            p.sendMessage("    Cooldown: " + technique.getMeta().getCooldownMillis());
            p.sendMessage("===============================");
        }
        p.sendMessage("=== End of Summary ===");
    }
    /**
     * Retrieves a list of all registered fruit IDs.
     * @return a list of registered fruit IDs
     */
    public static List<String> getRegisteredFruitIds() {
        return new ArrayList<>(fruitTechniques.keySet());
    }

    /**
     * Logs a summary of all techniques per fruit group to a file that has the name of the group and the date of the summary. The file should be saved in a "technique_summaries" folder within the plugin's data folder.
     */
    public static void logSummaryToFile() {
        Logger l = Logger.getLogger("TechAPI");
        String folderPath = TechAPI.INSTANCE.getDataFolder() + "/technique_summaries";
        java.io.File folder = new java.io.File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        for (String fruitId : fruitTechniques.keySet()) {
            String fileName = "technique_summary_" + fruitId + ".txt";
            java.io.File file = new java.io.File(folderPath + "/" + fileName);
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file, true))) {
                writer.println("=== Technique Summary for group: " + fruitId + " ===");
                for (Technique technique : fruitTechniques.get(fruitId)) {
                    writer.println("===============================");
                    writer.println("Group ID: " + fruitId);
                    writer.println("    ID: " + technique.getId());
                    writer.println("    Name " + technique.getDisplayName());
                    writer.println("    Ultimate: " + technique.getMeta().isUltimate());
                    writer.println("    Description: ");
                    for (String line : technique.getMeta().getDescription()) {
                        writer.println("        " + line);
                    }
                    writer.println("    Cooldown: " + technique.getMeta().getCooldownMillis());
                    writer.println("===============================");
                }
                writer.println(); // separación entre runs
            } catch (java.io.IOException e) {
                l.severe("Failed to write summary for group " + fruitId + ": " + e.getMessage());
            }
        }
    }

    protected static void registerSubRegistry(TechniqueSubRegistry subRegistry) {
        if(subRegistries.contains(subRegistry)) return;
        subRegistries.add(subRegistry);
        SubRegistryCreateEvent event = new SubRegistryCreateEvent(subRegistry.getRegId());
        TechAPI.INSTANCE.getServer().getPluginManager().callEvent(event);
    }

    public static List<TechniqueSubRegistry> getSubRegistries() {
        return new ArrayList<>(subRegistries);
    }

    public static @Nullable TechniqueSubRegistry getSubRegistry(String regId) {
        for (TechniqueSubRegistry subRegistry : subRegistries) {
            if (subRegistry.getRegId().equals(regId)) {
                return subRegistry;
            }
        }
        return null;
    }

    public static TechniqueSubRegistry empty(){
        return new TechniqueSubRegistry("empty", null, null, false, null);
    }

    public static void closeOpenRegistry() {
        if (openRegId != null) {
            TechniqueSubRegistry openRegistry = getSubRegistry(openRegId);
            if (openRegistry != null) {
                openRegistry.closeRegistry();
                SubRegistryCloseEvent event = new SubRegistryCloseEvent(openRegId);
                TechAPI.INSTANCE.getServer().getPluginManager().callEvent(event);
            }
        }
    }



}
