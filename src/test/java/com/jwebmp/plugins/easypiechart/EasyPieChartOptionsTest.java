package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.htmlbuilder.css.colours.ColourCSSImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The options and the animation value objects, and the line cap names they render.
 */
class EasyPieChartOptionsTest {

    @Test
    void anEmptyOptionsObjectRendersNothing() {
        assertEquals("", new EasyPieChartOptions<>().toString());
    }

    @Test
    void everySetterReturnsTheSameInstanceForChaining() {
        EasyPieChartOptions<?> options = new EasyPieChartOptions<>();

        assertSame(options, options.setBarColor(new ColourCSSImpl("#000")));
        assertSame(options, options.setTrackColor(new ColourCSSImpl("#111")));
        assertSame(options, options.setScaleColor(new ColourCSSImpl("#222")));
        assertSame(options, options.setLineCap(LineCapShap.Butt));
        assertSame(options, options.setLineWidth(3));
        assertSame(options, options.setSize(110));
        assertSame(options, options.setRotate(0));
        assertSame(options, options.setScaleLength(5));
        assertSame(options, options.setAnimate(new EasyPieChartAnimations<>()));
        assertSame(options, options.setMax(100));
        assertSame(options, options.setResponsive(false));
    }

    @Test
    void gettersReturnWhatWasSet() {
        EasyPieChartOptions<?> options = new EasyPieChartOptions<>().setLineWidth(6).setLineCap(LineCapShap.Square);

        assertEquals(6, options.getLineWidth());
        assertEquals(LineCapShap.Square, options.getLineCap());
        assertNull(options.getSize());
        assertNull(options.getBarColor());
    }

    @Test
    void theAnimationDefaultsToOneSecondEnabledAndIsCreatedOnDemand() {
        EasyPieChartOptions<?> options = new EasyPieChartOptions<>();

        EasyPieChartAnimations<?> animate = options.getAnimate();

        assertEquals(1000, animate.getDuration());
        assertTrue(animate.isEnabled());
        assertSame(animate, options.getAnimate());
    }

    @Test
    void theAnimationSettersChainAndRender() {
        EasyPieChartAnimations<?> animations = new EasyPieChartAnimations<>();

        assertSame(animations, animations.setDuration(250));
        assertSame(animations, animations.setEnabled(false));

        assertEquals(250, animations.getDuration());
        assertFalse(animations.isEnabled());
        String json = animations.toString();
        assertTrue(json.contains("\"duration\" : 250"), json);
        assertTrue(json.contains("\"enabled\" : false"), json);
    }

    @Test
    void lineCapsRenderTheCanvasNamesUpstreamAccepts() {
        assertEquals("butt", LineCapShap.Butt.toString());
        assertEquals("round", LineCapShap.Round.toString());
        assertEquals("square", LineCapShap.Square.toString());
    }

    @Test
    @SuppressWarnings("deprecation")
    void theLegacyShapeCapNoLongerRendersAnUnsupportedValue() {
        // it used to render "shape", which the canvas ignores
        assertEquals("square", LineCapShap.Shape.toString());
    }

    @Test
    void aLineCapIsRenderedAsItsLowerCaseName() {
        String json = new EasyPieChartOptions<>().setLineCap(LineCapShap.Butt).toString();

        assertTrue(json.contains("\"lineCap\" : \"butt\""), json);
    }
}
