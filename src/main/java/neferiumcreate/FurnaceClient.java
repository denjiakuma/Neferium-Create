package neferiumcreate;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class FurnaceClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(NeferiumFurnace.MENU, Screen::new);
    }

    static class Screen extends AbstractContainerScreen<FurnaceMenu> {
        Screen(FurnaceMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

        @Override
        protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
            int x = leftPos, y = topPos;
            g.fill(x, y, x + imageWidth, y + imageHeight, 0xFFE8BC3E);
            g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC9B6DD);
            for (Slot s : menu.slots) {
                g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF3A155A);
                g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF8B7A9E);
            }
            g.fill(x + 67, y + 41, x + 97, y + 45, 0xFF3A155A);
            g.fill(x + 67, y + 41, x + 67 + menu.data.get(1) * 30 / 200, y + 45, 0xFF9A3CE0);
            // lava gauge, 8000 mB
            int lava = menu.data.get(0);
            g.fill(x + 147, y + 16, x + 163, y + 68, 0xFF3A155A);
            g.fill(x + 148, y + 67 - lava * 50 / 8000, x + 162, y + 67, 0xFFF26A10);
            String text = lava >= 1000 ? String.format("%.1f B", lava / 1000.0) : lava + " mB";
            g.drawString(font, text, x + 144 - font.width(text), y + 58, 0xFF3A155A, false);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.render(g, mouseX, mouseY, partial);
            renderTooltip(g, mouseX, mouseY);
        }
    }
}
