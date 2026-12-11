![Panelworks banner](assets/Background.png)

## Draw a panel

`GuiRenderer` draws at the coordinates you provide. In an `AbstractContainerScreen`, draw the window and its background elements from `renderBg`:

```java
import com.encdata.panelworks.client.gui.GuiRenderer;
import com.encdata.panelworks.client.gui.GuiTheme;
import net.minecraft.client.gui.GuiGraphics;

@Override
protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
    GuiTheme theme = GuiTheme.MINECRAFT;

    GuiRenderer.renderWindow(graphics, leftPos, topPos, imageWidth, imageHeight, theme);
    GuiRenderer.renderMachinePanel(graphics, leftPos + 7, topPos + 19, imageWidth - 14, 60, theme);
    GuiRenderer.renderSlot(graphics, leftPos + 20, topPos + 35, theme);
    GuiRenderer.renderProgressBar(graphics, leftPos + 55, topPos + 42, progress, capacity, theme);
}
```

`leftPos` and `topPos` mark the top-left. Values use GUI pixels. Panelworks draws backgrounds. Your screen handles layout, slots, text, and input.

## Drawing methods

- `renderWindow` draws the outer window
- `renderMachinePanel` draws a panel. `GuiTheme.BRASS` adds grain
- `renderSlot` draws an 18 × 18 slot
- `renderSlotAccent` draws a slot with a colored center
- `renderButton` draws a button background. The screen handles text and clicks
- `renderPlayerInventorySlots` draws the standard inventory grid at fixed offsets from `x` and `y`
- `renderProgressBar` fills by `progress / capacity`. Zero or negative capacity draws it empty

Start with the Minecraft theme and override only the colors you need:

```java
GuiTheme theme = GuiTheme.builder()
        .windowFace(0xFF39251A)
        .panelFace(0xFF4B3020)
        .text(0xFFFFE2A3)
        .build();
```

Use `GuiTheme.builder(GuiTheme.BRASS)` to customize the brass theme instead.
