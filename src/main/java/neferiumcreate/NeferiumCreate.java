package neferiumcreate;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class NeferiumCreate implements ModInitializer {
    @Override
    public void onInitialize() {
        NeferiumFurnace.register();
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("neferium_create", "neferium_sheet"));
        Item sheet = Registry.register(BuiltInRegistries.ITEM, key,
            new Item(new Item.Properties().setId(key).fireResistant()));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(e -> e.accept(sheet));
    }
}
