package no.clueless.openparcel.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public record BinPackers(BinPacker... packers) {
    private static final Logger log = LoggerFactory.getLogger(BinPackers.class);

    public BinPackers {
        if (packers == null || packers.length == 0) {
            throw new IllegalArgumentException("packers must not be null or empty");
        }
    }

    public Map<BinId, Bin> canFitBins(Map<BinId, Bin> bins, List<Item> items) {
        var resultingBins = new HashMap<BinId, Bin>();
        for(var packer : packers) {
            for(var entry : bins.entrySet()) {
                if (resultingBins.containsKey(entry.getKey())) {
                    continue;
                }

                if (packer.canFitAll(entry.getValue(), items).canFitAll()) {
                    resultingBins.put(entry.getKey(), entry.getValue());
                    continue;
                }

                log.warn("Could not fit {} in {}", items, entry.getValue());
            }
        }
        return resultingBins;
    }
}
