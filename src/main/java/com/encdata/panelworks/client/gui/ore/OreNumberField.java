package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.DoubleConsumer;
import java.util.regex.Pattern;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public final class OreNumberField extends OreTextField {
    private static final Pattern DECIMAL = Pattern.compile("-?(?:\\d*(?:\\.\\d*)?)?");

    public OreNumberField(Font font, int x, int y, int width, int height,
                          Component label, DoubleConsumer onChange) {
        super(font, x, y, width, height, label);
        Objects.requireNonNull(onChange);
        setFilter(value -> DECIMAL.matcher(value).matches());
        setResponder(value -> {
            if (value.isBlank() || value.equals("-") || value.equals(".")) return;
            double number = Double.parseDouble(value);
            if (Double.isFinite(number)) onChange.accept(number);
        });
    }
}
