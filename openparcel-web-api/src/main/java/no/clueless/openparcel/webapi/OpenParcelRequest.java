package no.clueless.openparcel.webapi;

import no.clueless.openparcel.core.Bin;
import no.clueless.openparcel.core.BinId;
import no.clueless.openparcel.core.Item;

import java.util.List;
import java.util.Map;

public record OpenParcelRequest(Map<BinId, Bin> bins, List<Item> items) {
    public OpenParcelRequest {
        if (bins == null || bins.isEmpty()) {
            throw new IllegalArgumentException("bins must not be null or empty");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items must not be null or empty");
        }
    }
}
