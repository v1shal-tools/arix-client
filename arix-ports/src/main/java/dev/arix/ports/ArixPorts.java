package dev.arix.ports;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Arix Ports: FullBright, Crosshair and Nametag features adapted from Polyfrost's
 * PolyFullBright, PolyCrosshair and PolyNametag (GPL-3.0). Settings are read from
 * config/arix-ports.json, which the Arix Client GUI writes.
 */
public class ArixPorts implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("ArixPorts");

    @Override
    public void onInitializeClient() {
        PortConfig.forceRefresh();
        LOG.info("Arix Ports loaded");
    }
}
