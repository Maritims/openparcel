package no.clueless.openparcel.core;

import java.util.HashMap;
import java.util.Map;

/**
 * A factory for creating bins representing freight products from Posten.
 */
public class PostenBinFactory implements BinFactory {
    @Override
    public Map<BinId, Bin> createBins() {
        var map = new HashMap<BinId, Bin>();
        map.put(new BinId("Brev"), new Bin(353, 20, 250, 2000));
        map.put(new BinId("Liten pakke"), new Bin(350, 120, 250, 5000));
        map.put(new BinId("Stor pakke"), new Bin(1200, 600, 600, 35000));
        //map.put(new BinId("Ekstra stor pakke"), new Bin(2400, 144, 800));
        return map;
    }
}
