package moredev.productionctrl.technology.materialconfiguration.util.file.juki;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.springframework.web.multipart.MultipartFile;

import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;

import moredev.productionctrl.technology.materialconfiguration.util.filereader.FileRead;

/**
 * @Title JM20
 * @description parse JUKI -CM20 xml files
 * @ClassName XmlParser
 * @author msad013
 * @version 1.0 developer 2017-9-4 created
 * @see XmlParser
 * @since 2017-9-4
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class XmlParser {
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List parseXmlDoc(MultipartFile file) {

        List<FeederItem> resList = null;
        try {
            FileRead fileRead = new FileRead();
            String xmlStr = fileRead.readAllText(file.getInputStream());
            Document document = DocumentHelper.parseText(xmlStr);
            Attribute attribute;
            String numText = null;
            // root.get
            List<Element> infos = document.selectNodes("//Model//Compo/CompoBasic");

            FeederItem feederItem = new FeederItem();
            List<FeederItem> compoBasicList = new ArrayList<FeederItem>();// 存放CompoName
            Iterator it = infos.iterator();
            while (it.hasNext()) {
                feederItem = new FeederItem();
                Element elm = (Element) it.next();
                Element elmN = elm.element("CompoName");

                feederItem.setComponentName(elmN.getText());
                // elm.getParent().elementText("PackageData");
                elmN = elm.getParent().element("PackageData").element("PackageInfo").element("Tape").element(
                        "Kind");

                feederItem.setType(elmN.getText());
                compoBasicList.add(feederItem);

            }

            List<FeederItem> placeList = new ArrayList<FeederItem>();
            infos = document.selectNodes("//Core//Place");
            it = infos.iterator();
            while (it.hasNext()) {
                feederItem = new FeederItem();
                Element elm = (Element) it.next();
                attribute = elm.attribute("num");
                if (attribute == null) {
                    continue;
                }
                numText = attribute.getText();
                if (StrKit.isEmpty(numText)) {
                    continue;
                }
                Element elmN = elm.element("CompoName");
                feederItem.setComponentName(elmN.getText());
                Element elmP = elm.element("PlaceId");
                feederItem.setLocation(elmP.getText());
                placeList.add(feederItem);
            }

            List<FeederItem> feederList = new ArrayList<FeederItem>();
            infos = document.selectNodes("//Machine//Feeder");
            it = infos.iterator();
            while (it.hasNext()) {
                feederItem = new FeederItem();
                Element elm = (Element) it.next();
                attribute = elm.attribute("num");
                if (attribute == null) {
                    continue;
                }
                numText = attribute.getText();
                if (StrKit.isEmpty(numText)) {
                    continue;
                }
                Element elmN = elm.element("CompoName");
                feederItem.setComponentName(elmN.getText());

                elmN = elm.element("Bank");
                feederItem.setTable(elmN.getText());

                elmN = elm.element("HoleNo");
                attribute = elmN.attribute("no");
                String no = attribute.getText();
                feederItem.setStationNo(NumberKit.toInteger(no));
                feederList.add(feederItem);

            }

            resList = elementFeederList(compoBasicList, placeList, feederList);

            List<FeederItem> mtsList = new ArrayList<FeederItem>();
            infos = document.selectNodes("//Machine//MTS");
            it = infos.iterator();

            while (it.hasNext()) {
                feederItem = new FeederItem();
                Element elm = (Element) it.next();
                attribute = elm.attribute("num");
                if (attribute == null) {
                    continue;
                }
                numText = attribute.getText();
                if (StrKit.isEmpty(numText)) {
                    continue;
                }
                Element elmN = elm.element("CompoName");
                feederItem.setComponentName(elmN.getText());
                feederItem.setTable("5");
                elmN = elm.element("TrayBaseNo");
                attribute = elmN.attribute("no");
                String no = attribute.getText();
                feederItem.setStationNo(NumberKit.toInteger(no));
                feederItem.setType("Tray");
                mtsList.add(feederItem);
            }
            if (mtsList != null && !mtsList.isEmpty()) {
                resList.addAll(elementMtsList(placeList, mtsList));
            }

            // listNodes(root);
            /*
             * root.getName();//当前节点的名称 List nodes=root.element("Model").elements("Compo"); for(Iterator
             * it=nodes.iterator();it.hasNext();){ Element elm=(Element) it.next(); Attribute attribute=
             * elm.attribute("num"); String numText=attribute.getText(); }
             */

        } catch (DocumentException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return resList;
    }

    /**
     * get Feeder
     *
     * @param compoBasicList
     * @param placeList
     * @param feederList
     * @return
     */
    public List elementFeederList(List<FeederItem> compoBasicList, List<FeederItem> placeList,
                                  List<FeederItem> feederList)
    {
        List<FeederItem> resList = new ArrayList<FeederItem>();
        String ComponentName = null;
        for (FeederItem feederItem : feederList)
        {
            ComponentName = feederItem.getComponentName();
            for (FeederItem feederItem1 : placeList)
            {
                if (ComponentName.equals(feederItem1.getComponentName()))
                {
                    if (StrKit.isEmpty(feederItem.getLocation()))
                    {
                        feederItem.setLocation(feederItem1.getLocation());
                    }
                    else
                    {
                        feederItem.setLocation(feederItem.getLocation() + "," + feederItem1.getLocation());
                    }
                    // break;
                }
            }

            for (FeederItem feederItem2 : compoBasicList)
            {
                if (ComponentName.equals(feederItem2.getComponentName()))
                {
                    feederItem.setType(feederItem2.getType());
                    break;
                }
            }

            resList.add(feederItem);

        }
        return resList;

    }

    /**
     * get MTS(Tray)
     *
     * @param placeList
     * @param mtsList
     * @return
     */
    public List elementMtsList(List<FeederItem> placeList, List<FeederItem> mtsList)
    {
        List<FeederItem> resList = new ArrayList<FeederItem>();
        String ComponentName = null;
        for (FeederItem feederItem : mtsList)
        {
            ComponentName = feederItem.getComponentName();
            for (FeederItem feederItem1 : placeList)
            {
                if (ComponentName.equals(feederItem1.getComponentName()))
                {
                    if (StrKit.isEmpty(feederItem.getLocation()))
                    {
                        feederItem.setLocation(feederItem1.getLocation());
                    }
                    else
                    {
                        feederItem.setLocation(feederItem.getLocation() + "," + feederItem1.getLocation());
                    }
                    // break;
                }
            }

            resList.add(feederItem);

        }
        return resList;

    }

}
