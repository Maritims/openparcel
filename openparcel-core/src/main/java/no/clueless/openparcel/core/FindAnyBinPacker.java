package no.clueless.openparcel.core;

import java.util.List;

public class FindAnyBinPacker implements BinPacker {
    private final List<BinPacker> packers;

    public FindAnyBinPacker(List<BinPacker> packers) {
        if (packers == null || packers.isEmpty()) {
            throw new IllegalArgumentException("packers must not be null or empty");
        }
        this.packers = packers;
    }

    public static FindAnyBinPacker createDefault() {
        return new FindAnyBinPacker(List.of(new BestFitBinPacker(), new FirstFitBinPacker()));
    }

    @Override
    public Result canFitAll(Bin bin, List<Item> items) {
        return packers.stream()
                .map(p -> p.canFitAll(bin, items))
                .filter(Result::canFitAll)
                .findFirst()
                .orElseThrow();
    }
}
