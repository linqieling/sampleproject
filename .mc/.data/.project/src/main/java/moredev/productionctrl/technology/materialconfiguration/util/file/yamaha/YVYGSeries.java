package moredev.productionctrl.technology.materialconfiguration.util.file.yamaha;

import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.*;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.YamahaFileReader;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Title Yamaha
 * @description YG100 YV100
 * @ClassName YVYGSeries
 * @author msad013
 * @version 1.0 developer 2017-9-19 created
 * @see YVYGSeries
 * @since 2017-9-19
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class YVYGSeries {
    private static final Log log = LogFactory.getLog("YVYGSeries");

    public static ResultInfo anylizeResult(MultipartFile file) {
        ResultInfo info = new ResultInfo();

        FeedTable table = anylize(file, info);
        if (table != null) {
            CommPub.sortFeeder(table);
            info.getFeedTables().add(table);
        }
        return info;
    }

    private static FeedTable anylize(MultipartFile file, ResultInfo resinfo) {
        YamahaFileReader reader = new YamahaFileReader();
        try {
            reader.LoadFile(file.getInputStream());
            String COMMENT = reader.readString(StrKit.EMPTY, "End_of_ID", "&I.COMMENT");
            String BD = reader.readSection("End_of_ID", "End_of_BD");
            String FD = reader.readSection("End_of_BD", "End_of_FD");
            if (StrKit.isEmpty(COMMENT) || StrKit.isEmpty(BD) || StrKit.isEmpty(FD)) {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            FeedTable info = new FeedTable();
            List<ChipInfo> chips = new ArrayList<ChipInfo>();
            skipChip(BD, info, chips);
            setLot(COMMENT, info);
            setFeederTable(FD, info, chips);
            resinfo.setRes("OK:" + "文件解析成功");
            return info;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private static void setLot(String name, FeedTable info) {
        info.setLot(name.trim());
        info.setLane(0);
    }

    private static String readValue(String rowData, int startIndex, int length) {
        if (rowData.length() < startIndex + length) {
            return StrKit.EMPTY;
        }
        return rowData.substring(startIndex, length + startIndex).trim();
    }

    private static void skipChip(String section, FeedTable info, List<ChipInfo> list) {

        if (StrKit.isNotEmpty(section)) {
            String[] lines = section.split("\r\n");
            lines = CommPub.trimArray(lines);
            // String msg = "程式中位号‘{0}’被跳过";
            String KeyData = null;
            String C = null;
            String key = null;
            ChipInfo chipInfo = null;
            for (String row : lines) {
                if (row == null || row.startsWith("&") || row.length() != 88) {
                    continue;
                }

                KeyData = readValue(row, 36, 32);
                C = readValue(row, 69, 19);
                if (StrKit.isEmpty(KeyData) || StrKit.isEmpty(C)) {
                    continue;
                }
                C = CommPub.convertElRef(C);
                /*
                 * if ( "1".equals(KeyData.substring(15, 16))) {
                 * info.getSkipMessage().add(String.Format(msg, C)); }
                 */
                key = KeyData.substring(KeyData.length() - 4, KeyData.length());
                chipInfo = new ChipInfo();
                chipInfo.setKey(key);
                chipInfo.setChip(C);
                list.add(chipInfo);
            }
        }
    }

    private static Map<String, Object> toInt(String str, int tmp) {
        Map<String, Object> map = new HashMap<String, Object>();
        try {
            // tmp = Integer.parseInt(str);
            // 修改 不允许重复使用变量tmp，需要引入一个新变量
            int tmpToInt = Integer.parseInt(str);
            tmp = tmpToInt;

            map.put("result", true);
            map.put("tmp", tmp);
            return map;
        } catch (Exception e) {
            map.put("result", false);
            // 日志记录异常信息
            log.error(YVYGSeries.class+":toInt():" ,e);
            return map;
        }
    }

    private static String toHex(int num) {
        char[] chs = new char[8];
        int index = chs.length - 1;
        for (int i = 0; i < 8; i++) {
            int temp = num & 15;
            if (temp > 9) {
                chs[index] = ((char) (temp - 10 + 'A'));
            } else {
                chs[index] = ((char) (temp + '0'));
            }
            index--;
            num = num >>> 4;

        }
        return toString(chs);
    }

    private static String toString(char[] arr) {
        String temp = "";
        for (int i = 0; i < arr.length; i++) {
            temp = temp + arr[i];
        }
        while (temp.length() < 4) {
            temp = "0" + temp;
        }
        if (temp.length() > 4) {
            temp = temp.substring(temp.length() - 4);
        }
        return temp.toUpperCase();
    }

    /**
     * 获取 Feeder 列表数据
     *
     * @param section
     * @param info
     * @param chips
     */
    private static void setFeederTable(String section, FeedTable info, List<ChipInfo> chips) {
        if (StrKit.isNotEmpty(section)) {

            String[] FeederSections = section.split("&F");
            int tmp = 0;
            Map<String, Object> map = null;
            for (String FeedData : FeederSections) {

                String[] lines = FeedData.split("\r\n");
                if (lines.length < 6 || lines[0].indexOf("=") == -1 || StrKit.isEmpty(lines[1].trim())) {
                    continue;
                }
                String intKey = lines[0].split("=")[0].trim();
                map = toInt(intKey, tmp);
                if (!(Boolean) map.get("result")) {
                    continue;
                }
                tmp = NumberKit.toInteger(StrKit.toString(map.get("tmp")));
                String partCode = lines[1].trim();
                String HexKey = toHex(tmp);
                String slotRow = lines[5];
                String slot = readValue(slotRow, 11, 8);
                map = toInt(slot, tmp);
                if (!(Boolean) map.get("result")) {
                    continue;
                }
                tmp = NumberKit.toInteger(StrKit.toString(map.get("tmp")));
                Feeder feed = CommPub.containKey(info.getFeeders(), HexKey);
                if (feed == null) {
                    feed = new Feeder();
                    feed.setPartCode(partCode);
                    feed.setKey(HexKey);
                    feed.setMachine("YVYG");
                    feed.setSubSlot("A");
                    if (tmp < 64) {
                        feed.setTable("1");
                        tmp += 1;
                    } else {
                        tmp += 37;
                        feed.setTable("2");
                    }
                    feed.setSlot(StrKit.toString(tmp));
                    info.getFeeders().add(feed);
                }

                List<String> chipCount = CommPub.findAllChips(chips, feed.getKey());
                if (chipCount != null && chipCount.size() > 0) {
                    feed.getChips().addAll(chipCount);
                }
            }

        }

    }
}
