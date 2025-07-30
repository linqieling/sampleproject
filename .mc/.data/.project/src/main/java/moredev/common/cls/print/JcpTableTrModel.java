package moredev.common.cls.print;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JcpTableTrModel implements Serializable{
    private Map cssStyle;
    private List<JcpTableTdModel> tdList;
    private Map trAttribute;
    private int index;

    public Map getCssStyle() {
        return cssStyle;
    }

    public void setCssStyle(Map cssStyle) {
        this.cssStyle = cssStyle;
    }

    public List<JcpTableTdModel> getTdList() {
        return tdList;
    }

    public void setTdList(List<JcpTableTdModel> tdList) {
        this.tdList = tdList;
    }

    public Map getTrAttribute() {
        return trAttribute;
    }

    public void setTrAttribute(Map trAttribute) {
        this.trAttribute = trAttribute;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int addTd(JcpTableTdModel td) {
        if (this.tdList == null) {
            this.tdList = new ArrayList<>();
        }
        this.tdList.add(td);
        return this.tdList.size();
    }

}
