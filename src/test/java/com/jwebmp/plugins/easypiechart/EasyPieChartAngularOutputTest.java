package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.base.angular.client.AppUtils;
import com.jwebmp.core.base.angular.services.compiler.assets.AssetManager;
import com.jwebmp.core.base.angular.services.compiler.setup.AngularAppSetup;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Angular application files that the plugin contributes to, as the application generates them.
 */
class EasyPieChartAngularOutputTest {

    private static final String SCRIPT = "node_modules/easy-pie-chart/dist/jquery.easypiechart.min.js";

    @Test
    void theGeneratedPackageJsonDependsOnEasyPieChartThree() throws Exception {
        new AngularAppSetup(new EasyPieChartTestApp()).processPackageJsonFile(EasyPieChartTestApp.class);
        var file = AppUtils.getAppPackageJsonPath(EasyPieChartTestApp.class, false);
        JsonNode dependencies = JsonMapper.builder().build().readTree(Files.readString(file.toPath())).get("dependencies");

        assertEquals("^3.2.0", dependencies.get("easy-pie-chart").asString());
        assertTrue(dependencies.has("jquery"), "the jquery plugin that the pie chart needs contributes jquery");
    }

    @Test
    void theGlobalScriptsLoadJQueryBeforeTheEasyPieChartPlugin() {
        AssetManager assets = new AssetManager(new EasyPieChartTestApp());
        assets.processScripts();

        List<String> scripts = new ArrayList<>(assets.getScripts());
        int pie = scripts.indexOf(SCRIPT);
        int jquery = scripts.indexOf("node_modules/jquery/dist/jquery.js");

        assertTrue(pie >= 0, SCRIPT + " is not a global script: " + scripts);
        assertTrue(jquery >= 0, "jquery is not a global script: " + scripts);
        assertTrue(jquery < pie, "jquery must load before the plugin that registers on it: " + scripts);
    }
}
