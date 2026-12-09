package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.Feature;
import com.jwebmp.core.base.ComponentHierarchyBase;
import com.jwebmp.core.base.html.interfaces.GlobalFeatures;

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
        addQuery(getComponent().asBase().getJQueryID() + "easyPieChart(" + getOptions()
                + STRING_CLOSING_BRACKET_SEMICOLON);
    }
}
