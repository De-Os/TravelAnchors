package com.deos.travel_anchors;

import com.deos.travel_anchors.network.Networking;
import com.deos.travel_anchors.tabs.ModTab;
import net.minecraft.resources.Identifier;
import org.moddingx.libx.mod.ModXRegistration;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nonnull;

@Mod(TravelAnchors.MODID)
public final class TravelAnchors extends ModXRegistration
{
    public static final String MODID = "travelanchors";

    private static TravelAnchors instance;
    private static Networking network;
    private static ModTab tab;

    public TravelAnchors(IEventBus modEventBus)
    {
        instance = this;
        network = new Networking();
        tab = new ModTab(this);
        NeoForge.EVENT_BUS.register(EventListener.class);
        modEventBus.addListener(Networking::registerPackets);
    }

    @Nonnull
    public static Networking getNetwork() {
        return network;
    }

    @Nonnull
    public static TravelAnchors getInstance() {
        return instance;
    }

    public static Identifier location(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    @Override
    protected void setup(FMLCommonSetupEvent event) {
    }

    @Override
    protected void clientSetup(FMLClientSetupEvent event) {

    }
}