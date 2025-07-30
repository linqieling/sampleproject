package moredev.common.cls.print;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JcpNodeModel implements Serializable{
    private String type;
    private String subType;
    private Map cssStyle;
    private Map barcodeStyle;
    private Map shapeAttribute;
    private String imageUrl;
    private String text;
    private String nodeClass;
    private BarTypeEnum barCodeType;

    private int zIndex;
    private double height;
    private double width;
    private double left;
    private double top;
    private double x;
    private double y;
    private List<JcpLineModel> lineList;
    private List<JcpLabelModel> labelList;
    private JcpTableModel table;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map getCssStyle() {
        return cssStyle;
    }

    public void setCssStyle(Map cssStyle) {
        this.cssStyle = cssStyle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Map getBarcodeStyle() {
        return barcodeStyle;
    }

    public void setBarcodeStyle(Map barcodeStyle) {
        this.barcodeStyle = barcodeStyle;
    }

    public int getzIndex() {
        return zIndex;
    }

    public void setzIndex(int zIndex) {
        this.zIndex = zIndex;
    }

    public String getNodeClass() {
        return nodeClass;
    }

    public void setNodeClass(String nodeClass) {
        this.nodeClass = nodeClass;
    }

    public BarTypeEnum getBarCodeType() {
        return barCodeType;
    }

    public void setBarCodeType(BarTypeEnum barCodeType) {
        this.barCodeType = barCodeType;
    }

    public String getSubType() {
        return subType;
    }

    public void setSubType(String subType) {
        this.subType = subType;
    }

    public Map getShapeAttribute() {
        return shapeAttribute;
    }

    public void setShapeAttribute(Map shapeAttribute) {
        this.shapeAttribute = shapeAttribute;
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

    public double getLeft() {
        return left;
    }

    public void setLeft(double left) {
        this.left = left;
    }

    public double getTop() {
        return top;
    }

    public void setTop(double top) {
        this.top = top;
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

    public List<JcpLineModel> getLineList() {
        return lineList;
    }

    public void setLineList(List<JcpLineModel> lineList) {
        this.lineList = lineList;
    }

    public int addLine(JcpLineModel line) {
        if (this.lineList == null) {
            this.lineList = new ArrayList<>();
        }
        this.lineList.add(line);
        return this.lineList.size();
    }

    public int addLineList(List<JcpLineModel> lineList) {
        if (this.lineList == null) {
            this.lineList = new ArrayList<>();
        }
        if (lineList != null) {
            for (JcpLineModel line : lineList) {
                this.lineList.add(line);
            }
        }
        return this.lineList.size();
    }

    public JcpTableModel getTable() {
        return table;
    }

    public void setTable(JcpTableModel table) {
        this.table = table;
    }

    public List<JcpLabelModel> getLabelList() {
        return labelList;
    }

    public void setLabelList(List<JcpLabelModel> labelList) {
        this.labelList = labelList;
    }

    public int addLabel(JcpLabelModel label) {
        if (this.labelList == null) {
            this.labelList = new ArrayList<>();
        }
        this.labelList.add(label);
        return this.labelList.size();
    }

}
