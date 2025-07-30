package moredev.common.cls.print;

import java.io.Serializable;
import java.util.Map;

public class JcpTableTdModel implements Serializable{
    private Map cssStyle;
    private String text;
    private Map tdAttribute;
    private int index;

    public Map getCssStyle() {
        return cssStyle;
    }

    public void setCssStyle(Map cssStyle) {
        this.cssStyle = cssStyle;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Map getTdAttribute() {
        return tdAttribute;
    }

    public void setTdAttribute(Map tdAttribute) {
        this.tdAttribute = tdAttribute;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

}
