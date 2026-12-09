package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

/**
 * The {@code animate} option of Easy Pie Chart: the duration of the bar growing and whether it is animated at all.
 * Animations are enabled for one second by default.
 *
 * @param <J> the concrete type, for fluent chaining
 * @author GedMarc
 * @see <a href="https://github.com/rendro/easy-pie-chart#options">Easy Pie Chart options</a>
 * @since 12 Jun 2017
 */
public class EasyPieChartAnimations<J extends EasyPieChartAnimations<J>> extends JavaScriptPart<J> {

    /** Time in milliseconds the bar takes to grow. */
    private int duration = 1000;
    /** Whether the bar growing is animated. */
    private boolean enabled = true;

    /** Constructs animations that run for 1000 milliseconds. */
    public EasyPieChartAnimations() {
        // Nothing needed
    }

    /**
     * Returns the time the bar takes to grow.
     *
     * @return the duration in milliseconds, 1000 by default
     */
    public int getDuration() {
        return duration;
    }

    /**
     * Sets the time the bar takes to grow.
     *
     * @param duration the duration in milliseconds
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDuration(int duration) {
        this.duration = duration;
        return (J) this;
    }

    /**
     * Returns whether the bar growing is animated.
     *
     * @return true if animated, which is the default
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Sets whether the bar growing is animated.
     *
     * @param enabled false to draw the bar without animation
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEnabled(boolean enabled) {
        this.enabled = enabled;
        return (J) this;
    }
}
