package legacybridge.v1122.mezz.jei.api.gui;

/** Counts from 0 to its maximum (or down) over and over, for animated drawables. */
public interface ITickTimer {
    int getValue();
    int getMaxValue();
}
