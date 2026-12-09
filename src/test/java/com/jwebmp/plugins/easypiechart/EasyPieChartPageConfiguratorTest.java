package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the plugin contributes to an application: the npm dependency, the browser script and the registered
 * configurator.
 */
class EasyPieChartPageConfiguratorTest {

    private static final Class<?> CONFIGURATOR = EasyPieChartPageConfigurator.class;

    @Test
    void declaresTheEasyPieChartNpmDependencyOnTheThreeLine() {
        TsDependency dependency = CONFIGURATOR.getAnnotation(TsDependency.class);

        assertNotNull(dependency);
        assertEquals("easy-pie-chart", dependency.value());
        assertEquals("^3.2.0", dependency.version());
    }

    @Test
    void loadsTheJQueryPluginBuildBecauseTheWrapperCallsEasyPieChartOnAJQueryObject() {
        NgScript script = CONFIGURATOR.getAnnotation(NgScript.class);

        assertNotNull(script);
        // the plain easypiechart.min.js only defines the EasyPieChart global and does not add $.fn.easyPieChart
        assertEquals("node_modules/easy-pie-chart/dist/jquery.easypiechart.min.js", script.value());
    }

    @Test
    void theScriptIsOrderedAfterJQuery() {
        // the jquery plugin orders jquery at 1 and jquery-migrate at 2; the jQuery build of easy-pie-chart registers itself
        // on load only when the jQuery global already exists
        assertTrue(CONFIGURATOR.getAnnotation(NgScript.class).sortOrder() > 2);
    }

    @Test
    void thePluginInformationMatchesTheDeclaredNpmVersion() {
        PluginInformation info = CONFIGURATOR.getAnnotation(PluginInformation.class);

        assertEquals("easy-pie-chart", info.pluginUniqueName());
        assertEquals("3.2.0", info.pluginVersion());
        assertEquals("com.jwebmp.plugins.easypiechart", info.pluginModuleName());
    }

    @Test
    void isRegisteredWithTheServiceLoaderAndEnabled() {
        var provided = CONFIGURATOR.getModule().getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .flatMap(p -> p.providers().stream())
                .toList();

        assertEquals(List.of(CONFIGURATOR.getName()), provided);
        assertTrue(new EasyPieChartPageConfigurator().enabled());
    }

    @Test
    void configuringAPageReturnsTheSamePage() {
        Page<?> page = new Page<>();

        assertSame(page, new EasyPieChartPageConfigurator().configure(page));
    }
}
