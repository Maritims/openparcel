package no.clueless.openparcel.core;

public class Item {
    private final int originalWidth;
    private final int originalHeight;
    private final int originalDepth;
    private final int weight;

    private Orientation currentOrientation = Orientation.defaultOrientation();

    private int x;
    private int y;
    private int z;

    public Item(int width, int height, int depth, int weight) {
        if (width <= 0 || height <= 0 || depth <= 0 || weight <= 0) {
            throw new IllegalArgumentException("width, height, depth and weight must be positive");
        }
        this.originalWidth  = width;
        this.originalHeight = height;
        this.originalDepth  = depth;
        this.weight         = weight;
    }

    public Orientation orientation() {
        return currentOrientation;
    }

    public void orientation(Orientation orientation) {
        if (orientation == null) {
            throw new IllegalArgumentException("orientation must not be null");
        }
        this.currentOrientation = orientation;
    }

    public int width() {
        return currentOrientation.map(originalWidth, originalHeight, originalDepth)[0];
    }

    public int height() {
        return currentOrientation.map(originalWidth, originalHeight, originalDepth)[1];
    }

    public int depth() {
        return currentOrientation.map(originalWidth, originalHeight, originalDepth)[2];
    }

    public int volume() {
        return width() * height() * depth();
    }

    public int weight() {
        return weight;
    }

    public int x() {
        return x;
    }

    public void x(int x) {
        this.x = x;
    }

    public int y() {
        return y;
    }

    public void y(int y) {
        this.y = y;
    }

    public int z() {
        return z;
    }

    public void z(int z) {
        this.z = z;
    }

    @Override
    public String toString() {
        return "Item{" +
                "width=" + originalWidth +
                ", height=" + originalHeight +
                ", depth=" + originalDepth +
                ", weight=" + weight +
                ", x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }
}
