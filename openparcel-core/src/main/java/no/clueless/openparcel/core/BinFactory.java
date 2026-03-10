package no.clueless.openparcel.core;

import java.util.Map;

public interface BinFactory {
    Map<BinId, Bin> createBins();
}
