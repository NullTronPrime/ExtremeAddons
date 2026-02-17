package net.autismicannoyance.exadditions.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.autismicannoyance.exadditions.item.custom.ArcanePouchItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import java.util.Optional;

public class ArcanePouchTooltipRenderer implements ClientTooltipComponent {
    private final ArcanePouchItem.ArcanePouchTooltip tooltip;
    private static final int GRID_SIZE = 32;
    private static final int VIEW_SIZE = 160;
    private static final int PADDING = 8;

    public ArcanePouchTooltipRenderer(ArcanePouchItem.ArcanePouchTooltip tooltip) {
        this.tooltip = tooltip;
    }

    @Override
    public int getHeight() {
        return VIEW_SIZE + PADDING * 2;
    }

    @Override
    public int getWidth(Font font) {
        return VIEW_SIZE + PADDING * 2;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        int bgX = x + PADDING;
        int bgY = y + PADDING;
        int centerX = bgX + VIEW_SIZE / 2;
        int centerY = bgY + VIEW_SIZE / 2;

        graphics.fill(bgX, bgY, bgX + VIEW_SIZE, bgY + VIEW_SIZE, 0xFF0A0A1A);
        graphics.fill(bgX - 1, bgY - 1, bgX + VIEW_SIZE + 1, bgY, 0xFF4A4A6A);
        graphics.fill(bgX - 1, bgY + VIEW_SIZE, bgX + VIEW_SIZE + 1, bgY + VIEW_SIZE + 1, 0xFF4A4A6A);
        graphics.fill(bgX - 1, bgY, bgX, bgY + VIEW_SIZE, 0xFF4A4A6A);
        graphics.fill(bgX + VIEW_SIZE, bgY, bgX + VIEW_SIZE + 1, bgY + VIEW_SIZE, 0xFF4A4A6A);

        // 32x32 grid for the 17-block pouch floor (with dynamic scaling for spread).
        int cellSize = Math.max(1, VIEW_SIZE / GRID_SIZE);
        for (int i = 0; i <= GRID_SIZE; i++) {
            int gx = bgX + i * cellSize;
            int gy = bgY + i * cellSize;
            graphics.fill(gx, bgY, gx + 1, bgY + VIEW_SIZE, 0xFF151A2E);
            graphics.fill(bgX, gy, bgX + VIEW_SIZE, gy + 1, 0xFF151A2E);
        }

        ListTag entityData = PouchClientData.getEntityData(tooltip.pouchUUID());
        ListTag blockData = PouchClientData.getBlockData(tooltip.pouchUUID());
        int range = Math.max(8, PouchClientData.getViewRange(tooltip.pouchUUID()));

        renderBlocks(bgX, bgY, cellSize, range, blockData, graphics);

        // Draw center marker (diamond platform center).
        graphics.fill(centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFFFFD700);

        if (entityData.isEmpty() && blockData.isEmpty()) {
            String msg = "No data";
            int msgWidth = font.width(msg);
            graphics.drawString(font, msg, centerX - msgWidth / 2, centerY - 4, 0xFF666666, false);
            return;
        }

        for (int i = 0; i < entityData.size(); i++) {
            try {
                CompoundTag tag = entityData.getCompound(i);
                ListTag posList = tag.getList("Pos", 6);
                if (posList.size() != 3) continue;

                double entityX = posList.getDouble(0);
                double entityZ = posList.getDouble(2);
                double entityY = posList.getDouble(1);

                int screenX = toScreen(bgX, entityX, range);
                int screenY = toScreen(bgY, entityZ, range);

                if (screenX < bgX || screenX > bgX + VIEW_SIZE || screenY < bgY || screenY > bgY + VIEW_SIZE) {
                    continue;
                }

                renderEntityAtPosition(graphics, mc, tag, screenX, screenY, entityY);
            } catch (Exception ignored) {
            }
        }

        graphics.drawString(font, "R:" + range, bgX + 3, bgY + 3, 0xFFAAAAAA, false);
        graphics.drawString(font, "N", centerX - 3, bgY + 2, 0xFFAAAAAA, false);
        graphics.drawString(font, "S", centerX - 3, bgY + VIEW_SIZE - 10, 0xFFAAAAAA, false);
        graphics.drawString(font, "W", bgX + 2, centerY - 4, 0xFFAAAAAA, false);
        graphics.drawString(font, "E", bgX + VIEW_SIZE - 8, centerY - 4, 0xFFAAAAAA, false);
    }

    private void renderBlocks(int bgX, int bgY, int cellSize, int range, ListTag blockData, GuiGraphics graphics) {
        for (int i = 0; i < blockData.size(); i++) {
            CompoundTag block = blockData.getCompound(i);
            int worldX = block.getInt("X");
            int worldZ = block.getInt("Z");
            String blockId = block.getString("Block");

            int color = colorForBlock(blockId);
            int px = toScreen(bgX, worldX, range);
            int py = toScreen(bgY, worldZ, range);
            int radius = Math.max(1, cellSize / 2);
            graphics.fill(px - radius, py - radius, px + radius, py + radius, color);
        }
    }

    private int toScreen(int origin, double worldPos, int range) {
        double normalized = (worldPos + range) / (double) (range * 2);
        normalized = Math.max(0.0, Math.min(1.0, normalized));
        return origin + (int) (normalized * VIEW_SIZE);
    }

    private int colorForBlock(String blockId) {
        if ("minecraft:diamond_block".equals(blockId)) return 0xFF00FFFF;
        if ("minecraft:obsidian".equals(blockId)) return 0xFF2D1842;

        ResourceLocation id = ResourceLocation.tryParse(blockId);
        if (id == null) return 0xFF777777;

        Block block = BuiltInRegistries.BLOCK.get(id);
        if (block == null || block.defaultBlockState().isAir()) return 0x00000000;

        if (block.defaultBlockState().isSolid()) {
            return 0xFF6A6A6A;
        }
        return 0xFF55AA55;
    }

    private void renderEntityAtPosition(GuiGraphics graphics, Minecraft mc, CompoundTag tag, int screenX, int screenY, double worldY) {
        try {
            String id = tag.getString("id");
            Optional<EntityType<?>> maybeType = EntityType.byString(id);
            if (maybeType.isEmpty()) {
                graphics.fill(screenX - 2, screenY - 2, screenX + 2, screenY + 2, 0xFFFF0000);
                return;
            }

            EntityType<?> type = maybeType.get();
            Entity entity = type.create(mc.level);
            if (!(entity instanceof LivingEntity living)) {
                graphics.fill(screenX - 2, screenY - 2, screenX + 2, screenY + 2, 0xFFFF6600);
                return;
            }

            CompoundTag loadTag = tag.copy();
            loadTag.remove("Pos");
            loadTag.remove("UUID");
            loadTag.remove("UUIDLeast");
            loadTag.remove("UUIDMost");

            try {
                living.load(loadTag);
                living.tickCount = (int) (mc.level.getGameTime() % 24000);

                int size = worldY > 65 ? 18 : (worldY < 65 ? 14 : 16);

                RenderSystem.enableBlend();
                InventoryScreen.renderEntityInInventoryFollowsAngle(
                        graphics,
                        screenX,
                        screenY + size / 4,
                        size / 2,
                        0f,
                        0f,
                        living
                );
                RenderSystem.disableBlend();

                graphics.fill(screenX - 1, screenY - 1, screenX + 1, screenY + 1, 0xFF00FF00);
            } catch (Exception ex) {
                graphics.fill(screenX - 2, screenY - 2, screenX + 2, screenY + 2, 0xFFFFAA00);
            }
        } catch (Exception ex) {
            graphics.fill(screenX - 2, screenY - 2, screenX + 2, screenY + 2, 0xFFAA0000);
        }
    }
}
