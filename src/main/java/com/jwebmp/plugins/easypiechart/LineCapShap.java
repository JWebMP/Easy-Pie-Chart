package com.jwebmp.plugins.easypiechart;

/**
 * How the end of the bar line is drawn, the {@code lineCap} option of Easy Pie Chart.
 * <p>
 * Upstream accepts {@code butt}, {@code round} and {@code square}, which are the canvas line caps.
 *
 * @author GedMarc
 * @see <a href="https://github.com/rendro/easy-pie-chart#options">Easy Pie Chart options</a>
 * @since 12 Jun 2017
 */
public enum LineCapShap {
    /** The line ends exactly at the end point. */
    Butt("butt"),
    /** The line ends in a half circle. */
    Round("round"),
    /** The line ends in a half square. */
    Square("square"),
    /**
     * Legacy name of {@link #Square}; it rendered the unsupported value {@code shape}.
     *
     * @deprecated use {@link #Square}
     */
    @Deprecated
    Shape("square");

    /** The value rendered into the options. */
    private final String value;

    LineCapShap(String value) {
        this.value = value;
    }

    /**
     * Returns the upstream value of the line cap.
     *
     * @return {@code butt}, {@code round} or {@code square}
     */
    @Override
    public String toString() {
        return value;
    }
}
