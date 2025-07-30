package moredev.common.cls;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.css.sac.InputSource;
import org.w3c.dom.css.CSSRule;
import org.w3c.dom.css.CSSRuleList;
import org.w3c.dom.css.CSSStyleSheet;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.gson.Gson;
import com.more.fw.common.tools.StrKit;
import com.more.mes.util.log.BussLogger;
import com.steadystate.css.parser.CSSOMParser;
import com.steadystate.css.parser.SACParserCSS3;

import moredev.common.cls.print.BarTypeEnum;
import moredev.common.cls.print.JcpLabelModel;
import moredev.common.cls.print.JcpLineModel;
import moredev.common.cls.print.JcpNodeModel;
import moredev.common.cls.print.JcpPageModel;
import moredev.common.cls.print.JcpTableModel;
import moredev.common.cls.print.JcpTableTdModel;
import moredev.common.cls.print.JcpTableTrModel;
import net.bytebuddy.asm.Advice.This;

public class JcpHelper {
	 /**
     * @param
     * @return
     * @title
     * @description 转换html字符串为jcp对象字符串
     * @author caojf
     * @updateTime 2021/2/23 13:49
     * @changelog
     */
	public static String convertHtmlToJcpSerialize(String html) throws IOException {
		
		return convertHtmlToJcpSerialize( html,1, 1);
	}
	 /**
     * @param
     * @return
     * @title
     * @description 转换html字符串为jcp对象字符串
     * @author caojf
     * @updateTime 2021/2/23 13:49
     * @changelog
     */
	public static String convertHtmlToJcpSerialize(String html,double  pixel, double rulerlWidth) throws IOException {
		
		return JSON.toJSONString(convertHtmlToJcp(html,pixel,rulerlWidth),SerializerFeature.DisableCircularReferenceDetect);
	}
	 /**
     * @param
     * @return
     * @title
     * @description
     * @author caojf
     * @updateTime 2021/1/9 13:49
     * @changelog
     */
    public static List<JcpPageModel> convertHtmlToJcp(String html,double  pixel, double rulerlWidth) throws IOException {
    	Logger logging = LoggerFactory.getLogger(This.class);
    	logging.error("准备转换HTML的数据为:"+html);
    	List<JcpPageModel> jcpPageList = new ArrayList<>();
    	try {
    		 //解析html文档
            Document doc = Jsoup.parse(html);
            //获取style标签下的内容
            Elements styleEls = doc.select("style");
            String style = styleEls.get(0).html();

            //css样式对象
            Map cssStyle = getCssStyle(style);
            Elements pageEls = doc.getElementsByClass("jp-page");
            
            for (int i = 0; i < pageEls.size(); i++) {
                Element pageEl = pageEls.get(i);
                String pageIndex = pageEl.attr("id").replace("page", "");
                //初始化打印页面对象
                JcpPageModel jcpPage = new JcpPageModel();
                jcpPage.setPageNo(Integer.parseInt(pageIndex));
                jcpPage.setCssStyle(cssStyle);
                Map pageStyle = getStyleValue(pageEl.attr("style"));
                jcpPage.setWidth(pageStyle.get("width").toString());
                jcpPage.setHeight(pageStyle.get("height").toString());
                double marginTop =0;
                Elements rowEl = pageEl.getElementsByAttributeValueContaining("class","jp-row");
                for (int z = 0; z < rowEl.size(); z++) {
                     Elements colEl = rowEl.get(z).getElementsByAttributeValueContaining("class","jp-col");
                     Map rowStyle =getStyleValue(rowEl.get(z).attr("style"));
                     marginTop =Double.parseDouble(rowStyle.containsKey("margin-top")?rowStyle.get("margin-top").toString().replace("px", "").replace("mm", ""):"1")*rulerlWidth;
                     double colHeight =0;
                     double colWidth=0;
                     double colMarginLeft = 0;
                     for (int k = 0; k < colEl.size(); k++) {
                    	 Map ColStyle =getStyleValue(colEl.get(k).attr("style"));
                    	 colHeight =Double.parseDouble( ColStyle.get("height").toString().replace("px", "").replace("mm", ""))*rulerlWidth;
                    	 colWidth =Double.parseDouble(ColStyle.get("width").toString().replace("px", "").replace("mm", ""))*rulerlWidth;
                    	
                    	 if (ColStyle.containsKey("margin-left")) {
                    		 colMarginLeft=Double.parseDouble( ColStyle.get("margin-left").toString().replace("px", "").replace("mm", ""))*rulerlWidth;
						 }
                    	 Elements itemEls = colEl.get(k).getElementsByAttributeValueContaining("class","jp-comp-");
                    	 for (int j = 0; j < itemEls.size(); j++) {
             	        	Element el = itemEls.get(j);
             	            Object[] classArr = el.classNames().toArray();
             	            if(classArr.length==0) continue;
             	            //元素类型 jp-shape jp-label jp-text jp-barcode jp-image
             	            String elType = classArr[0].toString();
             	            //元素特有css样式类型 jp-comp-
             	            Object[] classTypeArr=Arrays.stream(classArr).filter(x -> x.toString().indexOf("jp-comp-") > -1).toArray();
             	            if(classTypeArr.length==0) continue;
             	            String classType = classTypeArr[0].toString();
             	            //初始化jcp打印元素子节点
                             JcpNodeModel jcpNode = new JcpNodeModel();
                             jcpNode.setType(elType);
                             jcpNode.setCssStyle(getMapByKey(classType, cssStyle));
                           
                             jcpNode.setText(el.text());
                             if (!StrKit.isBlank(StrKit.toString(jcpNode.getCssStyle().get("z-index")))) {
                             	 jcpNode.setzIndex(Integer.parseInt(jcpNode.getCssStyle().get("z-index").toString()));
             				}
                            
                             jcpNode.setNodeClass(classType);
                             if (!elType.equals("jp-table")) {
                                 double width = Double.parseDouble(jcpNode.getCssStyle().get("width").toString().replace("px", ""));
                                 double height = Double.parseDouble(jcpNode.getCssStyle().get("height").toString().replace("px", ""));
                                 jcpNode.setHeight(height);
                                 jcpNode.setWidth(width);
                             }
                             double left = Double.parseDouble(jcpNode.getCssStyle().get("left").toString().replace("px", ""));
                             double top = Double.parseDouble(jcpNode.getCssStyle().get("top").toString().replace("px", ""));
                             left = left+colWidth*k+colMarginLeft*k;
                             top = top+colHeight*z+marginTop*z;
                             jcpNode.setLeft(left);
                             jcpNode.setTop(top);
                             jcpNode.setX(left);
                             jcpNode.setY(-top);
                             jcpPage.addNode(jcpNode);
                             if (elType.equals("jp-image")) {
                                 //获取图片相关信息
                                 String imgSrc = el.getElementsByClass("jp-image-view").get(0).attr("src");
                                 jcpNode.setImageUrl(imgSrc);
                             }
                             if (elType.equals("jp-barcode")) {
                                 //获取条码相关信息
                                 //data-style='type:qr;autofit:true' data-field
                                 Element barEl = el.getElementsByClass("jatools-coder").get(0);
                                 jcpNode.setText(barEl.attr("data-field"));
                                 String dataType = barEl.attr("data-style");
                                 jcpNode.setBarcodeStyle(getStyleValue(dataType));
                                 double width = Double.parseDouble(jcpNode.getCssStyle().get("width").toString().replace("px", ""));
                                 double height = Double.parseDouble(jcpNode.getCssStyle().get("height").toString().replace("px", ""));
                                 jcpNode.setHeight(height);
                                 jcpNode.setWidth(width);
                                 System.out.println("jcpNode.getBarcodeStyle===>"+jcpNode.getBarcodeStyle());
                                 jcpNode.setBarCodeType(getBarcodeType(jcpNode.getBarcodeStyle().get("type").toString()));
                             }
                             if (elType.equals("jp-shape")) {
                                 //获取矩形，线条相关信息
                                 Element shapeEl = el.getElementsByTag("svg").get(0);
                                 String elClass = shapeEl.className();
                                 Element shapeSubEl = shapeEl.getElementsByTag(elClass).get(0);
                                 Attributes attrs = shapeSubEl.attributes();
                                 Map attrMap = new HashMap();
                                 for (Attribute attr : attrs) {
                                     attrMap.put(attr.getKey(), attr.getValue());
                                 }
                                 jcpNode.setSubType(elClass);
                                 jcpNode.setShapeAttribute(attrMap);
                                 if (elClass.equals("rect")) {
                                     //矩形的情况，将矩形分成四条线
                                     double strokeWidth = Double.parseDouble(attrMap.get("stroke-width").toString());
                                     List<JcpLineModel> jcpLineList = convertRectToLine(strokeWidth, jcpNode.getX(), jcpNode.getY(), jcpNode.getHeight(), jcpNode.getWidth());
                                     jcpNode.addLineList(jcpLineList);
                                 }
                                 if (elClass.equals("line")) {
                                     //连线的情况
                                     double strokeWidth = Double.parseDouble(attrMap.get("stroke-width").toString());
                                     JcpLineModel line = new JcpLineModel();
                                     line.setStrokeWidth(strokeWidth);
                                     double x1 = Double.parseDouble(attrMap.get("x1").toString().replace("%", "")) / 100;
                                     double y1 = Double.parseDouble(attrMap.get("y1").toString().replace("%", "")) / 100;
                                     double x2 = Double.parseDouble(attrMap.get("x2").toString().replace("%", "")) / 100;
                                     double y2 = Double.parseDouble(attrMap.get("y2").toString().replace("%", "")) / 100;
                                     line.setStartX(jcpNode.getX() + x1 * jcpNode.getWidth());
                                     line.setStartY(jcpNode.getY() - y1 * jcpNode.getHeight());
                                     line.setEndX(jcpNode.getX() + x2 * jcpNode.getWidth());
                                     line.setEndY(jcpNode.getY() - y2 * jcpNode.getHeight());
                                     jcpNode.addLine(line);
                                 }
                             }
                             if (elType.equals("jp-table")) {
                                 //获取表格相关信息
                                 Element tableEl = el.getElementsByTag("table").get(0);
                                 JcpTableModel jcpTable = new JcpTableModel();
                                 jcpTable.setCssStyle(getStyleValue(tableEl.attr("style")));
                                 Elements trEls = tableEl.select("tr");
                                 Attributes tableAttrs = tableEl.attributes();
                                 Map tableAttrMap = new HashMap();
                                 for (Attribute attr : tableAttrs) {
                                     tableAttrMap.put(attr.getKey(), attr.getValue());
                                 }
                                 jcpTable.setTableAttribute(tableAttrMap);
                                 jcpTable.setShowBorder(el.hasClass("jp-black-border"));
                                 double[] tdWidths = tableEl.select("col").stream().mapToDouble(x -> Double.parseDouble(x.attr("width"))).toArray();
                                 int trIndex = 0;
                                 double _left = 0;
                                 //用于累加不同行td的top
                                 double _top = jcpNode.getTop();
                                 for (Element trEl : trEls) {
                                     Elements tdEls = trEl.select("td");
                                     JcpTableTrModel jcpTr = new JcpTableTrModel();
                                     jcpTr.setCssStyle(getStyleValue(trEl.attr("style")));
                                     jcpTr.setIndex(trIndex);
                                     Attributes trAttrs = trEl.attributes();
                                     Map trAttrMap = new HashMap();
                                     for (Attribute attr : trAttrs) {
                                         trAttrMap.put(attr.getKey(), attr.getValue());
                                     }
                                     jcpTr.setTrAttribute(trAttrMap);
                                     jcpTable.addTr(jcpTr);
                                     int tdIndex = 0;
                                     for (Element tdEl : tdEls) {
                                         JcpTableTdModel jcpTd = new JcpTableTdModel();
                                         jcpTd.setCssStyle(getStyleValue(tdEl.attr("style")));
                                         jcpTd.setIndex(tdIndex);
                                         jcpTd.setText(tdEl.text());
                                         Attributes tdAttrs = tdEl.attributes();
                                         Map tdAttrMap = new HashMap();
                                         for (Attribute attr : tdAttrs) {
                                             tdAttrMap.put(attr.getKey(), attr.getValue());
                                         }
                                         jcpTd.setTdAttribute(tdAttrMap);
                                         jcpTr.addTd(jcpTd);
                                         //绘制表格textlabel
                                         JcpLabelModel jcpLabel = new JcpLabelModel();
                                         String tdElHtml = tdEl.select("span").html().replace("<br>","****br****");
                                         tdEl.select("span").html(tdElHtml);
                                         jcpLabel.setText(tdEl.text().replace("****br****","<br>"));
                                         jcpLabel.setCssStyle(jcpTd.getCssStyle());
                                         jcpLabel.setHeight(Double.parseDouble(jcpTd.getCssStyle().get("height").toString().replace("px", "")));
                                         int colspan = 1, rowspan = 1;
                                         if (tdAttrMap.get("colspan") != null) {
                                             colspan = Integer.parseInt(tdAttrMap.get("colspan").toString());
                                         }
                                         if (tdAttrMap.get("rowspan") != null) {
                                             rowspan = Integer.parseInt(tdAttrMap.get("rowspan").toString());
                                         }
                                         double _width = 0;
                                         //计算label宽度
                                         for (int _i = tdIndex; _i < tdIndex + colspan; _i++) {
                                             _width += tdWidths[_i];
                                         }
                                         jcpLabel.setWidth(_width);
                                         jcpLabel.setTop(_top);
                                         _left = jcpNode.getLeft();
                                         for (int _i = 0; _i < tdIndex; _i++) {
                                             _left += tdWidths[_i];
                                         }
                                         jcpLabel.setLeft(_left);
                                         jcpLabel.setX(_left);
                                         jcpLabel.setY(-_top);
                                         jcpNode.addLabel(jcpLabel);


                                         if (jcpTable.isShowBorder()) {
                                             //绘制表格线框
                                             List<JcpLineModel> jcpLineList = convertRectToLine(1, jcpLabel.getX(), jcpLabel.getY(), jcpLabel.getHeight(), jcpLabel.getWidth());
                                             jcpNode.addLineList(jcpLineList);
                                         }

                                         tdIndex++;
                                     }
                                     _top += Double.parseDouble(trEl.attr("height"));
                                     trIndex++;
                                 }
                                 jcpNode.setText("");
                                 jcpNode.setTable(jcpTable);


                             }
                             if (elType.equals("jp-registration-mark")) {
                                 //获取图片相关信息
                                 String imgSrc = el.getElementsByClass("jp-auto-stretch").get(0).attr("src");
                                 jcpNode.setType("jp-image");
                                 jcpNode.setImageUrl(imgSrc);
                             }
                         }
					}
				}
                
                
                jcpPageList.add(jcpPage);
            }
		} catch (Exception e) {
			logging.error(BussLogger.getStackMsg(e));
			 logging.error("转换HTML异常:",e);
		}
       
        logging.error("转换HTML后的数据为:"+new Gson().toJson(jcpPageList));
        return jcpPageList;
    }

    /**
     * @param
     * @return List<JcpLineModel>
     * @title 转换矩形为四条线段
     * @description
     * @author caojf
     * @updateTime 2021/1/9 11:09
     * @changelog
     */
    public static List<JcpLineModel> convertRectToLine(double strokeWidth, double x, double y, double height, double width) {
        List<JcpLineModel> jcpLineList = new ArrayList<>();
        JcpLineModel leftLine = new JcpLineModel();
        JcpLineModel topLine = new JcpLineModel();
        JcpLineModel rightLine = new JcpLineModel();
        JcpLineModel bottomLine = new JcpLineModel();
        leftLine.setStrokeWidth(strokeWidth);
        topLine.setStrokeWidth(strokeWidth);
        rightLine.setStrokeWidth(strokeWidth);
        bottomLine.setStrokeWidth(strokeWidth);
        leftLine.setStartX(x);
        leftLine.setStartY(y);
        leftLine.setEndX(x);
        leftLine.setEndY(y - height);
        topLine.setStartX(x);
        topLine.setStartY(y);
        topLine.setEndX(x + width);
        topLine.setEndY(y);
        rightLine.setStartX(x + width);
        rightLine.setStartY(y);
        rightLine.setEndX(x + width);
        rightLine.setEndY(y - height);
        bottomLine.setStartX(x);
        bottomLine.setStartY(y - height);
        bottomLine.setEndX(x + width);
        bottomLine.setEndY(y - height);
        jcpLineList.add(leftLine);
        jcpLineList.add(topLine);
        jcpLineList.add(bottomLine);
        jcpLineList.add(rightLine);
        return jcpLineList;
    }

    /**
     * @param
     * @return
     * @title 转换条码类型字符串为枚举
     * @description
     * @author caojf
     * @updateTime 2021/1/9 11:10
     * @changelog
     */
    public static BarTypeEnum getBarcodeType(String type) {
        BarTypeEnum barType = null;
        switch (type) {
            case "code39":
                barType = BarTypeEnum.Code_39;
                break;
            case "code93":
                barType = BarTypeEnum.Code_93;
                break;
            case "2of5":
                barType = BarTypeEnum.Code_2_of_5;
                break;
            case "code128":
                barType = BarTypeEnum.Code_128;
                break;
            case "code128a":
                barType = BarTypeEnum.Code_128A;
                break;
            case "code128b":
                barType = BarTypeEnum.Code_128B;
                break;
            case "code128c":
                barType = BarTypeEnum.Code_128C;
                break;
            case "ean13":
                barType = BarTypeEnum.Ean_13;
                break;
            case "upca":
                barType = BarTypeEnum.UPC_A;
                break;
            case "upce":
                barType = BarTypeEnum.UPC_E;
                break;
            case "rm":
                barType = BarTypeEnum.Royal_Mail_CBC;
                break;
            case "pdf417":
                barType = BarTypeEnum.PDF_417;
                break;
            case "qrcode":
            case "qr":
                barType = BarTypeEnum.QR_Code;
                break;
            case "datamatrix":
                barType = BarTypeEnum.DataMatrix;
                break;
        }
        return barType;
    }

    /**
     * @param
     * @return
     * @title 从MAP集合中筛选出key为传入值的项，并返回新的MAP集合
     * @description
     * @author caojf
     * @updateTime 2021/1/9 11:11
     * @changelog  2021/11/19 19:31 wzy getMapByKey 调整 if条件
     */
    public static Map getMapByKey(String key, Map<String, Map> mMap) {
        Map tempMap = new HashMap();
        for (String k : mMap.keySet()) {
        	String ky[] = k.split("\\.");
        	for (int i = 0; i < ky.length; i++) {
        		//k.indexOf(key) > -1 if 判断调整，
        		//不然会出现 com-page-5 ,com-page-58 时 style 样式混淆
        		if (ky[i].equals(key)) {
                    tempMap = mMap.get(k);
                    break;
                }
			}
            
        }
        return tempMap;
    }

    /**
     * @param
     * @return
     * @title 获取css样式为MAP集合
     * @description
     * @author caojf
     * @updateTime 2021/1/9 11:12
     * @changelog
     */
    public static Map getCssStyle(String style) {
    	Logger logging = LoggerFactory.getLogger(This.class);
        Map<String, Map> mMap = new HashMap<>();
        InputSource source = new InputSource(new StringReader(style));
        CSSOMParser parser = new CSSOMParser(new SACParserCSS3());
        CSSStyleSheet sheet;
		try {
			logging.error("getCssStyle异常:"+style);
			logging.error("getCssStyle异常---------:");
			sheet = parser.parseStyleSheet(source, null, null);
			CSSRuleList rules = sheet.getCssRules();
	        for (int i = 0; i < rules.getLength(); i++) {
	            final CSSRule rule = rules.item(i);
	            String str = rule.getCssText();
	            String key = getStyleKey(str);
	            mMap.put(key, getStyleValue(str));
	        }
		} catch (IOException e) {
			logging.error("getCssStyle异常:"+e.getMessage());
			e.printStackTrace();
		}
        
        return mMap;
    }
    
    /**
     * @param
     * @return
     * @title 获取css样式的选择器名
     * @description
     * @author caojf
     * @updateTime 2021/1/9 11:23
     * @changelog
     */
    public static String getStyleKey(String cssStr) {
        int index = cssStr.indexOf(" {");
        return cssStr.substring(0, index);
    }

    /**
     * @param
     * @return
     * @title 获取css样式的样式MAP集合
     * @description
     * @author caojf
     * @updateTime 2021/1/9 11:23
     * @changelog
     */
    public static Map getStyleValue(String cssStr) {
        int sIndex = cssStr.indexOf(" {");
        String str = "";
        if (sIndex == -1) {
            str = cssStr;
        } else {
            str = cssStr.substring(sIndex).replace("}", "").replace("{", "");
        }
        Map mMap = new HashMap();
        if (!str.trim().equals("")) {
            String[] cssArr = str.split(";");
            for (int i = 0; i < cssArr.length; i++) {
                String[] subArr = cssArr[i].split(":");
                mMap.put(subArr[0].trim(), subArr[1].trim());
            }
        }
        return mMap;
    }
}
