package dot.lighteater.lights_perks.menu.artian;

import com.ibm.icu.impl.Pair;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ArtianStationScreen extends AbstractContainerScreen<ArtianStationMenu> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
            "minecraft",
            "textures/gui/container/shulker_box.png"
    );

    public ArtianStationScreen(
            ArtianStationMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);

        this.imageWidth = menu.screenWidth;
        this.imageHeight = menu.screenHeight;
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

        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF040404);
        graphics.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, 0xFF080808);

        renderArtianInventory(graphics, x, y);

        renderPlayerInventory(graphics, x, y);
    }

    private void renderArtianInventory(GuiGraphics graphics, int x, int y) {
        for (Pair<Integer, Integer> coords : menu.slotCoords) {
            renderSlots(graphics, x + coords.first, y + coords.second);
        }
    }

    private void renderPlayerInventory(GuiGraphics graphics, int x, int y) {
        // Player inventory.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                renderSlots(graphics, x + 7 + col * 18, y + 144 + row * 18);
            }
        }

        // Player hotbar.
        for (int col = 0; col < 9; col++) {
            renderSlots(graphics, x + 7 + col * 18, y + 202);
        }
    }

    private void renderSlots(GuiGraphics graphics, int x, int y) {
        x -= 1;
        y -= 1;

        graphics.fill(x, y, x + 18, y + 18, 0xFF181818);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF282828);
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
                132,
                0x404040,
                false
        );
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