package com.encdata.panelworks.client.gui.ore;

import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class OreDropdown extends OreButton {
    private List<Component> choices;
    private final IntConsumer onSelect;
    private int[] choiceTextColors;
    private int selected;

    public OreDropdown(int x, int y, int width, int height, List<Component> choices,
                       int selected, IntConsumer onSelect) {
        super(x, y, width, height, Component.empty(), OreUiPalette.GENERAL, button -> {});
        this.choices = List.copyOf(choices);
        this.onSelect = Objects.requireNonNull(onSelect);
        choiceTextColors = new int[choices.size()];
        Arrays.fill(choiceTextColors, OreUiRenderer.TEXT);
        setSelectedIndex(selected);
        setStyle(Style.MENU);
    }

    public int selectedIndex() { return selected; }
    public Component selectedChoice() { return choices.get(selected); }
    public int choiceTextColor(int index) { return choiceTextColors[index]; }

    public void setChoiceTextColor(int index, int color) {
        choiceTextColors[index] = color;
        if (selected == index) setTextColor(color);
    }

    public void setChoices(List<Component> choices) {
        this.choices = List.copyOf(choices);
        int[] updatedColors = new int[choices.size()];
        Arrays.fill(updatedColors, OreUiRenderer.TEXT);
        System.arraycopy(choiceTextColors, 0, updatedColors, 0,
                Math.min(choiceTextColors.length, updatedColors.length));
        choiceTextColors = updatedColors;
        setSelectedIndex(Math.min(selected, Math.max(0, choices.size() - 1)));
    }

    public void setSelectedIndex(int selected) {
        if (choices.isEmpty()) {
            this.selected = 0;
            setMessage(Component.empty());
            return;
        }
        this.selected = Math.clamp(selected, 0, choices.size() - 1);
        setMessage(choices.get(this.selected));
        setTextColor(choiceTextColors[this.selected]);
    }

    @Override
    public void onPress() {
        if (choices.isEmpty()) return;
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new OreDropdownScreen(minecraft.screen, getX(), getY(), width,
                height, choices, selected, this::choiceTextColor, index -> {
                    setSelectedIndex(index);
                    onSelect.accept(index);
                }));
    }
}
