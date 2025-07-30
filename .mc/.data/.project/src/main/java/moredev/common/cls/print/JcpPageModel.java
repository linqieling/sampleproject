package moredev.common.cls.print;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JcpPageModel implements Serializable{
    private List<JcpNodeModel> nodeList;
    private String width;
    private String height;
    private int pageNo;
    private Map cssStyle;

    public List<JcpNodeModel> getNodeList() {
        return nodeList;
    }

    public void setNodeList(List<JcpNodeModel> nodeList) {
        this.nodeList = nodeList;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public Map getCssStyle() {
        return cssStyle;
    }

    public void setCssStyle(Map cssStyle) {
        this.cssStyle = cssStyle;
    }

    public int addNode(JcpNodeModel node) {
        if (this.nodeList == null) {
            this.nodeList = new ArrayList<>();
        }
        this.nodeList.add(node);
        return this.nodeList.size();
    }

}
