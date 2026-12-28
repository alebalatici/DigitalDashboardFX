package org.example.calculations;

/**
 * What is carried outside the vehicle and how much it increases the aerodynamic drag
 */
public enum RoofLoad {
    NONE(0),
    ROOF_BARS(0.08),
    ROOF_BOX(0.25),
    ROOF_BIKES(0.40);

    private final double addedDrag;

    RoofLoad(double addedDrag) {
        this.addedDrag = addedDrag;
    }

    public double getAddedDrag() {
        return addedDrag;
    }
}
