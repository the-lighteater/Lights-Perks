package dot.lighteater.lights_perks.menu.appraisal;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class AppraisalStationScreen extends AbstractContainerScreen<AppraisalStationMenu> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
            "minecraft",
            "textures/gui/container/shulker_box.png"
    );

    public AppraisalStationScreen(
            AppraisalStationMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);

        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        RenderSystem.setShaderTexture(0, TEXTURE);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        graphics.blit(
                TEXTURE,
                x,
                y,
                0,
                0,
                this.imageWidth,
                this.imageHeight
        );
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(
                this.font,
                this.title,
                8,
                6,
                0x404040,
                false
        );

        graphics.drawString(
                this.font,
                this.playerInventoryTitle,
                8,
                72,
                0x404040,
                false
        );

        // Current appraisal progress.
        if (menu.getCurrentSlot() < 27 && menu.getMaxProgress() > 0) {
            graphics.drawString(
                    this.font,
                    Component.literal(
                            "Appraising: " + (menu.getCurrentSlot() + 1) + "/27"
                    ),
                    95,
                    6,
                    0x404040,
                    false
            );
        }
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);

        renderTooltip(graphics, mouseX, mouseY);
    }
}