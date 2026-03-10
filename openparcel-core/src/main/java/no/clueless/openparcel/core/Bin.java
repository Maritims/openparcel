package no.clueless.openparcel.core;

public record Bin(int width, int height, int depth, int maxWeight) {
    public Bin {
        if (width <= 0 || height <= 0 || depth <= 0 || maxWeight <= 0) {
            throw new IllegalArgumentException("width, height and depth must be positive");
        }
    }

    public int volume() {
        return width * height * depth;
    }

    public static Bin createEuroPallet() {
        return new Bin(1200, 144, 800, 800_000);
    }
}
