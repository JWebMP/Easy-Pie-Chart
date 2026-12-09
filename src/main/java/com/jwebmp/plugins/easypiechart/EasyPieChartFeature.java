package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.Feature;
import com.jwebmp.core.base.ComponentHierarchyBase;
import com.jwebmp.core.base.html.interfaces.GlobalFeatures;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.*;

/**
 * Applies the jQuery {@code easyPieChart()} plugin of Easy Pie Chart to its component, with the options set on this
 * feature.
 *
 * @author GedMarc
 * @see <a href="https://github.com/rendro/easy-pie-chart#jquery">Easy Pie Chart jQuery plugin</a>
 * @since 12 Jun 2017
 */
public class EasyPieChartFeature extends Feature<GlobalFeatures, EasyPieChartOptions<?>, EasyPieChartFeature> {

    private static final Pattern EASING = Pattern.compile("\"easing\"\\s*:\\s*\"([A-Za-z]+)\"");

    /** Constants of the easing enumeration that name an effect, not a function of {@code jQuery.easing}. */
    private static final Set<String> NOT_EASING_FUNCTIONS = Set.of("Unset", "slide", "fadeIn", "fadeOut");

    /**
     * Constructs a feature for the given component.
     *
     * @param component the component that becomes the pie chart
     */
    public EasyPieChartFeature(ComponentHierarchyBase component) {
        super("EasyPieChart", component);
    }

    /**
     * Returns the options of the chart.
     *
     * @return the options, created empty on first use, never null
     */
    @Override
    public EasyPieChartOptions<?> getOptions() {
        if (super.getOptions() == null) {
            super.setOptions(new EasyPieChartOptions<>());
        }
        return super.getOptions();
    }

    /**
     * Adding a feature to a component renders it once, straight away, before the caller has had the chance to set the
     * component id or any options. The script is therefore rebuilt from the current id and options every time it is
     * rendered.
     */
    @Override
    public StringBuilder renderJavascript() {
        getQueries().clear();
        setRenderAfterLoad(false);
        return super.renderJavascript();
    }

    @Override
    protected void assignFunctionsToComponent() {
        // read the id through getID() so that an id that was never set is generated rather than rendered as null
        getComponent().asBase().getID();
        addQuery(getComponent().asBase().getJQueryID() + "easyPieChart(" + withEasingFunction(getOptions().toString())
                + STRING_CLOSING_BRACKET_SEMICOLON);
    }

    /**
     * Easy Pie Chart resolves a named easing by calling {@code jQuery.easing[name]} with the legacy five argument signature,
     * but the jquery.easing 1.4.1 package that the easing plugin declares (like jQuery 4 itself) defines every easing as a
     * function of the progress fraction. Passed by name, the animation therefore computes {@code NaN} and the bar only
     * appears when the animation ends. The name is rendered as a function of elapsed time, start, change and duration, which
     * Easy Pie Chart uses as it is, that applies the named easing to the progress fraction. A name that is not a jQuery easing
     * function is left as a string, for which upstream uses its default easing.
     *
     * @param options the rendered options
     * @return the options with the easing name replaced by a function
     */
    private static String withEasingFunction(String options) {
        Matcher matcher = EASING.matcher(options);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String name = matcher.group(1);
            String replacement = NOT_EASING_FUNCTIONS.contains(name)
                    ? matcher.group()
                    : "\"easing\" : function (t, b, c, d) { return b + c * jQuery.easing[\"" + name + "\"](d ? t / d : 1); }";
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
