package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.htmlbuilder.css.colours.ColourCSSImpl;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.easingeffects.JQEasingEffects;

/**
 * The options of Easy Pie Chart 3.x, rendered as the options object of the jQuery {@code easyPieChart()} call. An
 * option that is not set is not rendered, so the upstream default applies.
 * <p>
 * The callbacks ({@code onStart}, {@code onStep}, {@code onStop}) and the custom renderer of upstream are code, not
 * data, and are not modelled.
 *
 * @param <J> the concrete type, for fluent chaining
 * @author GedMarc
 * @see <a href="https://github.com/rendro/easy-pie-chart#options">Easy Pie Chart options</a>
 * @since 12 Jun 2017
 */
@SuppressWarnings("unchecked")
public class EasyPieChartOptions<J extends EasyPieChartOptions<J>> extends JavaScriptPart<J> {
    /** The option {@code barColor}: the colour of the circular bar (a CSS colour; upstream also allows a function of the current value, which is not modelled). */
    private ColourCSSImpl barColor;
    /** The option {@code trackColor}: the colour of the track behind the bar. */
    private ColourCSSImpl trackColor;
    /** The option {@code trackBorderColor}: the colour of the hairline along both edges of the track. */
    private ColourCSSImpl trackBorderColor;
    /** The option {@code trackBorderWidth}: the width of the track border in px. */
    private Number trackBorderWidth;
    /** The option {@code fillColor}: the colour that fills the disc inside the ring. */
    private ColourCSSImpl fillColor;
    /** The option {@code scaleColor}: the colour of the scale lines. */
    private ColourCSSImpl scaleColor;
    /** The option {@code scaleLength}: the length of the scale lines in px, which reduces the radius of the chart. */
    private Number scaleLength;
    /** The option {@code scaleCount}: the number of scale lines drawn around the chart. */
    private Number scaleCount;
    /** The option {@code lineCap}: how the end of the bar line is drawn. */
    private LineCapShap lineCap;
    /** The option {@code lineWidth}: the width of the bar line in px. */
    private Number lineWidth;
    /** The option {@code trackWidth}: the width of the track line in px. */
    private Number trackWidth;
    /** The option {@code size}: the size of the chart in px, which is always a square. */
    private Number size;
    /** The option {@code rotate}: the rotation of the whole chart in degrees. */
    private Number rotate;
    /** The option {@code arcLength}: how much of the circle the chart spans, in degrees (180 with a rotate of -90 gives a semi-circular gauge). */
    private Number arcLength;
    /** The option {@code max}: the value that corresponds to a full bar. */
    private Number max;
    /** The option {@code responsive}: whether the chart follows the size of its host element. */
    private Boolean responsive;
    /** The option {@code canvasClass}: the CSS class applied to the generated canvas element. */
    private String canvasClass;
    /** The option {@code easing}: the name of the jQuery easing used to animate the bar. */
    private JQEasingEffects easing;
    /** The option {@code animate}: the duration of the bar growing, or whether it is animated at all. */
    private EasyPieChartAnimations<?> animate;

    /** Constructs options that leave every setting to the upstream default. */
    public EasyPieChartOptions() {
        // Nothing needed
    }

    /**
     * Returns the colour of the circular bar (a CSS colour; upstream also allows a function of the current value, which is not modelled).
     *
     * @return the CSS colour, null for the upstream default {@code #ef1e25}
     */
    public ColourCSSImpl getBarColor() {
        return barColor;
    }

    /**
     * Sets the colour of the circular bar (a CSS colour; upstream also allows a function of the current value, which is not modelled).
     *
     * @param barColor the CSS colour
     * @return this
     */
    public J setBarColor(ColourCSSImpl barColor) {
        this.barColor = barColor;
        return (J) this;
    }

    /**
     * Returns the colour of the track behind the bar.
     *
     * @return the CSS colour, null for the upstream default {@code #f9f9f9}
     */
    public ColourCSSImpl getTrackColor() {
        return trackColor;
    }

    /**
     * Sets the colour of the track behind the bar.
     *
     * @param trackColor the CSS colour
     * @return this
     */
    public J setTrackColor(ColourCSSImpl trackColor) {
        this.trackColor = trackColor;
        return (J) this;
    }

    /**
     * Returns the colour of the hairline along both edges of the track.
     *
     * @return the CSS colour, null for none
     */
    public ColourCSSImpl getTrackBorderColor() {
        return trackBorderColor;
    }

    /**
     * Sets the colour of the hairline along both edges of the track.
     *
     * @param trackBorderColor the CSS colour
     * @return this
     */
    public J setTrackBorderColor(ColourCSSImpl trackBorderColor) {
        this.trackBorderColor = trackBorderColor;
        return (J) this;
    }

    /**
     * Returns the width of the track border in px.
     *
     * @return the width in px, null for the upstream default of 1
     */
    public Number getTrackBorderWidth() {
        return trackBorderWidth;
    }

    /**
     * Sets the width of the track border in px.
     *
     * @param trackBorderWidth the width in px
     * @return this
     */
    public J setTrackBorderWidth(Number trackBorderWidth) {
        this.trackBorderWidth = trackBorderWidth;
        return (J) this;
    }

    /**
     * Returns the colour that fills the disc inside the ring.
     *
     * @return the CSS colour, null to leave the disc clear
     */
    public ColourCSSImpl getFillColor() {
        return fillColor;
    }

    /**
     * Sets the colour that fills the disc inside the ring.
     *
     * @param fillColor the CSS colour
     * @return this
     */
    public J setFillColor(ColourCSSImpl fillColor) {
        this.fillColor = fillColor;
        return (J) this;
    }

    /**
     * Returns the colour of the scale lines.
     *
     * @return the CSS colour, null for the upstream default {@code #dfe0e0}
     */
    public ColourCSSImpl getScaleColor() {
        return scaleColor;
    }

    /**
     * Sets the colour of the scale lines.
     *
     * @param scaleColor the CSS colour
     * @return this
     */
    public J setScaleColor(ColourCSSImpl scaleColor) {
        this.scaleColor = scaleColor;
        return (J) this;
    }

    /**
     * Returns the length of the scale lines in px, which reduces the radius of the chart.
     *
     * @return the length in px, null for the upstream default of 5
     */
    public Number getScaleLength() {
        return scaleLength;
    }

    /**
     * Sets the length of the scale lines in px, which reduces the radius of the chart.
     *
     * @param scaleLength the length in px
     * @return this
     */
    public J setScaleLength(Number scaleLength) {
        this.scaleLength = scaleLength;
        return (J) this;
    }

    /**
     * Returns the number of scale lines drawn around the chart.
     *
     * @return the number of lines, null for the upstream default of 24
     */
    public Number getScaleCount() {
        return scaleCount;
    }

    /**
     * Sets the number of scale lines drawn around the chart.
     *
     * @param scaleCount the number of lines
     * @return this
     */
    public J setScaleCount(Number scaleCount) {
        this.scaleCount = scaleCount;
        return (J) this;
    }

    /**
     * Returns how the end of the bar line is drawn.
     *
     * @return the line cap, null for the upstream default {@code round}
     */
    public LineCapShap getLineCap() {
        return lineCap;
    }

    /**
     * Sets how the end of the bar line is drawn.
     *
     * @param lineCap the line cap
     * @return this
     */
    public J setLineCap(LineCapShap lineCap) {
        this.lineCap = lineCap;
        return (J) this;
    }

    /**
     * Returns the width of the bar line in px.
     *
     * @return the width in px, null for the upstream default of 3
     */
    public Number getLineWidth() {
        return lineWidth;
    }

    /**
     * Sets the width of the bar line in px.
     *
     * @param lineWidth the width in px
     * @return this
     */
    public J setLineWidth(Number lineWidth) {
        this.lineWidth = lineWidth;
        return (J) this;
    }

    /**
     * Returns the width of the track line in px.
     *
     * @return the width in px, null to follow {@code lineWidth}
     */
    public Number getTrackWidth() {
        return trackWidth;
    }

    /**
     * Sets the width of the track line in px.
     *
     * @param trackWidth the width in px
     * @return this
     */
    public J setTrackWidth(Number trackWidth) {
        this.trackWidth = trackWidth;
        return (J) this;
    }

    /**
     * Returns the size of the chart in px, which is always a square.
     *
     * @return the size in px, null for the upstream default of 110
     */
    public Number getSize() {
        return size;
    }

    /**
     * Sets the size of the chart in px, which is always a square.
     *
     * @param size the size in px
     * @return this
     */
    public J setSize(Number size) {
        this.size = size;
        return (J) this;
    }

    /**
     * Returns the rotation of the whole chart in degrees.
     *
     * @return the rotation in degrees, null for none
     */
    public Number getRotate() {
        return rotate;
    }

    /**
     * Sets the rotation of the whole chart in degrees.
     *
     * @param rotate the rotation in degrees
     * @return this
     */
    public J setRotate(Number rotate) {
        this.rotate = rotate;
        return (J) this;
    }

    /**
     * Returns how much of the circle the chart spans, in degrees (180 with a rotate of -90 gives a semi-circular gauge).
     *
     * @return the span in degrees, null for the upstream default of 360
     */
    public Number getArcLength() {
        return arcLength;
    }

    /**
     * Sets how much of the circle the chart spans, in degrees (180 with a rotate of -90 gives a semi-circular gauge).
     *
     * @param arcLength the span in degrees
     * @return this
     */
    public J setArcLength(Number arcLength) {
        this.arcLength = arcLength;
        return (J) this;
    }

    /**
     * Returns the value that corresponds to a full bar.
     *
     * @return the value of a full bar, null for the upstream default of 100
     */
    public Number getMax() {
        return max;
    }

    /**
     * Sets the value that corresponds to a full bar.
     *
     * @param max the value of a full bar
     * @return this
     */
    public J setMax(Number max) {
        this.max = max;
        return (J) this;
    }

    /**
     * Returns whether the chart follows the size of its host element.
     *
     * @return true if the chart resizes with its host, null for the upstream default of false
     */
    public Boolean getResponsive() {
        return responsive;
    }

    /**
     * Sets whether the chart follows the size of its host element.
     *
     * @param responsive true if the chart resizes with its host
     * @return this
     */
    public J setResponsive(Boolean responsive) {
        this.responsive = responsive;
        return (J) this;
    }

    /**
     * Returns the CSS class applied to the generated canvas element.
     *
     * @return the class, null for the upstream default {@code easy-pie-chart-canvas}
     */
    public String getCanvasClass() {
        return canvasClass;
    }

    /**
     * Sets the CSS class applied to the generated canvas element.
     *
     * @param canvasClass the class
     * @return this
     */
    public J setCanvasClass(String canvasClass) {
        this.canvasClass = canvasClass;
        return (J) this;
    }

    /**
     * Returns the name of the jQuery easing used to animate the bar.
     *
     * @return the easing, null for the upstream quadratic ease-in-out
     */
    public JQEasingEffects getEasing() {
        return easing;
    }

    /**
     * Sets the name of the jQuery easing used to animate the bar.
     *
     * @param easing the easing
     * @return this
     */
    public J setEasing(JQEasingEffects easing) {
        this.easing = easing;
        return (J) this;
    }

    /**
     * Returns the animation of the bar growing, creating the default of 1000 milliseconds, enabled, when none was set.
     *
     * @return the animation, never null
     */
    public EasyPieChartAnimations<?> getAnimate() {
        if (animate == null) {
            animate = new EasyPieChartAnimations<>();
        }
        return animate;
    }

    /**
     * Sets the animation of the bar growing.
     *
     * @param animate the animation, null to leave the upstream default
     * @return this
     */
    public J setAnimate(EasyPieChartAnimations<?> animate) {
        this.animate = animate;
        return (J) this;
    }
}
