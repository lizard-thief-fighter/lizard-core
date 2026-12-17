package lizard_core.client.options.entry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public class ResetButton extends Button {
    private static final Component ICON = Component.literal("\u21BA");

    public ResetButton(OnPress onPress) {
        super(0, 0, 20, 20, Component.empty(), onPress, DEFAULT_NARRATION);
        setTooltip(Tooltip.create(Component.translatable("lizard_core.options.reset")));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        int color = !active ? 0xA0A0A0 : isHoveredOrFocused() ? 0xFFFFA0 : 0xFFFFFF;
        graphics.drawCenteredString(Minecraft.getInstance().font, ICON, getX() + width / 2, getY() + (height - 8) / 2, color);
    }
}
