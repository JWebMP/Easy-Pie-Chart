package com.jwebmp.plugins.easypiechart;

import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.htmlbuilder.css.colours.ColourCSSImpl;
import com.jwebmp.plugins.easingeffects.JQEasingEffects;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test). The head carries every global script the Angular asset
 * manager would emit, in its order, and the fixture's npm dependencies are the {@code @TsDependency} packages those scripts
 * come from, at the versions the plugins declare.
 */
class EasyPieChartBrowserFixtureTest {

    /** The global scripts as the asset manager emits them, across every plugin on the test class path. */
    private static List<String> globalScripts() {
        List<NgScript> all = IGuiceContext.get(AnnotationHelper.class).getGlobalAnnotations(NgScript.class);
        return all.stream()
                .filter(s -> s.value().startsWith("node_modules/"))
                .sorted(Comparator.comparingInt(NgScript::sortOrder))
                .map(NgScript::value)
                .toList();
    }

    /** package name of a node_modules path, including an npm scope. */
    private static String packageOf(String path) {
        String[] parts = path.substring("node_modules/".length()).split("/");
        return parts[0].startsWith("@") ? parts[0] + "/" + parts[1] : parts[0];
    }

    /** Easy Pie Chart's configurator plus the plugins it depends on: jQuery (the jQuery build needs it) and the easing plugin. */
    private static List<Class<?>> configurators() {
        try {
            return List.of(Class.forName("com.jwebmp.plugins.jquery.JQueryPageConfigurator"),
                    Class.forName("com.jwebmp.plugins.easingeffects.JQEasingPageConfigurator"),
                    EasyPieChartPageConfigurator.class);
        } catch (ClassNotFoundException e) {
            throw new AssertionError("the jquery and easing plugins must be on the class path", e);
        }
    }

    private static Map<String, String> declaredDependencies(List<String> scripts) {
        Map<String, String> versions = new HashMap<>();
        for (Class<?> configurator : configurators()) {
            for (TsDependency d : configurator.getAnnotationsByType(TsDependency.class)) {
                versions.put(d.value(), d.version());
            }
        }
        Map<String, String> needed = new TreeMap<>();
        for (String script : scripts) {
            String pkg = packageOf(script);
            String version = versions.get(pkg);
            assertTrue(version != null, "no @TsDependency declares " + pkg + " which " + script + " is loaded from");
            needed.put(pkg, version);
        }
        return needed;
    }

    /** A page whose head loads the global scripts in order, followed by the page script of the charts. */
    private static String servedPage(Page<?> page, List<String> scripts) {
        String html = page.toString(true);
        assertTrue(html.indexOf("</head>") > 0 && html.indexOf("</head>") < html.indexOf("<body"), "the page head must precede the body: " + html);
        StringBuilder head = new StringBuilder();
        for (String path : scripts) {
            head.append("<script src=\"/").append(path).append("\"></script>\n");
        }
        return html.replace("</head>", head + "</head>")
                .replace("</body>", "<script>" + page.renderJavascript() + "</script></body>");
    }

    private static EasyPieChart<?> chart(String id, double percentage) {
        EasyPieChart<?> chart = new EasyPieChart<>(percentage);
        chart.setID(id);
        // a deterministic fixture: the arc is drawn at once instead of animating
        chart.getOptions().getAnimate().setEnabled(false);
        return chart;
    }

    private static List<String> checkedScripts() {
        List<String> scripts = globalScripts();
        assertTrue(scripts.stream().anyMatch(s -> s.endsWith("/jquery/dist/jquery.js")),
                "jQuery must be among the global scripts the asset manager emits: " + scripts);
        assertTrue(scripts.stream().anyMatch(s -> s.endsWith("/easy-pie-chart/dist/jquery.easypiechart.min.js")),
                "the easy-pie-chart script must be among the global scripts: " + scripts);
        return scripts;
    }

    @Test
    @DisplayName("Charts at the boundaries of the percentage range, for the browser")
    void rangeFixture() {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getOptions().setTitle("Easy Pie Chart");
        DivSimple<?> body = new DivSimple<>();
        body.add(chart("zero", 0));
        body.add(chart("half", 50));
        body.add(chart("full", 100));
        body.add(chart("negative", -25));
        body.add(chart("over", 250));
        body.add(chart("fraction", 65.5));
        body.add(chart("notanumber", Double.NaN));
        EasyPieChart<?> scaled = chart("scaled", 250);
        scaled.getOptions().setMax(500);
        body.add(scaled);
        page.getBody().add(body);

        List<String> scripts = checkedScripts();
        String html = servedPage(page, scripts);
        assertFalse(html.isBlank());
        BrowserFixture.write("easypie-range", html, declaredDependencies(scripts));
    }

    @Test
    @DisplayName("Charts that exercise the options, for the browser")
    void optionsFixture() {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getOptions().setTitle("Easy Pie Chart");
        DivSimple<?> body = new DivSimple<>();
        EasyPieChart<?> styled = chart("styled", 60);
        styled.getOptions().setSize(160).setLineWidth(12).setBarColor(new ColourCSSImpl("#ff0000"))
                .setTrackColor(new ColourCSSImpl("#00ff00")).setTrackWidth(12);
        body.add(styled);
        EasyPieChart<?> plain = chart("plain", 60);
        body.add(plain);
        EasyPieChart<?> classed = chart("classed", 30);
        classed.getOptions().setCanvasClass("gauge-canvas");
        body.add(classed);
        EasyPieChart<?> animated = new EasyPieChart<>(80);
        animated.setID("animated");
        animated.getOptions().getAnimate().setDuration(400);
        body.add(animated);
        // the same chart without animation: the animated one must finish exactly here
        body.add(chart("static", 80));
        EasyPieChart<?> eased = new EasyPieChart<>(50);
        eased.setID("eased");
        eased.getOptions().getAnimate().setDuration(400);
        eased.getOptions().setEasing(JQEasingEffects.easeOutBounce);
        body.add(eased);
        page.getBody().add(body);

        List<String> scripts = checkedScripts();
        BrowserFixture.write("easypie-options", servedPage(page, scripts), declaredDependencies(scripts));
    }
}
