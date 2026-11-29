package com.jwebmp.plugins.easypiechart;

import com.jwebmp.core.base.references.CSSReference;
import com.jwebmp.core.base.references.JavascriptReference;
import com.jwebmp.core.base.servlets.enumarations.RequirementsPriority;
import com.jwebmp.core.base.servlets.interfaces.ReferencePool;

/**
 * References for angular
 *
 * @author GedMarc
 * @since 09 Jun 2017
 */
enum EasyPieChartReferencePool implements ReferencePool {
    EasyPieChart(
            new JavascriptReference(
                    "EasyPieChart", 2.1, "bower_components/jquery.easy-pie-chart/dist/jquery.easypiechart.js"),
            null);
    /**
     * Any sub data
     */
    private String data;

    private JavascriptReference javaScriptReference;
    private CSSReference cssReference;

    /**
     * A new AngularSlimScrollReferencePool
     */
    EasyPieChartReferencePool() {}

    EasyPieChartReferencePool(JavascriptReference javaScriptReference, CSSReference cssReference) {
        this.javaScriptReference = javaScriptReference;
        if (this.javaScriptReference != null) {
            this.javaScriptReference.setPriority(RequirementsPriority.DontCare);
        }
        this.cssReference = cssReference;
        if (this.cssReference != null) {
            this.cssReference.setPriority(RequirementsPriority.DontCare);
        }
    }

    @Override
    public CSSReference getCssReference() {
        return cssReference;
    }

    @Override
    public void setCssReference(CSSReference cssReference) {
        this.cssReference = cssReference;
    }

    @Override
    public JavascriptReference getJavaScriptReference() {
        return javaScriptReference;
    }

    @Override
    public void setJavaScriptReference(JavascriptReference javaScriptReference) {
        this.javaScriptReference = javaScriptReference;
    }

    /**
     * Returns the name or the data contained within
     *
     * @return
     */
    @Override
    public String toString() {
        if (data != null && !data.isEmpty()) {
            return data;
        } else {
            return name();
        }
    }
}
