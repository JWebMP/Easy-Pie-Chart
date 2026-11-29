package com.jwebmp.plugins.easypiechart;

/**
 * @author GedMarc
 * @since 12 Jun 2017
 */
public enum LineCapShap {
    Butt,
    Round,
    Shape;
    /**
     * Any sub data
     */
    private String data;

    /**
     * A new LineCapShap
     */
    LineCapShap() {}

    /**
     * Returns the name or the data contained within
     *
     * @return
     */
    @Override
    public String toString() {
        if (data != null && !data.isEmpty()) {
            return data;
        } else {
            return name().toLowerCase();
        }
    }
}
