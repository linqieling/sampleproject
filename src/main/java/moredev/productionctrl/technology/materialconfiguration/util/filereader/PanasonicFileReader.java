package moredev.productionctrl.technology.materialconfiguration.util.filereader;

/*
 * @File PanasonicFileReader.java
 * @Package moredev.productionctrl.technology.materialconfiguration.util.filereader
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-6-26 下午4:18:43
 * @version V1.0
 */

import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.DataTable;
import java.util.HashMap;
import java.util.Map;

public class PanasonicFileReader extends FileRead {
    public DataTable readDataTable(String section)
    {
        String tableString = readSection(section);
        if (StrKit.isNotEmpty(tableString))
        {
            DataTable table = new DataTable();
            String[] rows = tableString.split("\r\n");
            String[] columns = rows[0].split(" ");
            for (int i = 0; i < columns.length; i++ )
            {
                table.getColumns().add(columns[i]);
            }
            for (int i = 1; i < rows.length; i++ )
            {
                if (StrKit.isNotEmpty(rows[i].trim()))
                {
                    String[] row = rows[i].split(" ");
                    Map<String, Object> map = new HashMap<String, Object>();
                    for (int c = 0; c < columns.length; c++ )
                    {
                        map.put(columns[c], row[c].trim().replace("\"", ""));

                    }
                    table.getRowsList().add(map);
                }
            }
            return table;
        }
        return null;
    }

    /**
     * <summary> 区域数据下的Key值(string类型) </summary> <param name="section"></param> <param
     * name="key"></param> <returns></returns>
     *
     * @param section
     * @param key
     * @return
     */
    public String readString(String section, String key)
    {
        String sectionBody = readSection(section).trim();
        if (StrKit.isNotBlank(sectionBody))
        {
            String[] lines = sectionBody.split("\r\n");
            for (String item : lines)
            {
                if (StrKit.isNotBlank(item) && item.indexOf("=") > -1)
                {
                    String[] NameValue = item.split("=");
                    if (key.equals(NameValue[0]))
                    {
                        return NameValue[1];
                    }
                }
            }
        }
        return StrKit.EMPTY;
    }
}
