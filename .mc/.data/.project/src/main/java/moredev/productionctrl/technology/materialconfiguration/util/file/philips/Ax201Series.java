package moredev.productionctrl.technology.materialconfiguration.util.file.philips;

import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.*;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.PhilipsFileReader;

import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @Title
 * @description 飞利浦
 * @ClassName Ax201Series
 * @author msad013
 * @version 1.0 developer 2017-8-16 created
 * @see Ax201Series
 * @since 2017-8-16
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class Ax201Series {
    private static PhilipsFileReader reader = new PhilipsFileReader();

    public static ResultInfo anylizeResult(MultipartFile file)
    {
        ResultInfo info = new ResultInfo();
        // String res = "";

        FeedTable table = anylize(file, info);
        if (table != null)
        {
            info.getFeedTables().add(table);
        }
        return info;
    }

    public static FeedTable anylize(MultipartFile file, ResultInfo resinfo)
    {
        try
        {
            reader.LoadFile(file.getInputStream());
            String PCB = reader.readSection("PCB");
            String SETUP = reader.readSection("SETUP");
            String ACTION = reader.readSection("[ACTION]", "");
            if (StrKit.isBlank(PCB) && StrKit.isBlank(SETUP) && StrKit.isBlank(ACTION))
            {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            List<ChipInfo> chips = new ArrayList<ChipInfo>();
            FeedTable info = new FeedTable();
            skipChip(ACTION, info, chips);

            setFeederTable(SETUP, info, chips);
            resinfo.setRes("OK:" + "文件解析成功");
            return info;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            resinfo.setRes("NG:" + "解析的文件格式不正确");
        }

        return null;

    }

    /**
     * [ACTION] 位号
     *
     * @param section
     * @param info
     * @param list
     */
    private static void skipChip(String section, FeedTable info, List<ChipInfo> list)
    {
        if (StrKit.isNotEmpty(section))
        {
            String[] lines = CommPub.trimArray(section.split("\r\n"));
            ChipInfo chipInfo = null;
            for (String row : lines)
            {
                if (row.startsWith(";"))
                {
                    continue;
                }
                if (row.startsWith("PICK"))
                {
                    String[] items = CommPub.trimArray(row.split(" "));

                    if (items.length < 7)
                    {
                        continue;
                    }

                    String c = CommPub.trimStart(items[3], ";");

                    c = convertElRef(c);
                    String key = items[4].trim() + "_" + items[5].trim() + "_" + items[6].trim();
                    chipInfo = new ChipInfo();
                    chipInfo.setKey(key);
                    chipInfo.setChip(c);
                    list.add(chipInfo);
                }
            }
        }
    }

    private static String convertElRef(String baseElRef)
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

    private static void setFeederTable(String section, FeedTable info, List<ChipInfo> chips)
    {
        if (StrKit.isNotEmpty(section))
        {
            String[] lines = section.split("\r\n");
            for (String row : lines)
            {
                if (row.startsWith(";"))
                {
                    continue;
                }
                if (row.startsWith("FEEDER"))
                {
                    String[] items = row.split(" ");
                    if (items.length < 11)
                    {
                        continue;
                    }
                    if (items[6].startsWith(";"))
                    {
                        continue;
                    }

                    String feedType = items[4].trim();
                    String subSlot = items[3].trim();

                    String key = items[1].trim() + "_" + items[2].trim() + "_" + items[3].trim();
                    Feeder feed = CommPub.containKey(info.getFeeders(), key);
                    if (feed == null)
                    {
                        feed = new Feeder();
                        feed.setMachine("AX210");
                        feed.setKey(key);
                        feed.setPartCode(items[6].trim());
                        feed.setTable(items[1].substring(items[1].length() - 1));
                        if (feedType.startsWith("MQ"))
                        {
                            feed.setSlot("T" + items[2].trim());
                        }
                        else
                        {
                            feed.setSlot(items[2].trim());
                        }

                        if (feedType.startsWith("TTF"))
                        {
                            feed.setSubSlot("A");

                            if ("1".equals(subSlot))
                            {
                                feed.setSubSlot("L");
                            }
                            else
                            {
                                feed.setSubSlot("R");
                            }
                        }
                        else
                        {
                            feed.setSubSlot("A");
                        }

                        info.getFeeders().add(feed);
                    }
                    List<String> chipCount = CommPub.findAllChips(chips, feed.getKey());
                    // var cs = chips.FindAll(o => o.Key == feed.Key);
                    if (chipCount != null && chipCount.size() > 0)
                    {
                        feed.getChips().addAll(chipCount);
                    }
                }
            }
            List noDupFeeders = new ArrayList<Feeder>();
            for (Feeder feeder : info.getFeeders())
            {
                if (!feeder.getKey().startsWith("FB1"))
                {
                    noDupFeeders.add(feeder);
                    continue;
                }
                Feeder alreadyHave = noDupFeedersm(noDupFeeders, feeder.getPartCode());
                // var alreadyHave = noDupFeeders.Find(o => o.Key.StartsWith("FB1") && o.PartCode ==
                // feeder.getPartCode());
                if (null == alreadyHave)
                {
                    noDupFeeders.add(feeder);
                }
            }
            info.getFeeders().clear();
            info.getFeeders().addAll(noDupFeeders);
        }
    }



    private static Feeder noDupFeedersm(List<Feeder> noDupFeeders, String partCode)
    {
        if (noDupFeeders == null)
        {
            return null;
        }
        for (Feeder feeder : noDupFeeders)
        {
            if (feeder.getKey().startsWith("FB1") && feeder.getPartCode().equals(partCode))
            {
                return feeder;
            }
        }
        return null;
    }



}