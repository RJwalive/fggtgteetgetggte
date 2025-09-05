package net.rj.client;


import net.rj.client.compat.sodium.SodiumCompat;
import net.fabricmc.api.ClientModInitializer;


public class ClientSetupEvent implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        SodiumCompat.init();

    }
}
