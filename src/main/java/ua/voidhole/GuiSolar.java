package ua.voidhole;

import com.hbm.inventory.fluid.Fluids;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public final class GuiSolar extends GuiContainer {
    private final TileSolarFabricator machine;
    private GuiButton toggle, compress;

    public GuiSolar(InventoryPlayer player, TileSolarFabricator machine) {
        super(new ContainerSolar(player, machine));
        this.machine = machine;
        xSize = 204;
        ySize = 240;
    }

    private String text(String key) { return I18n.format("gui.ntmvoid.solar." + key); }

    @Override public void initGui() {
        super.initGui();
        toggle = control(0, 155);
        compress = control(1, 176);
        updateScreen();
    }

    private GuiButton control(int action, int left) {
        return addButton(new GuiButton(action, guiLeft + left, guiTop + 126, 18, 18, "") {
            @Override public void drawButton(net.minecraft.client.Minecraft client, int mx, int my, float partial) {
                if (!visible) return;
                hovered = mx >= x && mx < x + width && my >= y && my < y + height;
                drawRect(x, y, x+18, y+18, hovered && enabled ? 0xffffe7b0 : 0xff10171b);
                drawRect(x+1, y+1, x+17, y+17, hovered && enabled ? 0xff52626b : 0xff293339);
                if (action == 1) {
                    int tint = enabled ? 0xff8adbb8 : 0xff728086;
                    for (int i = 0; i < 5; i++) {
                        drawRect(x+2+i, y+4+i, x+4+i, y+14-i, tint);
                        drawRect(x+14-i, y+4+i, x+16-i, y+14-i, tint);
                    }
                } else if (machine.enabled) {
                    drawRect(x+5, y+4, x+8, y+14, 0xffffc64a);
                    drawRect(x+10, y+4, x+13, y+14, 0xffffc64a);
                } else {
                    for (int i = 0; i < 5; i++)
                        drawRect(x+6, y+4+i, x+8+2*i, y+14-i, enabled ? 0xff95e8a8 : 0xff728086);
                }
            }
        });
    }

    @Override public void updateScreen() {
        super.updateScreen();
        if (compress != null) compress.enabled = machine.awaitingCompression();
        if (toggle != null) toggle.enabled = !machine.ready && !(machine.compressing() && machine.compression == 0)
                && (machine.enabled || machine.progress > 0 || machine.inputsReady());
    }

    private String clock(int ticks) {
        int seconds = (ticks + 19) / 20;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (button == toggle || button == compress) mc.playerController.sendEnchantPacket(inventorySlots.windowId, button.id);
    }

    @Override public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        super.drawScreen(mx, my, partial);
        renderHoveredToolTip(mx, my);
        if (lockedSun() && isPointInRegion(170, 31, 18, 18, mx, my))
            drawHoveringText(java.util.Arrays.asList(new ItemStack(SolarCore.SUN).getDisplayName(),
                    net.minecraft.util.text.TextFormatting.YELLOW + text("lockedSun")), mx, my);
        if (compress.isMouseOver()) drawHoveringText(text("startCompression"), mx, my);
        if (toggle.isMouseOver() && toggle.enabled)
            drawHoveringText(text(machine.enabled ? "pause" : "resume"), mx, my);
        if (isPointInRegion(10, 104, 184, 10, mx, my)) drawHoveringText(text("risk"), mx, my);
        for (int i = 0; i < 3; i++) {
            if (isPointInRegion(12 + i*30, 29, 22, 31, mx, my) && machine.inventory.getStackInSlot(i).isEmpty())
                drawHoveringText(TileSolarFabricator.AMOUNTS[i] + " x " + new ItemStack(TileSolarFabricator.ingredient(i)).getDisplayName(), mx, my);
        }
        if (isPointInRegion(10, 64, 184, 40, mx, my)) drawHoveringText(text("cost"), mx, my);
    }

    private boolean lockedSun() {
        return machine.compressing() && inventorySlots.getSlot(3).getStack().isEmpty();
    }

    private void meter(int x, int y, int width, int value, int max, int color) {
        drawRect(x, y, x + width, y + 4, 0xff11171b);
        drawRect(x, y, x + (int)((long)width * value / max), y + 4, color);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(guiLeft, guiTop, 0);
        drawRect(0, 0, 204, 240, 0xff151b20);
        drawRect(1, 1, 203, 239, 0xff889397);
        drawRect(3, 3, 201, 237, 0xff384249);
        drawRect(6, 6, 198, 21, 0xff20292f);
        drawRect(6, 6, 9, 21, 0xffffbc4a);
        drawRect(7, 63, 197, 124, 0xff20292f);
        drawRect(7, 148, 197, 150, 0xff253036);
        for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) {
            net.minecraft.inventory.Slot slot = inventorySlots.getSlot(i);
            int x = slot.xPos, y = slot.yPos;
            drawRect(x-1, y-1, x+17, y+17, i == 3 ? 0xffffbf56 : 0xff182025);
            drawRect(x, y, x+16, y+16, i < 4 ? 0xff56636a : 0xff879195);
        }
        int ticks = machine.ready ? TileSolarFabricator.TICKS : machine.progress;
        meter(101, 38, 57, ticks, TileSolarFabricator.TICKS, 0xffffbc4a);
        meter(11, 78, 87, machine.deuterium.getFill(), TileSolarFabricator.GAS, 0xff000000 | Fluids.DEUTERIUM.getColor());
        meter(106, 78, 87, machine.tritium.getFill(), TileSolarFabricator.GAS, 0xff000000 | Fluids.TRITIUM.getColor());
        meter(11, 96, 182, (int)machine.getPower(), TileSolarFabricator.ENERGY, 0xff53caff);
        meter(109, 106, 84, machine.instability, TileSolarFabricator.FAILURE, machine.sparking() ? 0xffff162c : 0xffed2436);
        meter(109, 117, 84, machine.ready ? TileSolarFabricator.COMPRESSION : machine.compression,
                TileSolarFabricator.COMPRESSION, 0xff8adbb8);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mx, int my) {
        if (lockedSun()) {
            itemRender.renderItemAndEffectIntoGUI(new ItemStack(SolarCore.SUN), 171, 32);
            GlStateManager.disableLighting();
        }
        fontRenderer.drawString(I18n.format(machine.getDefaultName()), 13, 10, 0xffda88);
        for (int i=0; i<3; i++) {
            int x = 15 + i * 30;
            if (machine.inventory.getStackInSlot(i).isEmpty()) {
                itemRender.renderItemAndEffectIntoGUI(new ItemStack(TileSolarFabricator.ingredient(i)), x, 32);
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                drawRect(x, 32, x+16, 48, 0x9056636a);
                GlStateManager.enableDepth();
            }
            String count = "x" + TileSolarFabricator.AMOUNTS[i];
            fontRenderer.drawString(count, x + 8 - fontRenderer.getStringWidth(count)/2, 52, 0xffdc99);
        }
        int ticks = machine.ready ? TileSolarFabricator.TICKS : machine.progress;
        String percent = ticks * 100 / TileSolarFabricator.TICKS + "%";
        fontRenderer.drawString(percent, 129 - fontRenderer.getStringWidth(percent)/2, 27, 0xffda88);
        fontRenderer.drawString(clock(TileSolarFabricator.TICKS - ticks), 118, 46, 0xf5efdc);
        fontRenderer.drawString("D2  " + machine.deuterium.getFill() + " mB", 11, 67, 0xe4eaff);
        fontRenderer.drawString("T2  " + machine.tritium.getFill() + " mB", 106, 67, 0xe4eaff);
        fontRenderer.drawString(machine.getPower() + " / 5 000 000 HE", 11, 85, 0xffda88);
        int risk = machine.instability * 100 / TileSolarFabricator.FAILURE;
        fontRenderer.drawString(text("riskName") + " " + risk + "%", 11, 104, machine.sparking() ? 0xff4354 : 0xff6875);
        int compressed = machine.ready ? 100 : machine.compression * 100 / TileSolarFabricator.COMPRESSION;
        fontRenderer.drawString(text("compression") + " " + compressed + "%", 11, 115, 0xffb3efda);
        String key = machine.ready ? "ready" : machine.awaitingCompression() ? "waiting" : !machine.enabled && machine.progress > 0 ? "paused"
                : machine.compressing() ? "compressing" : machine.running ? "running"
                : !machine.inputsReady() ? "inputs" : !machine.enabled ? "idle" : "power";
        String status = text(key);
        if (machine.compressing() && !machine.awaitingCompression()) status += " " + clock(TileSolarFabricator.COMPRESSION - machine.compression);
        fontRenderer.drawString(status, 10, 131, machine.ready ? 0xe4eaff : 0xffedce);
    }
}
