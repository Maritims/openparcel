package no.clueless.openparcel.core;

public enum Orientation {
    W_H_D(0, 1, 2),
    D_H_W(2, 1, 0),
    W_D_H(0, 2, 1),
    D_W_H(2, 0, 1),
    H_W_D(1, 0, 2),
    H_D_W(1, 2, 0);

    private final int xIdx, yIdx, zIdx;

    Orientation(int xIdx, int yIdx, int zIdx) {
        if (xIdx < 0 || xIdx > 2 || yIdx < 0 || yIdx > 2 || zIdx < 0 || zIdx > 2) {
            throw new IllegalArgumentException("xIdx, yIdx and zIdx must be between 0 and 2");
        }
        this.xIdx = xIdx;
        this.yIdx = yIdx;
        this.zIdx = zIdx;
    }

    public static Orientation defaultOrientation() {
        return Orientation.W_H_D;
    }

    public int[] map(int weight, int height, int depth) {
        var original = new int[] { weight, height, depth };
        return new int[] {
                original[xIdx],
                original[yIdx],
                original[zIdx]
        };
    }
}
