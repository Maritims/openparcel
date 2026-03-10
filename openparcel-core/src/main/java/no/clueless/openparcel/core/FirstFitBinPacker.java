package no.clueless.openparcel.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FirstFitBinPacker implements BinPacker {
    private static final Logger log = LoggerFactory.getLogger(FirstFitBinPacker.class);

    void place(Item item, int x, int y, int z) {
        if (item == null) {
            throw new IllegalArgumentException("item must not be null");
        }
        item.x(x);
        item.y(y);
        item.z(z);
        log.debug("Placed item {} at x={}, y={}, z={}", item, x, y, z);
    }

    @Override
    public Result canFitAll(Bin bin, List<Item> items) {
        if (bin == null) {
            throw new IllegalArgumentException("bin must not be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items must not be null or empty");
        }

        var currentX           = 0;
        var currentY           = 0;
        var currentZ           = 0;
        var currentShelfHeight = 0;
        var currentRowDepth    = 0;
        var canFitAll          = true;
        items = new ArrayList<>(items);
        items.sort(Comparator.comparingInt(Item::volume).reversed());

        for (var item : items) {
            log.debug("Trying to place item {}", item);
            var placed = false;

            for (var orientation : Orientation.values()) {
                item.orientation(orientation);

                var w = item.width();
                var h = item.height();
                var d = item.depth();

                // Try to fit in the current row.
                if (currentX + w <= bin.width() &&
                        currentZ + d <= bin.depth() &&
                        currentY + h <= bin.height()) {
                    place(item, currentX, currentY, currentZ);

                    currentX += w;
                    currentRowDepth    = Math.max(currentRowDepth, d);
                    currentShelfHeight = Math.max(currentShelfHeight, h);

                    placed = true;
                    break;
                }
                // Try to move to the next row.
                else if (currentZ + currentRowDepth + d <= bin.depth() &&
                        currentY + h <= bin.height()) {
                    currentX = 0; // Start at the beginning of the next row.
                    currentZ += currentRowDepth; // Move back by the depth of the previous row.

                    place(item, currentX, currentY, currentZ);

                    currentX += w; // Move to the next column.
                    currentRowDepth    = d; // Reset the depth of the current row.
                    currentShelfHeight = Math.max(currentShelfHeight, h); // Make sure the shelf height is updated.

                    placed = true;
                    break;
                }
                // Try a new shelf.
                else if (w <= bin.width() &&
                        d <= bin.depth() &&
                        currentY + currentShelfHeight + h <= bin.height()) {
                    currentX = 0; // Reset the x position.
                    currentZ = 0; // Reset the z position.
                    currentY += currentShelfHeight; // Move to the next shelf.

                    place(item, currentX, currentY, currentZ);

                    currentX += w; // Move to the next column.
                    currentShelfHeight = h; // Make sure the shelf height is updated.
                    currentRowDepth    = d; // Reset the depth of the current row.

                    placed = true;
                    break;
                }
            }

            if (!placed) {
                log.warn("Item {} could not be placed in bin {} in any orientation", item, bin);
                canFitAll = false;
                break;
            }
        }

        return new Result(canFitAll, items);
    }
}
