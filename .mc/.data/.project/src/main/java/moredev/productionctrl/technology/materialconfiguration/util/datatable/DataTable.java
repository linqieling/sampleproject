package moredev.productionctrl.technology.materialconfiguration.util.datatable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Title
 * @description 临时保存数据
 * @ClassName DataTable
 * @author msad013
 * @version 1.0 developer 2017-7-17 created
 * @see DataTable
 * @since 2017-7-12
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class DataTable {
    private List<Object> columns;

    private List<Map<String, Object>> rowsList;

    public DataTable()
    {
        this.columns = new ArrayList<Object>();
        this.rowsList = new ArrayList<Map<String, Object>>();
    }

    public List<Object> getColumns()
    {
        return columns;
    }

    public void setColumns(List<Object> columns)
    {
        this.columns = columns;
    }

    public List<Map<String, Object>> getRowsList()
    {
        return rowsList;
    }

    public void setRowsList(List<Map<String, Object>> rowsList)
    {
        this.rowsList = rowsList;
    }
}
