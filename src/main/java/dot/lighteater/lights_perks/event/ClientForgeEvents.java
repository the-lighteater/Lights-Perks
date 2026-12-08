package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.SkillActivationClientHandler;
import dot.lighteater.lights_perks.item.custom.ChargeBladeData;
import dot.lighteater.lights_perks.item.custom.ChargeBladeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(
        modid = LightsPerks.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class ClientForgeEvents {

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        SkillActivationClientHandler.render(
                event.getGuiGraphics(),
                event.getWindow().getGuiScaledWidth(),
                event.getWindow().getGuiScaledHeight()
        );
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        SkillActivationClientHandler.tick();
    }

    @SubscribeEvent
    public static void onRenderChargeBladeGui(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(
                VanillaGuiOverlay.HOTBAR.id()
        )) return;

        int vialHeight = 8;
        int vialWidth = 6;
        int spacing = 2;

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.options.hideGui) return;

        ItemStack stack = minecraft.player.getMainHandItem();

        if (!(stack.getItem() instanceof ChargeBladeItem)) return;

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        int centerX = screenWidth / 2;
        int shieldSize = 8;
        int shieldSpacing = 5;
        int warningTicks = 60;

        int vialWidthTotal =
                ChargeBladeData.vials * vialWidth
                        + spacing * (ChargeBladeData.vials - 1);

        int totalWidth = vialWidthTotal + shieldSpacing + shieldSize;
        int layoutStart = centerX - totalWidth / 2;

        int vialStart = layoutStart;
        int baseY = screenHeight - 50;
        int vialY = baseY - 2;

        GuiGraphics graphics = event.getGuiGraphics();

        graphics.fill(
                layoutStart - 3,
                baseY - 12,
                layoutStart + totalWidth + 3,
                baseY,
                0xAA101010
        );

        List<ChargeBladeData.VialState> vialStates = new ArrayList<>();

        for (int i = 0; i < ChargeBladeData.vials; i++) {
            vialStates.add(ChargeBladeData.getVialState(stack, i));
        }

        int currentChargePerVial = (int) (
                ChargeBladeData.getCharge(stack)
                        / ChargeBladeData.chargePerVial
        );

        int x = vialStart;

        for (int i = 0; i < ChargeBladeData.vials; i++) {
            int color = 0xFF555555;

            switch (vialStates.get(i)) {
                case CHARGED -> color = 0xFFFFFFFF;
                case OVERCHARGED -> color = 0xFFFFB52E;
            }

            graphics.fill(
                    x,
                    vialY - vialHeight,
                    x + vialWidth,
                    vialY,
                    color
            );

            x += vialWidth + spacing;
        }

        x = vialStart;

        for (int i = 0; i < ChargeBladeData.vials; i++) {
            int color;

            if (currentChargePerVial >= ChargeBladeData.vials) {
                color = 0xFFD10404;
            } else if (i < currentChargePerVial) {
                color = 0xFFD1BD04;
            } else {
                color = 0xFFFFFFFF;
            }

            graphics.fill(
                    x,
                    vialY - vialHeight - 1,
                    x + 1,
                    vialY,
                    color
            );

            graphics.fill(
                    x,
                    baseY - 1,
                    x + vialWidth,
                    vialY,
                    color
            );

            graphics.fill(
                    x + vialWidth - 1,
                    vialY - vialHeight - 1,
                    x + vialWidth,
                    vialY,
                    color
            );

            x += vialWidth + spacing;
        }

        int shieldX = vialStart + vialWidthTotal + shieldSpacing;

        long gameTime = minecraft.level != null
                ? minecraft.level.getGameTime()
                : 0L;

        boolean shieldCharged =
                ChargeBladeData.isShieldCharged(stack, gameTime);

        int shieldColor = 0xFF555555;
        if (shieldCharged) {
            int remainingTicks =
                    ChargeBladeData.getShieldChargeTicksRemaining(stack, gameTime);

            if (remainingTicks <= warningTicks) {
                switch ((int) (gameTime % 10)) {
                    case 0, 4 -> shieldColor = 0xFFFFF422;
                    case 1, 3 -> shieldColor = 0xFFFF7E22;
                    case 2 -> shieldColor = 0xFFFF2222;
                    default -> shieldColor = 0xFF00FF00;
                }
            } else {
                shieldColor = 0xFF00CC66;
            }
        }

        graphics.fill(
                shieldX - 2,
                vialY - shieldSize - 1,
                shieldX + shieldSize + 2,
                vialY + 1,
                0xFF222222
        );

        graphics.fill(
                shieldX,
                vialY - shieldSize,
                shieldX + shieldSize,
                vialY,
                shieldColor
        );
    }
}