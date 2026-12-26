package neferiumcreate;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FurnaceEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    private static final long MB = FluidConstants.BUCKET / 1000;
    private static final long COST = 100 * MB;          // 100 mB per item
    private static final int TIME = 200;                // 10 seconds per item
    private static final TagKey<Item> INGOTS =
        TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots"));

    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private int progress;

    public final SingleVariantStorage<FluidVariant> lava = new SingleVariantStorage<>() {
        @Override protected FluidVariant getBlankVariant() { return FluidVariant.blank(); }
        @Override protected long getCapacity(FluidVariant v) { return 8 * FluidConstants.BUCKET; }
        @Override protected boolean canInsert(FluidVariant v) { return v.isOf(Fluids.LAVA); }
        @Override protected boolean canExtract(FluidVariant v) { return false; }
        @Override protected void onFinalCommit() { setChanged(); }
    };

    private final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? (int) (lava.amount / MB) : progress; }
        @Override public void set(int i, int value) {}
        @Override public int getCount() { return 2; }
    };

    public FurnaceEntity(BlockPos pos, BlockState state) { super(NeferiumFurnace.ENTITY, pos, state); }

    // Ingots are copied; everything with a smelting recipe gives double the result.
    private ItemStack resultFor(ServerLevel level, ItemStack in) {
        if (in.isEmpty()) return ItemStack.EMPTY;
        if (in.is(INGOTS)) return in.copyWithCount(2);
        SingleRecipeInput input = new SingleRecipeInput(in);
        return level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
            .map(r -> {
                ItemStack out = r.value().assemble(input, level.registryAccess());
                return out.copyWithCount(out.getCount() * 2);
            }).orElse(ItemStack.EMPTY);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FurnaceEntity be) {
        ItemStack result = be.resultFor((ServerLevel) level, be.items.get(0));
        ItemStack out = be.items.get(1);
        boolean fits = !result.isEmpty() && (out.isEmpty() || (ItemStack.isSameItemSameComponents(out, result)
            && out.getCount() + result.getCount() <= out.getMaxStackSize()));
        if (!fits || be.lava.amount < COST) {
            be.progress = 0;
            return;
        }
        if (++be.progress < TIME) return;
        be.progress = 0;
        be.lava.amount -= COST;
        if (be.lava.amount == 0) be.lava.variant = FluidVariant.blank();
        if (out.isEmpty()) be.items.set(1, result);
        else out.grow(result.getCount());
        be.items.get(0).shrink(1);
        be.setChanged();
    }

    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putLong("lava", lava.amount);
    }

    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        lava.amount = input.getLongOr("lava", 0L);
        lava.variant = lava.amount > 0 ? FluidVariant.of(Fluids.LAVA) : FluidVariant.blank();
    }

    @Override public Component getDisplayName() { return Component.literal("Neferium Furnace"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new FurnaceMenu(id, inv, this, data);
    }

    @Override public int getContainerSize() { return 2; }
    @Override public boolean isEmpty() { return items.get(0).isEmpty() && items.get(1).isEmpty(); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int n) {
        ItemStack s = ContainerHelper.removeItem(items, slot, n);
        setChanged();
        return s;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack s) { items.set(slot, s); setChanged(); }
    @Override public boolean stillValid(Player p) {
        return !isRemoved() && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
            worldPosition.getZ() + 0.5) <= 64;
    }
    @Override public void clearContent() { items.clear(); }
    @Override public boolean canPlaceItem(int slot, ItemStack s) { return slot == 0; }
    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.DOWN ? new int[]{1} : new int[]{0}; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack s, Direction d) { return slot == 0; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack s, Direction d) { return slot == 1; }
}
