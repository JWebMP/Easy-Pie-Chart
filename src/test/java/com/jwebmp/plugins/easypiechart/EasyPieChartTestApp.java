package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.base.angular.client.annotations.angular.NgApp;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.services.NGApplication;
import com.jwebmp.core.base.html.DivSimple;

/**
 * A minimal Angular application, the unit that the generated {@code package.json} and the global scripts belong to.
 */
@NgApp(value = "easy-pie-chart-test-app", bootComponent = EasyPieChartTestApp.Home.class)
public class EasyPieChartTestApp extends NGApplication<EasyPieChartTestApp> {

    /** The boot component, with a pie chart in it. */
    @NgComponent("easy-pie-chart-home")
    public static class Home extends DivSimple<Home> implements INgComponent<Home> {
        public Home() {
            add(new EasyPieChart<>(42));
        }
    }
}
