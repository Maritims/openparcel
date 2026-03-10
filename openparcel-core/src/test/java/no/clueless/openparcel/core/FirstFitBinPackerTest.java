package no.clueless.openparcel.core;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstFitBinPackerTest {
    @Test
    void canFitAll() {
        var sut        = new FirstFitBinPacker();
        var binFactory = new PostenBinFactory();
        var items = List.of(
                new Item(247, 6, 178, 616), // An iPad Air
                new Item(170, 15, 135, 20) // A Blu-ray disc
                //new Item(178, 6, 247, 616) // iPad "Vertical"
                //new Item(135, 15, 170, 20)  // Blu-ray "Vertical"
        );

        var bins = binFactory.createBins();
        var canFitInBins = bins.entrySet()
                .stream()
                .filter(entry -> sut.canFitAll(entry.getValue(), items).canFitAll())
                .sorted(Comparator.comparingInt(o -> o.getValue().volume()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        assertTrue(canFitInBins.entrySet().stream().anyMatch(entry -> entry.getKey().name().equals("Brev")), () -> "The items do not fit in the Brev bin: " + canFitInBins);
    }
}