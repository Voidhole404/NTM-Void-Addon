package ua.voidhole;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;

public class GUIGlyphidHive extends GuiContainer {
    private final TileEntityMachineGlyphidHive hive;
    private GuiButton toggle;

    public GUIGlyphidHive(InventoryPlayer player, TileEntityMachineGlyphidHive hive) {
        super(new ContainerGlyphidHive(player, hive));
        this.hive = hive;
        xSize = 176;
        ySize = 169;
    }

    @Override public void initGui() {
        super.initGui();
        toggle = addButton(new GuiButton(0, guiLeft + 143, guiTop + 62, 20, 19, ""));
    }
    @Override protected void actionPerformed(GuiButton button) {
        if (button == toggle && mc.playerController != null) mc.playerController.sendEnchantPacket(inventorySlots.windowId, 0);
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        int x = toggle.x + 10, y = toggle.y + 9;
        if (hive.enabled) {
            drawRect(x-4, y-4, x-1, y+5, 0xffffcc60);
            drawRect(x+1, y-4, x+4, y+5, 0xffffcc60);
        } else {
            for (int i=0; i<8; i++) drawRect(x-3+i, y-4+i/2, x-2+i, y+5-i/2, 0xff90ff86);
        }
        if (toggle.isMouseOver()) drawHoveringText(I18n.format(hive.enabled ? "gui.glyphid_hive.off" : "gui.glyphid_hive.on"), mouseX, mouseY);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = I18n.format(hive.getDefaultName());
        fontRenderer.drawString(name, 8, 7, 0xf4e6c8);
        fontRenderer.drawString(hive.water.getFill() + " / 10000 mB", 9, 20, 0x9cdbff);
        fontRenderer.drawString(hive.getPower() + " / 50000 HE", 9, 35, 0xffd988);
        fontRenderer.drawString(hive.progress / 20 + " / 10 s", 9, 65, 0xe6f2ca);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xff252321);
        drawRect(guiLeft + 4, guiTop + 4, guiLeft + 172, guiTop + 82, 0xff37312c);
        bar(9, 30, 124, hive.water.getFill(), TileEntityMachineGlyphidHive.WATER_CAPACITY, 0xff287da7);
        bar(9, 45, 124, (int) hive.getPower(), TileEntityMachineGlyphidHive.ENERGY_CAPACITY, 0xffc69133);
        bar(9, 57, 91, hive.progress, TileEntityMachineGlyphidHive.CYCLE_TICKS, 0xff87a745);
        slot(145, 40);
        for (int row = 0; row < 4; row++) {
            int y = row == 3 ? 145 : 87 + row * 18;
            for (int col = 0; col < 9; col++) slot(8 + col * 18, y);
        }
    }
    private void slot(int x, int y) {
        drawRect(guiLeft + x - 1, guiTop + y - 1, guiLeft + x + 17, guiTop + y + 17, 0xff141312);
        drawRect(guiLeft + x, guiTop + y, guiLeft + x + 16, guiTop + y + 16, 0xff514941);
    }
    private void bar(int x, int y, int width, int value, int maximum, int color) {
        drawRect(guiLeft + x, guiTop + y, guiLeft + x + width, guiTop + y + 4, 0xff171613);
        drawRect(guiLeft + x, guiTop + y, guiLeft + x + value * width / maximum, guiTop + y + 4, color);
    }
}
