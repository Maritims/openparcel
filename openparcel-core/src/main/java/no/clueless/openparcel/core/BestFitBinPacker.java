package no.clueless.openparcel.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BestFitBinPacker implements BinPacker {
    private static final Logger log = LoggerFactory.getLogger(BestFitBinPacker.class);

    private enum PlacementType {CURRENT_ROW, NEXT_ROW, NEW_SHELF}

    /**
     * Attempts to pack all items into a single bin using a Best-Fit Shelf algorithm.
     * Prioritises orientations that maximize remaining width to facilitate better
     * packing density in constrained bins like "Brev".
     */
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

        // 1. Sort by height descending (Tallest items define the shelf height first)
        List<Item> sortedItems = new ArrayList<>(items);
        sortedItems.sort(Comparator.comparingInt(Item::height).reversed());

        for (var item : sortedItems) {
            log.debug("Finding best placement for item: {}", item);

            Orientation   bestOrientation   = null;
            PlacementType bestType          = null;
            int           maxRemainingWidth = -1;

            // 2. Evaluate all 6 orientations against all 3 placement strategies
            for (var orientation : Orientation.values()) {
                item.orientation(orientation);

                var w = item.width();
                var h = item.height();
                var d = item.depth();

                // Physical constraint check: Does it fit in the bin at all?
                if (h > bin.height() || w > bin.width() || d > bin.depth()) {
                    continue;
                }

                // Strategy A: Current Row
                // We want the orientation that leaves the MOST width for later items.
                if (currentX + w <= bin.width() &&
                        currentZ + d <= bin.depth() &&
                        currentY + h <= bin.height()) {
                    var remainingWidth = bin.width() - (currentX + w);

                    if (remainingWidth > maxRemainingWidth) {
                        maxRemainingWidth = remainingWidth;
                        bestOrientation   = orientation;
                        bestType          = PlacementType.CURRENT_ROW;
                    }
                }

                // Strategy B: Next Row (New Z)
                // Only considered if Strategy A failed to find an orientation.
                if (bestOrientation == null &&
                        currentZ + currentRowDepth + d <= bin.depth() &&
                        currentY + h <= bin.height() && w <= bin.width()) {
                    bestOrientation = orientation;
                    bestType        = PlacementType.NEXT_ROW;
                }

                // Strategy C: New Shelf (New Y)
                // Only considered if Strategy A and B failed.
                if (bestOrientation == null &&
                        currentY + currentShelfHeight + h <= bin.height() &&
                        w <= bin.width() && d <= bin.depth()) {
                    bestOrientation = orientation;
                    bestType        = PlacementType.NEW_SHELF;
                }
            }

            // 3. If no placement was found in any orientation
            if (bestOrientation == null) {
                log.warn("Item {} cannot fit in bin {} in any orientation", item, bin);
                return new Result(false, sortedItems);
            }

            // 4. Apply the winner and update the cursors
            item.orientation(bestOrientation);

            switch (bestType) {
                case CURRENT_ROW -> {
                    place(item, currentX, currentY, currentZ);
                    currentX += item.width();
                    currentRowDepth    = Math.max(currentRowDepth, item.depth());
                    currentShelfHeight = Math.max(currentShelfHeight, item.height());
                }
                case NEXT_ROW -> {
                    currentX = 0;
                    currentZ += currentRowDepth;
                    place(item, currentX, currentY, currentZ);
                    currentX += item.width();
                    currentRowDepth    = item.depth();
                    currentShelfHeight = Math.max(currentShelfHeight, item.height());
                }
                case NEW_SHELF -> {
                    currentX = 0;
                    currentZ = 0;
                    currentY += currentShelfHeight;
                    place(item, currentX, currentY, currentZ);
                    currentX += item.width();
                    currentShelfHeight = item.height();
                    currentRowDepth    = item.depth();
                }
            }
        }
        return new Result(true, sortedItems);
    }

    private void place(Item item, int x, int y, int z) {
        item.x(x);
        item.y(y);
        item.z(z);
        log.debug("Placed item {} at [x={}, y={}, z={}] with orientation {}",
                item, x, y, z, item.orientation());
    }
}