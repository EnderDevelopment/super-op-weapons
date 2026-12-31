package com.example.superopweapons;

import net.fabricmc.api.ModInitializer;

public class SuperOpWeaponsMod implements ModInitializer {
    public static final String MOD_ID = "superopweapons";

    @Override
    public void onInitialize() {
        ModItems.init();
    }
}
