package com.rschao.plugins.techniqueAPI.tech.register.event;

import com.rschao.plugins.techniqueAPI.tech.register.TechRegistry;
import com.rschao.plugins.techniqueAPI.tech.register.TechniqueSubRegistry;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SubRegistryCreateEvent extends Event {
    private static final HandlerList HANDLERS_LIST = new HandlerList();
    private final String regId;
    public HandlerList getHandlers() {
        return HANDLERS_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS_LIST;
    }

    public SubRegistryCreateEvent(String regId) {
        this.regId = regId;
    }

    public String getRegId() {
        return regId;
    }

    public TechniqueSubRegistry getSubRegistry() {
        return TechRegistry.getSubRegistry(regId);
    }
}
