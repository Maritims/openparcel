package no.clueless.openparcel.core;

import java.util.List;

public interface BinPacker {
    Result canFitAll(Bin bin, List<Item> items);

    record Result(boolean canFitAll, List<Item> items) {
        public Result {
            if (items == null || items.isEmpty()) {
                throw new IllegalArgumentException("items must not be null or empty");
            }
        }
    }
}
