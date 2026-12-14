package com.example.mcarecruits.client;

import com.example.mcarecruits.ChangeLookPayload;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Change a recruit's MCA clothes, hair style and hair colour. Each button asks the server, which
 * picks from MCA's own lists and sends the new look back, so the preview updates by itself.
 */
public class AppearanceScreen extends Screen {
    private static final int ROW_GAP = 24;

    private final AbstractRecruitEntity recruit;

    public AppearanceScreen(AbstractRecruitEntity recruit) {
        super(Component.translatable("mcarecruits.appearance.title"));
        this.recruit = recruit;
    }

    @Override
    protected void init() {
        int left = width / 2 - 10;
        int top = height / 2 - 50;

        addRow(ChangeLookPayload.CLOTHES, "mcarecruits.appearance.clothes", "mcarecruits.appearance.random", left, top);
        addRow(ChangeLookPayload.HAIR, "mcarecruits.appearance.hair", "mcarecruits.appearance.random", left, top + ROW_GAP);
        addRow(ChangeLookPayload.HAIR_COLOR, "mcarecruits.appearance.hair_color", "mcarecruits.appearance.natural", left, top + ROW_GAP * 2);

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(width / 2 - 50, top + ROW_GAP * 4, 100, 20).build());
    }

    /** [<] [ label ] [>] [Random] */
    private void addRow(int part, String labelKey, String resetKey, int x, int y) {
        addRenderableWidget(Button.builder(Component.literal("<"), b -> send(part, -1))
                .bounds(x, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(labelKey), b -> send(part, 1))
                .bounds(x + 22, y, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> send(part, 1))
                .bounds(x + 104, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(resetKey), b -> send(part, 0))
                .bounds(x + 128, y, 60, 20).build());
    }

    private void send(int part, int step) {
        PacketDistributor.sendToServer(new ChangeLookPayload(recruit.getId(), part, step));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 80, 0xFFFFFF);

        // Live preview of the recruit, turning to follow the mouse.
        int x1 = width / 2 - 120;
        int y1 = height / 2 - 65;
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x1, y1, x1 + 90, y1 + 130, 50, 0.0625F,
                mouseX, mouseY, recruit);
    }

    @Override
    public void tick() {
        if (!recruit.isAlive() || minecraft == null || minecraft.player == null
                || minecraft.player.distanceToSqr(recruit) > 16 * 16) {
            onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
