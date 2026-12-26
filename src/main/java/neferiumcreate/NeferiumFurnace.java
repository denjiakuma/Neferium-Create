package neferiumcreate;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class NeferiumFurnace {
    public static Block BLOCK;
    public static BlockEntityType<FurnaceEntity> ENTITY;
    public static MenuType<FurnaceMenu> MENU;

    public static void register() {
        Identifier id = Identifier.fromNamespaceAndPath("neferium_create", "neferium_furnace");
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        BLOCK = Registry.register(BuiltInRegistries.BLOCK, blockKey,
            new FurnaceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).setId(blockKey)));
        Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
            new BlockItem(BLOCK, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id,
            FabricBlockEntityTypeBuilder.create(FurnaceEntity::new, BLOCK).build());
        MENU = Registry.register(BuiltInRegistries.MENU, id, new MenuType<>(FurnaceMenu::new, FeatureFlags.VANILLA_SET));
        // Pipes connect to the top only.
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> side == Direction.UP ? be.lava : null, ENTITY);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> e.accept(item));
    }
}
