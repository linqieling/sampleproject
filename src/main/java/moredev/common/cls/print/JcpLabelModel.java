package moredev.common.cls.print;

import java.io.Serializable;
import java.util.Map;

public class JcpLabelModel implements Serializable{
    private double top;
    private double left;
    private double height;
    private double width;
    private String text;
    private Map cssStyle;
    private double x;
    private double y;

    public double getTop() {
        return top;
    }

    public void setTop(double top) {
        this.top = top;
    }

    public double getLeft() {
        return left;
    }

    public void setLeft(double left) {
        this.left = left;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Map getCssStyle() {
        return cssStyle;
    }

    public void setCssStyle(Map cssStyle) {
        this.cssStyle = cssStyle;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

}
