package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.htmlbuilder.css.colours.ColourCSSImpl;
import com.jwebmp.plugins.easingeffects.JQEasingEffects;
import org.junit.jupiter.api.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@link EasyPieChart} component through its public API: the markup it renders and the jQuery call that
 * turns it into a chart.
 */
class EasyPieChartTest {

    /** A subclass, as an application would declare one. */
    static class Home extends EasyPieChart<Home> {}

    private static final Pattern PLUGIN_CALL = Pattern.compile("\\$\\(\"#([^\"]+)\"\\)\\.easyPieChart\\((.*)\\);", Pattern.DOTALL);

    private static String options(EasyPieChart<?> chart) {
        Matcher call = PLUGIN_CALL.matcher(chart.renderJavascript());
        assertTrue(call.find(), "no easyPieChart() call rendered");
        return call.group(2).trim();
    }

    @Test
    void rendersADivWithTheChartClassAndThePercentage() {
        String html = new EasyPieChart<>(65.5).toString(true);

        assertTrue(html.startsWith("<div"), html);
        assertTrue(html.contains("class=\"chart\""), html);
        assertTrue(html.contains("data-percent=\"65.5\""), html);
    }

    @Test
    void aChartWithoutAPercentageShowsZero() {
        EasyPieChart<?> chart = new EasyPieChart<>();

        assertEquals(0.0, chart.getPercentage());
        assertTrue(chart.toString(true).contains("data-percent=\"0.0\""));
    }

    @Test
    void thePercentageSetBeforeRenderingReplacesTheConstructorValue() {
        EasyPieChart<?> chart = new EasyPieChart<>(10).setPercentage(80);

        assertEquals(80.0, chart.getPercentage());
        String html = chart.toString(true);
        assertTrue(html.contains("data-percent=\"80.0\""), html);
        assertFalse(html.contains("data-percent=\"10.0\""), html);
    }

    @Test
    void anOutOfRangePercentageIsPassedThroughForUpstreamToHandle() {
        // upstream accepts negative values (the bar runs counter-clockwise) and the {@code max} option rescales
        assertTrue(new EasyPieChart<>(-25).toString(true).contains("data-percent=\"-25.0\""));
        assertTrue(new EasyPieChart<>(250).toString(true).contains("data-percent=\"250.0\""));
    }

    @Test
    void theHtmlAndTheScriptAddressTheSameElement() {
        EasyPieChart<?> chart = new EasyPieChart<>(40);
        chart.setID("gauge");

        assertTrue(chart.toString(true).contains("id=\"gauge\""));
        assertTrue(chart.renderJavascript().toString().startsWith("$(\"#gauge\").easyPieChart("));
    }

    @Test
    void aChartWithoutOptionsCallsThePluginWithNone() {
        assertEquals("", options(new EasyPieChart<>(30)));
    }

    @Test
    void optionsSetAfterConstructionAreRenderedIntoThePluginCall() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        chart.setID("pie");
        chart.getOptions()
                .setBarColor(new ColourCSSImpl("#45ffee"))
                .setLineWidth(2)
                .setSize(120)
                .setRotate(-90)
                .setScaleLength(4)
                .setLineCap(LineCapShap.Round)
                .setEasing(JQEasingEffects.swing);

        String script = chart.renderJavascript().toString();

        assertTrue(script.startsWith("$(\"#pie\").easyPieChart({"), script);
        for (String expected : new String[] {
            "\"barColor\" : \"#45ffee\"",
            "\"lineWidth\" : 2",
            "\"size\" : 120",
            "\"rotate\" : -90",
            "\"scaleLength\" : 4",
            "\"lineCap\" : \"round\"",
            "\"easing\" : function (t, b, c, d) { return b + c * jQuery.easing[\"swing\"](d ? t / d : 1); }"
        }) {
            assertTrue(script.contains(expected), expected + " missing from " + script);
        }
    }

    @Test
    void aNamedEasingIsRenderedAsAFunctionOfTheProgressFractionBecauseJQueryEasingDefinesThemThatWay() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        chart.getOptions().setEasing(JQEasingEffects.easeOutBounce);

        String json = options(chart);

        assertTrue(json.contains("\"easing\" : function (t, b, c, d) { return b + c * jQuery.easing[\"easeOutBounce\"](d ? t / d : 1); }"), json);
        assertFalse(json.contains("\"easing\" : \"easeOutBounce\""), "a bare name makes upstream call the easing with its legacy signature: " + json);
    }

    @Test
    void anEffectNameThatIsNotAnEasingFunctionIsLeftAsAStringForUpstreamToIgnore() {
        for (JQEasingEffects effect : new JQEasingEffects[] {JQEasingEffects.slide, JQEasingEffects.fadeIn, JQEasingEffects.fadeOut,
                JQEasingEffects.Unset}) {
            EasyPieChart<?> chart = new EasyPieChart<>(30);
            chart.getOptions().setEasing(effect);

            String json = options(chart);

            assertTrue(json.contains("\"easing\" : \"" + effect.name() + "\""), json);
            assertFalse(json.contains("function"), json);
        }
    }

    @Test
    void optionsThatWereNotSetAreNotRenderedSoUpstreamDefaultsApply() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        chart.getOptions().setSize(90);

        String json = options(chart);

        assertEquals("{\n  \"size\" : 90\n}".replace("\n", System.lineSeparator()), json.replace("\n", System.lineSeparator()));
        assertFalse(json.contains("barColor"));
        assertFalse(json.contains("animate"));
    }

    @Test
    void newerUpstreamOptionsAreRendered() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        chart.getOptions()
                .setMax(250)
                .setArcLength(180)
                .setScaleCount(12)
                .setTrackWidth(8)
                .setResponsive(true)
                .setCanvasClass("gauge-canvas")
                .setFillColor(new ColourCSSImpl("#eee"))
                .setTrackBorderColor(new ColourCSSImpl("#ccc"))
                .setTrackBorderWidth(1);

        String json = options(chart);

        for (String expected : new String[] {
            "\"max\" : 250",
            "\"arcLength\" : 180",
            "\"scaleCount\" : 12",
            "\"trackWidth\" : 8",
            "\"responsive\" : true",
            "\"canvasClass\" : \"gauge-canvas\"",
            "\"fillColor\" : \"#eee\"",
            "\"trackBorderColor\" : \"#ccc\"",
            "\"trackBorderWidth\" : 1"
        }) {
            assertTrue(json.contains(expected), expected + " missing from " + json);
        }
    }

    @Test
    void theAnimationIsRenderedOnceItIsTouched() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        chart.getOptions().getAnimate().setDuration(500).setEnabled(false);

        String json = options(chart);

        assertTrue(json.contains("\"animate\""), json);
        assertTrue(json.contains("\"duration\" : 500"), json);
        assertTrue(json.contains("\"enabled\" : false"), json);
    }

    @Test
    void theOptionsAreRenderedAgainWhenTheyChangeBetweenRenders() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        chart.getOptions().setSize(100);
        assertTrue(options(chart).contains("\"size\" : 100"));

        chart.getOptions().setSize(200);

        String second = options(chart);
        assertTrue(second.contains("\"size\" : 200"), second);
        assertFalse(second.contains("\"size\" : 100"), second);
    }

    @Test
    void theFeatureIsOnTheComponentAndSharesItsOptions() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);

        assertSame(chart.getFeature().getOptions(), chart.getOptions());
        assertTrue(chart.getFeatures().contains(chart.getFeature()));
    }

    @Test
    void aReplacementFeatureTakesOverTheRendering() {
        EasyPieChart<?> chart = new EasyPieChart<>(30);
        EasyPieChartFeature replacement = new EasyPieChartFeature(chart);
        replacement.getOptions().setSize(77);

        assertSame(chart, chart.setFeature(replacement));

        assertSame(replacement, chart.getFeature());
        assertEquals(1, chart.getFeatures().size());
        String json = options(chart);
        assertTrue(json.contains("\"size\" : 77"), json);
    }

    @Test
    void settersChainOnTheConcreteType() {
        EasyPieChartFeature feature = new EasyPieChartFeature(new EasyPieChart<>());
        Home home = new Home().setPercentage(5).setFeature(feature);

        assertSame(feature, home.getFeature());
        assertEquals(5.0, home.getPercentage());
    }
}
