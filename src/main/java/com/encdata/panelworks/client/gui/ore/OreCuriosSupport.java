package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

final class OreCuriosSupport {
    private OreCuriosSupport() {}

    static OreCuriosSnapshot capture(LivingEntity source) {
        var inventory = CuriosApi.getCuriosInventory(source);
        if (inventory.isEmpty()) return OreCuriosSnapshot.EMPTY;
        List<SlotCopy> slots = new ArrayList<>();
        int equippedCount = 0;
        int cosmeticCount = 0;
        for (Map.Entry<String, ICurioStacksHandler> entry : inventory.get().getCurios().entrySet()) {
            ICurioStacksHandler handler = entry.getValue();
            var normal = handler.getStacks();
            var cosmetic = handler.getCosmeticStacks();
            List<ItemStack> normalCopies = new ArrayList<>(normal.getSlots());
            List<ItemStack> cosmeticCopies = new ArrayList<>(normal.getSlots());
            List<Boolean> visibleItems = new ArrayList<>(normal.getSlots());
            List<Boolean> activeItems = new ArrayList<>(normal.getSlots());
            var renders = handler.getRenders();
            var active = handler.getActiveStates();
            for (int slot = 0; slot < normal.getSlots(); slot++) {
                ItemStack stack = normal.getStackInSlot(slot).copy();
                ItemStack cosmeticStack = slot < cosmetic.getSlots()
                        ? cosmetic.getStackInSlot(slot).copy() : ItemStack.EMPTY;
                normalCopies.add(stack);
                cosmeticCopies.add(cosmeticStack);
                visibleItems.add(slot < renders.size() && renders.get(slot));
                activeItems.add(slot >= active.size() || active.get(slot));
                if (!stack.isEmpty()) equippedCount++;
                if (!cosmeticStack.isEmpty()) cosmeticCount++;
            }
            slots.add(new SlotCopy(entry.getKey(), normalCopies, cosmeticCopies, visibleItems, activeItems,
                    handler.isVisible(), handler.hasCosmetic(), handler.canToggleRendering(), handler.getDropRule()));
        }
        List<SlotCopy> snapshot = List.copyOf(slots);
        int equipped = equippedCount;
        int cosmetic = cosmeticCount;
        return new OreCuriosSnapshot(true, equipped, cosmetic, target -> install(target, snapshot));
    }

    private static void install(LivingEntity target, List<SlotCopy> snapshot) {
        CuriosApi.getCuriosInventory(target).ifPresent(inventory -> {
            Map<String, ICurioStacksHandler> handlers = new LinkedHashMap<>();
            for (SlotCopy slot : snapshot) {
                CurioStacksHandler handler = new CurioStacksHandler(inventory, slot.identifier, slot.equipped.size(),
                        slot.visible, slot.hasCosmetic, slot.canToggleRendering, slot.dropRule);
                var normal = handler.getStacks();
                var cosmetic = handler.getCosmeticStacks();
                var renders = handler.getRenders();
                var active = handler.getActiveStates();
                for (int i = 0; i < slot.equipped.size(); i++) {
                    normal.setStackInSlot(i, slot.equipped.get(i).copy());
                    cosmetic.setStackInSlot(i, slot.cosmetic.get(i).copy());
                    renders.set(i, slot.render.get(i));
                    active.set(i, slot.active.get(i));
                }
                handlers.put(slot.identifier, handler);
            }
            inventory.setCurios(handlers);
        });
    }

    private record SlotCopy(String identifier, List<ItemStack> equipped, List<ItemStack> cosmetic,
                            List<Boolean> render, List<Boolean> active, boolean visible, boolean hasCosmetic,
                            boolean canToggleRendering, ICurio.DropRule dropRule) {}
}
