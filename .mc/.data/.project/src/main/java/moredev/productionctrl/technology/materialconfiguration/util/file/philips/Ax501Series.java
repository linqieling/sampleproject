package moredev.productionctrl.technology.materialconfiguration.util.file.philips;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Node;
import org.springframework.web.multipart.MultipartFile;

import moredev.productionctrl.technology.materialconfiguration.util.datatable.CommPub;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.FeedTable;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.Feeder;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.ResultInfo;
import moredev.productionctrl.technology.materialconfiguration.util.file.juki.FeederItem;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.FileRead;

/**
 * @Title
 * @description Ax501
 * @ClassName Ax501Series
 * @author msad013
 * @version 1.0 developer 2017-9-13 created
 * @see Ax501Series
 * @since 2017-9-13
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class Ax501Series {
    public static ResultInfo anylizeResult(MultipartFile file)
    {
        ResultInfo info = new ResultInfo();
        FeedTable table = anylize(file, info);
        if (table != null)
        {
            info.getFeedTables().add(table);
        }
        return info;
    }

    private static FeedTable anylize(MultipartFile file, ResultInfo resinfo)
    {

        List<FeederItem> resList = null;
        Document document;
        try{
            FileRead fileRead = new FileRead();
            String xmlStr = fileRead.readAllText(file.getInputStream());
            document = DocumentHelper.parseText(xmlStr);

            Node PCBName = document.selectSingleNode("//PCB/Characteristics/PCBName");
            List<Node> ppmActions = document.selectNodes("//PpmActions");
            List<Node> sections = document.selectNodes("//Setup/Section");
            if (PCBName == null || sections == null || ppmActions == null)
            {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            FeedTable feedTable = new FeedTable();
            List<PpmActionInfo> chips = new ArrayList<PpmActionInfo>();
            setLot(PCBName, feedTable);
            setChip(ppmActions, chips);
            setFeederTable(sections, feedTable, chips);
            resinfo.setRes("OK:" + "文件解析成功");
            return feedTable;
        }
        catch (DocumentException e)
        {
            resinfo.setRes("NG:" + "解析的文件格式不正确");
            e.printStackTrace();
        }
        catch (Exception e)
        {
            resinfo.setRes("NG:" + "解析的文件格式不正确");
            e.printStackTrace();
        }

        return null;
    }

    /**
     * 料站表数据
     *
     * @param nodes
     * @param info
     * @param chips
     */
    private static void setFeederTable(List<Node> nodes, FeedTable info, List<PpmActionInfo> chips)
    {
        if (nodes != null)
        {
            String table = null;
            List<Node> feederNodesList = null;
            List<Node> ppmNodeList = null;
            List<PpmInfo> ppmList = null;
            PpmInfo ppmInfo = null;
            List<Node> feederPosList = null;
            String subSlot = null;
            String partNum = null;
            String realSubSlot = null;
            String slot = null;
            String feedType = null;
            List<Node> laneNodeList = null;
            List<PpmInfo> currFeederPpm = null;
            String key = null;
            Feeder feeder = null;
            List<PpmActionInfo> PpmActionInfoList = null;
            List<String> chip = null;
            for (Node section : nodes)
            {
                table = section.selectSingleNode("SectionNum").getText();
                feederNodesList = section.selectNodes("Trolley/Feeder");
                ppmNodeList = section.selectNodes("Ppm");
                ppmList = new ArrayList<PpmInfo>();
                if (ppmNodeList != null)
                {
                    for (Node ppmNode : ppmNodeList)
                    {
                        ppmInfo = new PpmInfo();
                        ppmInfo.setPpmPos(ppmNode.selectSingleNode("PpmPos").getText());
                        ppmInfo.setSectionNum(table);
                        feederPosList = ppmNode.selectNodes("ReachableFeeders/FeederPos");
                        for (Node feederPosNode : feederPosList)
                        {
                            ppmInfo.getFeederPos().add(feederPosNode.getText());
                        }
                        ppmList.add(ppmInfo);
                    }
                }

                if (feederNodesList != null)
                {
                    for (Node feederNode : feederNodesList)
                    {
                        slot = feederNode.selectSingleNode("FeederPos").getText();
                        feedType = feederNode.selectSingleNode("FeederType").getText();
                        laneNodeList = feederNode.selectNodes("Lane");
                        if (laneNodeList != null)
                        {
                            currFeederPpm = findAllppmList(ppmList, slot);

                            for (Node laneNode : laneNodeList)
                            {
                                subSlot = laneNode.selectSingleNode("LaneNum").getText();
                                partNum = laneNode.selectSingleNode("PartNum").getText();
                                realSubSlot = subSlot;
                                if (feedType.startsWith("ITF")) // ITF单通道
                                {
                                    subSlot = "A";
                                }
                                else
                                // TTF 双通道
                                {
                                    if ("2".equals(subSlot))
                                    {
                                        subSlot = "R";
                                    }
                                    else
                                    {
                                        subSlot = "L";
                                    }
                                }
                                key = table + "_" + slot + "_" + subSlot;
                                feeder = CommPub.containKey(info.getFeeders(), key);
                                if (feeder == null)
                                {
                                    feeder = new Feeder();
                                    feeder.setMachine("AX501");
                                    feeder.setKey(key);
                                    feeder.setPartCode(partNum);
                                    feeder.setTable(table);
                                    feeder.setSlot(slot);
                                    feeder.setSubSlot(subSlot);
                                    info.getFeeders().add(feeder);
                                }
                                if (currFeederPpm != null)
                                {
                                    for (PpmInfo ppm : currFeederPpm)
                                    {
                                        PpmActionInfoList = findAllPpmPos(chips, ppm.getPpmPos(), slot, realSubSlot);
                                        chip = selectElRefList(PpmActionInfoList);
                                        if (chip != null && !chip.isEmpty())
                                        {
                                            feeder.getChips().addAll(chip);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static List<String> selectElRefList(List<PpmActionInfo> PpmActionInfoList)
    {
        List<String> chip = new ArrayList<String>();
        for (PpmActionInfo info : PpmActionInfoList)
        {
            chip.add(info.getElRef());
        }
        return chip;
    }

    private static List<PpmInfo> findAllppmList(List<PpmInfo> ppmList, String slot)
    {
        if (ppmList == null)
        {
            return null;
        }
        List<PpmInfo> ppmInfos = new ArrayList<PpmInfo>();
        for (PpmInfo ppmInfo : ppmList)
        {
            if (ppmInfo.getFeederPos().contains(slot))
            {
                ppmInfos.add(ppmInfo);
            }

        }
        return ppmInfos;
    }

    private static List<PpmActionInfo> findAllPpmPos(List<PpmActionInfo> chips, String PpmPos,
                                                     String slot, String realSubSlot)
    {
        if (chips == null)
        {
            return null;
        }
        List<PpmActionInfo> ppmActionInfos = new ArrayList<PpmActionInfo>();
        for (PpmActionInfo ppmActionInfo : chips)
        {
            if (PpmPos.equals(ppmActionInfo.getPpmPos()) && slot.equals(ppmActionInfo.getFeederPos())
                    && realSubSlot.equals(ppmActionInfo.getLane()))
            {
                ppmActionInfos.add(ppmActionInfo);
            }
        }
        return ppmActionInfos;
    }

    private static void setChip(List<Node> ppmActions, List<PpmActionInfo> chips)
    {
        String ppmPos = null;
        List<Node> indexNodeList = null;
        String ElRef = null;
        String FeederPos = null;
        String LaneNum = null;
        PpmActionInfo info = null;
        List<Node> pickNodeList =null;
        for (Node ppmActionNode : ppmActions)
        {
            ppmPos = ppmActionNode.selectSingleNode("PpmPos").getText();
            indexNodeList = ppmActionNode.selectNodes("Index");
            for (Node indexNode : indexNodeList)
            {
                pickNodeList = indexNode.selectNodes("Pick");
                for (Node pickNode : pickNodeList)
                {
                    ElRef = pickNode.selectSingleNode("Cmp/ElRef").getText();
                    FeederPos = pickNode.selectSingleNode("FeederPos").getText();
                    LaneNum = pickNode.selectSingleNode("LaneNum").getText();
                    info = new PpmActionInfo();
                    info.setLane(LaneNum);
                    info.setFeederPos(FeederPos);
                    info.setPpmPos(ppmPos);
                    ElRef = CommPub.convertElRef(ElRef);
                    info.setElRef(ElRef);
                    chips.add(info);
                }
            }
        }
    }

    @SuppressWarnings("unused")
    private static void setLot(Node node, FeedTable info)
    {
        if (node != null)
        {
            info.setLot(node.getText());
            info.setLane(0);
        }
    }

}
