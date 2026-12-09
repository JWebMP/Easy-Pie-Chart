package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.plugins.ComponentInformation;

/**
 * An {@code <div>} element (<a href="https://html.spec.whatwg.org/multipage/grouping-content.html#the-div-element">WHATWG
 * HTML, the div element</a>) that Easy Pie Chart turns into an animated pie chart of a single percentage, through
 * the jQuery {@code easyPieChart()} plugin.
 * <p>
 * The percentage is rendered as the {@code data-percent} attribute, which the plugin reads as the initial value. The
 * options are those of {@link #getOptions()}.
 *
 * @param <J> the concrete type, for fluent chaining
 * @author GedMarc
 * @see <a href="https://github.com/rendro/easy-pie-chart">Easy Pie Chart</a>
 * @since 12 Jun 2017
 */
@ComponentInformation(
        name = "Easy Pie Chart",
        description =
                "easy pie chart is a lightweight plugin to draw simple, animated pie charts for single values http://rendro.github.io/easy-pie-chart",
        url = "https://github.com/rendro/easy-pie-chart")
public class EasyPieChart<J extends EasyPieChart<J>> extends DivSimple<J> {

    /** The percentage the chart shows. */
    private double percentage;

    /** The feature that applies the jQuery plugin. */
    private EasyPieChartFeature feature;

    /** Constructs a chart that shows 0 percent. */
    public EasyPieChart() {
        this(0.0);
    }

    /**
     * Constructs a chart that shows the given percentage.
     *
     * @param percentage the percentage the chart shows, of 100 unless the {@code max} option is set
     */
    public EasyPieChart(double percentage) {
        addClass("chart");
        this.percentage = percentage;
        feature = new EasyPieChartFeature(this);
        addFeature(feature);
    }

    @Override
    public void preConfigure() {
        if (!isConfigured()) {
            addAttribute("data-percent", Double.toString(percentage));
        }
        super.preConfigure();
    }

    /**
     * Returns the percentage the chart shows.
     *
     * @return the percentage, 0 by default
     */
    public double getPercentage() {
        return percentage;
    }

    /**
     * Sets the percentage the chart shows. It is rendered as {@code data-percent} when the component is configured,
     * so it must be set before the component is rendered.
     *
     * @param percentage the percentage, of 100 unless the {@code max} option is set
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setPercentage(double percentage) {
        this.percentage = percentage;
        return (J) this;
    }

    /**
     * Returns the options of the chart.
     *
     * @return the options, never null
     */
    @Override
    public EasyPieChartOptions<?> getOptions() {
        return getFeature().getOptions();
    }

    /**
     * Returns the feature that applies the plugin to this chart.
     *
     * @return the feature, never null
     */
    public EasyPieChartFeature getFeature() {
        if (feature == null) {
            feature = new EasyPieChartFeature(this);
        }
        return feature;
    }

    /**
     * Replaces the feature that applies the plugin to this chart; the previous feature is removed from the component.
     *
     * @param feature the feature
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setFeature(EasyPieChartFeature feature) {
        getFeatures().remove(this.feature);
        this.feature = feature;
        addFeature(feature);
        return (J) this;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }
}
