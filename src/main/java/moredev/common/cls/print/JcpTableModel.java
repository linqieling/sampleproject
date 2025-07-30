package moredev.common.cls.print;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JcpTableModel implements Serializable{
    private Map cssStyle;
    private List<JcpTableTrModel> trList;
    private Map tableAttribute;
    private boolean isShowBorder;

    public Map getCssStyle() {
        return cssStyle;
    }

    public void setCssStyle(Map cssStyle) {
        this.cssStyle = cssStyle;
    }

    public List<JcpTableTrModel> getTrList() {
        return trList;
    }

    public void setTrList(List<JcpTableTrModel> trList) {
        this.trList = trList;
    }

    public Map getTableAttribute() {
        return tableAttribute;
    }

    public void setTableAttribute(Map tableAttribute) {
        this.tableAttribute = tableAttribute;
    }

    public boolean isShowBorder() {
        return isShowBorder;
    }

    public void setShowBorder(boolean showBorder) {
        isShowBorder = showBorder;
    }

    public int addTr(JcpTableTrModel tr) {
        if (this.trList == null) {
            this.trList = new ArrayList<>();
        }
        this.trList.add(tr);
        return this.trList.size();
    }

}
