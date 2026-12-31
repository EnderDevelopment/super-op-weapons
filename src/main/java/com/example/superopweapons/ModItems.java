package com.example.superopweapons;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final ResourceKey<CreativeModeTab> SUPER_OP_WEAPONS_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(SuperOpWeaponsMod.MOD_ID, "super_op_weapons"));

    public static final Item COSMIC_THUNDER_SWORD = register("cosmic_thunder_sword",
            CosmicThunderSwordItem.createProperties());

    private ModItems() {
    }

    private static Item register(String name, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(SuperOpWeaponsMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new CosmicThunderSwordItem(properties.setId(key)));
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, SUPER_OP_WEAPONS_TAB_KEY,
                CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                        .title(Component.translatable("itemGroup.superopweapons"))
                        .icon(() -> new net.minecraft.world.item.ItemStack(COSMIC_THUNDER_SWORD))
                        .displayItems((parameters, output) -> output.accept(COSMIC_THUNDER_SWORD))
                        .build());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> output.accept(COSMIC_THUNDER_SWORD));
    }
}
