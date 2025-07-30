package moredev.productionctrl.technology.materialconfiguration.util.datatable;

import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;

import java.util.*;

/*
 * @File commPub.java
 * @Package com.more.fw.insu.elec.smt.smtpp.feedTables.common
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-7-12 下午3:29:11
 * @version V1.0
 */
public class CommPub {
    public static List<Map<String, Object>> selectList(List<Map<String, Object>> listData,
                                                       String key, String value)
    {
        List<Map<String, Object>> resultlist = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> map : listData)
        {
            if (value.equals(map.get(key)))
            {
                resultlist.add(map);
                return resultlist;
            }
        }
        return resultlist;

    }

    public static String format(String format, Object arg0)
    {
        return format.replace("{0}", arg0.toString());

    }

    public static String trimStart(String str, String start)
    {
        if (StrKit.isBlank(str))
        {
            return StrKit.EMPTY;
        }
        if (str.startsWith(start))
        {
            return str.replace(start, "");
        }
        return str;

    }

    public static String format(String format, Object arg0, Object arg1)
    {
        return format.replace("{0}", arg0.toString()).replace("{1}", arg1.toString());

    }

    public String cuteStringC(String content, String startStr, String endStr)
    {
        if (StrKit.isBlank(content))
        {
            return "";
        }
        if (StrKit.isBlank(startStr) && StrKit.isBlank(endStr))
        {
            return content;
        }

        int starIndex = 0;
        int length = content.length();

        if (StrKit.isNotBlank(startStr))
        {
            starIndex = content.indexOf(startStr);
            if (starIndex == -1)
            {
                return "";
            }
            starIndex += startStr.length();
        }

        if (StrKit.isNotBlank(endStr))
        {
            length = content.indexOf(endStr, starIndex);
            if (length == -1)
            {
                // return string.Empty;
                length = content.length();
            }
        }
        try
        {
            if (length > starIndex)
            {
                return content.substring(starIndex, length + starIndex);// java 区别
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return "";
    }

    public String cuteString(String content, String startStr, String endStr)
    {
        if (StrKit.isBlank(content))
        {
            return "";
        }
        if (StrKit.isBlank(startStr) && StrKit.isBlank(endStr))
        {
            return content;
        }

        int starIndex = 0;
        // int length = content.length();
        int k = 0;
        if (StrKit.isNotBlank(startStr))
        {
            starIndex = content.indexOf(startStr);
            if (starIndex == -1)
            {
                return "";
            }
            starIndex += startStr.length();
        }

        if (StrKit.isNotBlank(endStr))
        {
            String content1 = content.substring(starIndex);
            k = content1.indexOf(endStr);

        }
        try
        {

            return content.substring(starIndex, k + starIndex);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return "";
    }

    public String readSection(String section, String m_Data)
    {
        String begin = "[" + section + "]";
        String end = "[";
        return cuteString(m_Data, begin, end).trim();
    }

    /**
     * 去掉String数组中的空值
     *
     * @param para
     * @return
     */
    public static String[] trimArray(String[] para)
    {
        List<String> tmpList = new ArrayList<String>();
        for (String str : para)
        {
            if (StrKit.isNotBlank(str))
            {
                tmpList.add(str);
            }
        }
        return tmpList.toArray(new String[0]);

    }

    /**
     * 搜索与指定key匹配的feeder
     *
     * @param Feeders
     * @param key
     * @return
     */
    public static Feeder containKey(List<Feeder> Feeders, String key)
    {
        if (Feeders == null)
        {
            return null;
        }
        for (Feeder feeder : Feeders)
        {
            if (key.equals(feeder.getKey()))
            {
                return feeder;
            }
        }
        return null;
    }

    /**
     * 搜索与指定key匹配的所有chips
     *
     * @param chips
     * @param key
     * @return
     */
    public static List<String> findAllChips(List<ChipInfo> chips, String key)
    {
        if (chips == null)
        {
            return null;
        }
        List<String> reschips = new ArrayList<String>();
        for (ChipInfo chipInfo : chips)
        {
            if (key.equals(chipInfo.getKey()))
            {
                reschips.add(chipInfo.getChip());
            }
        }
        return reschips;
    }

    public static String convertElRef(String baseElRef)
    {
        if (StrKit.isNotEmpty(baseElRef))
        {
            if (!baseElRef.toUpperCase().endsWith("-T") && baseElRef.toUpperCase().endsWith("T")
                    && baseElRef.length() > 1)
            {
                baseElRef = baseElRef.substring(0, baseElRef.length() - 1);
            }
        }
        return baseElRef;
    }

    /**
     * 按table slot排序
     *
     * @param table
     */
    public static void sortFeeder(FeedTable table)
    {
        Collections.sort(table.getFeeders(), new Comparator<Feeder>()
        {
            @Override
            public int compare(Feeder feeder1, Feeder feeder2)
            {
                String table1 = feeder1.getTable();
                String table2 = feeder2.getTable();
                int i = 0;
                if (NumberKit.isNumber(table1) && NumberKit.isNumber(table2))
                {
                    i = Integer.parseInt(table1) - Integer.parseInt(table2);
                }
                else
                {
                    i = table1.compareTo(table2);
                }
                if (i == 0)
                {
                    String slot1 = feeder1.getSlot();
                    String slot2 = feeder2.getSlot();
                    if (NumberKit.isNumber(slot1) && NumberKit.isNumber(slot2))
                    {
                        i = Integer.parseInt(slot1) - Integer.parseInt(slot2);
                    }
                    else
                    {
                        i = slot1.compareTo(slot2);
                    }
                }
                return i;
            }
        });
    }

}
