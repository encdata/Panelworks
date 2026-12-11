package com.encdata.panelworks.client.gui.ore;

import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;

record OreCuriosSnapshot(boolean available, int equippedCount, int cosmeticCount,
                         Consumer<LivingEntity> installer) {
    static final OreCuriosSnapshot EMPTY = new OreCuriosSnapshot(false, 0, 0, entity -> {});
}
