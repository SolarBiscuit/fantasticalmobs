package com.solarbiscuit.inventory.relicbag;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.item.RelicBagFilters;
import com.solarbiscuit.item.RelicBagItem;
import com.solarbiscuit.registry.ModItems;
import com.solarbiscuit.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class RelicBagMenu extends AbstractContainerMenu {
    private final SimpleContainer bag;
    private final ItemStack bagStack;
    private final int bagSlot;

    public RelicBagMenu(int id, Inventory inventory, int bagSlot) {
        super(ModMenuTypes.RELIC_BAG.get(), id);
        this.bagSlot = bagSlot;
        this.bagStack = findBag(inventory, bagSlot);
        this.bag = RelicBagItem.containerFrom(this.bagStack);
        this.bag.addListener(container -> {
            RelicBagItem.save(this.bagStack, this.bag);
            if (RelicBagItem.isCuriosSlot(this.bagSlot) && CuriosCompat.isLoaded()) {
                CuriosCompat.setStack(inventory.player, RelicBagItem.curiosIdentifier(this.bagSlot), this.bagStack);
            }
        });

        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(this.bag, col + row * 9, 8 + col * 18, 18 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return RelicBagFilters.allowed(stack);
                    }
                });
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 67 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 125));
        }
    }

    public static RelicBagMenu fromBuffer(int id, Inventory inventory, FriendlyByteBuf buf) {
        return new RelicBagMenu(id, inventory, buf.readVarInt());
    }

    private static ItemStack findBag(Inventory inventory, int slot) {
        if (RelicBagItem.isCuriosSlot(slot) && CuriosCompat.isLoaded()) {
            ItemStack curios = CuriosCompat.getStack(inventory.player, RelicBagItem.curiosIdentifier(slot));
            if (curios.is(ModItems.RELIC_BAG.get())) {
                return curios;
            }
        }
        if (slot >= 0 && slot < inventory.getContainerSize()) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(ModItems.RELIC_BAG.get())) {
                return stack;
            }
        }
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(ModItems.RELIC_BAG.get())) {
                return stack;
            }
        }
        return new ItemStack(ModItems.RELIC_BAG.get());
    }

    @Override
    public boolean stillValid(Player player) {
        return this.bagStack.is(ModItems.RELIC_BAG.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < RelicBagItem.SIZE) {
                if (!this.moveItemStackTo(stack, RelicBagItem.SIZE, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!RelicBagFilters.allowed(stack) || !this.moveItemStackTo(stack, 0, RelicBagItem.SIZE, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < this.slots.size()) {
            ItemStack hovered = this.slots.get(slotId).getItem();
            if (hovered.is(ModItems.RELIC_BAG.get())) {
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        RelicBagItem.save(this.bagStack, this.bag);
    }

    public record Provider(int slot) implements MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.translatable("container.solarsmobs.relic_bag");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new RelicBagMenu(id, inventory, this.slot);
        }
    }
}
