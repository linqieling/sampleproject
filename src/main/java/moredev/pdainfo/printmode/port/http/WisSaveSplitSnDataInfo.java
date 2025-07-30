
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.DisableSysTransaction;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.print.PrintHelper;
import moredev.common.cls.JcpHelper;
import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.print.WisPdaSaveSplitCodeInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * wispda保存拆分打印
 *
 * @author 李长斌
 * 2023-02-06
 */
public class WisSaveSplitSnDataInfo implements IHttpService<Object> {

	private static final Logger LOGGER = LoggerFactory.getLogger(WisSaveSplitSnDataInfo.class);

	@DisableSysTransaction
    @Override
    public Object exeFunc(IHttpServiceContext context) {
		LOGGER.info("[保存拆分打印]  ---------进入保存拆分打印------------");

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        MessageSource source = ServiceFacade.getMessageSource();
        // 返回map对象
        Map<String, String> result = new HashMap<String, String>();
        // 用户名
        String name = context.getRequest().getParameter("name");

        String resData = null;// 返回数据
        String languageType = context.getRequest().getParameter("languageType");

        String loginName = StrKit.toString(context.getRequest().getParameter("name"));
        String dataAuth = StrKit.toString(context.getRequest().getParameter("dataAuth"));
        String labelId = StrKit.toString(context.getRequest().getParameter("labelId"));// 标签模板ID
        String itemSn = StrKit.toString(context.getRequest().getParameter("itemSn"));// 物料SN
        // 1、条码重打 2、拆分打印 3、清单打印
        // String type = StringUtils.toString(request.getParameter("type"));
        //拆分数量
        String splitNum = StrKit.toString(context.getRequest().getParameter("splitNum"));//
        //拆分张数
        String diskNum = StrKit.toString(context.getRequest().getParameter("diskNum"));//
        String splitFlag = StrKit.toString(context.getRequest().getParameter("splitFlag"));//
        String pixelmm = StrKit.toString(context.getRequest().getParameter("pixel"));//
        double pixel = StrKit.isBlank(pixelmm) ? 1.0 : Double.valueOf(pixelmm);
        boolean res = true;
        StringBuffer message = new StringBuffer();
        if (StrKit.isBlank(languageType) || StrKit.isBlank(loginName) || StrKit.isBlank(dataAuth)
                || StrKit.isBlank(labelId) || StrKit.isBlank(itemSn) || StrKit.isBlank(splitFlag)
                || StrKit.isBlank(splitNum) || StrKit.isBlank(diskNum)) {
            return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("参数错误", "pda_info"));
        }
        List<String> fileTxtList = new ArrayList<String>();
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus status = null;
        try {
            status = transactionManager.getTransaction();
            String userId = "";
            String userName = "";
            List<Map<String, Object>> listUser = DataBaseUtils.getUserInfo(loginName);
            if (listUser.size() > 0) {
                userId = listUser.get(0).get("ID").toString();
                userName = listUser.get(0).get("NAME").toString();
            }
            List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
            Map<String, Object> map = new HashMap<String, Object>();
            WisPdaSaveSplitCodeInfo savesplitcodeinfo = new WisPdaSaveSplitCodeInfo();
            // Map<String,Object> map =savereprintcodeinfo.getLabelDetailInfo(labelId,
            // itemCode, itemSn, dataAuth, userId, userName, itemNum, type, labelVal);
            Map<String, Object> resultMap = savesplitcodeinfo.getLebList(itemSn, dataAuth, userId, labelId,
                    diskNum, splitNum, splitFlag, daoSupport);
			LOGGER.info("[保存拆分打印]  ---------resultMap获取完毕：------------"+resultMap);

			if (resultMap == null || resultMap.size() == 0) {
                transactionManager.rollback(status);
                return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("保存数据错误", "pda_info"));
            }
            String resultmsg = resultMap.get("result").toString();
            if (resultmsg.startsWith("NG:")) {
                transactionManager.rollback(status);
                return Result.fail(ResponseCode.BAD_REQUEST, resultmsg.substring(3));
            }
            map = (Map<String, Object>) resultMap.get("map");
			LOGGER.info("[保存拆分打印]  ---------map：------------"+map);
			list = (List<Map<String, Object>>) resultMap.get("list");
			LOGGER.info("[保存拆分打印]  ---------list：------------"+list);
			map.remove("resultList");
            // map.put("resultList", list);
            // 20210310 csj
            List<Map<String, Object>> resultlist = new ArrayList<Map<String, Object>>();
            Map<String, Object> printMap = new HashMap<String, Object>();
            // 获取模板类型
            String sql3 = "SELECT T.*  FROM T_CO_LABEL_TEMPLATE T WHERE T.ID=?  ";
            Map<String, Object> itemMap = daoSupport.queryForMap(sql3, new Object[]{labelId});
            String labelType = "";
            String labelCss = "";
            String labelWidth = "";
            String labelLength = "";
            String lWidth = "";
            String lLength = "";
            String labelRow = "";
            String labelCol = "";
            String verticalSpacing = "";
            String horizontalSpacing = "";
            String isDocFlag = "";
            String rulerWidth = "";
            String rotateType = "";
            if (itemMap != null) {
                labelType = StrKit.isBlank(itemMap.get("LABEL_TYPE").toString()) ? ""
                        : StrKit.toString(itemMap.get("LABEL_TYPE"));
                labelCss = StrKit.isBlank(itemMap.get("LABELCSS").toString()) ? ""
                        : StrKit.toString(itemMap.get("LABELCSS"));
                labelWidth = itemMap.get("LABEL_WIDTH") == null ? ""
                        : StrKit.toString(itemMap.get("LABEL_WIDTH"));
                labelLength = itemMap.get("LABEL_LENGTH") == null ? ""
                        : StrKit.toString(itemMap.get("LABEL_LENGTH"));
                lWidth = itemMap.get("L_WIDTH") == null ? "" : StrKit.toString(itemMap.get("L_WIDTH"));
                lLength = itemMap.get("L_LENGTH") == null ? "" : StrKit.toString(itemMap.get("L_LENGTH"));
                labelRow = itemMap.get("LABEL_ROW") == null ? ""
                        : StrKit.toString(itemMap.get("LABEL_ROW"));
                labelCol = itemMap.get("LABEL_COL") == null ? ""
                        : StrKit.toString(itemMap.get("LABEL_COL"));
                verticalSpacing = itemMap.get("VERTICAL_SPACING") == null ? ""
                        : StrKit.toString(itemMap.get("VERTICAL_SPACING"));
                horizontalSpacing = itemMap.get("HORIZONTAL_SPACING") == null ? ""
                        : StrKit.toString(itemMap.get("HORIZONTAL_SPACING"));
                isDocFlag = StrKit.isBlank((String) itemMap.get("DOC_FLAG")) ? ""
                        : StrKit.toString(itemMap.get("DOC_FLAG"));
                rulerWidth = itemMap.get("RULERL_WIDTH") == null ? ""
                        : StrKit.toString(itemMap.get("RULERL_WIDTH"));
                rotateType = itemMap.get("rotate_type") == null ? "0" : StrKit.toString(itemMap.get("rotate_type"));

            }
            if (list != null) {
				LOGGER.info("[保存拆分打印]  ---------list != null------------");
				LOGGER.info("[保存拆分打印]  ---------labelType：------------"+labelType);
				if ("2".equals(labelType)) {
                    // 新模板
                    int count = 0;
                    Map<String, Object> labMap = new HashMap<String, Object>();
                    List<Map> leblist = new ArrayList<Map>();
                    List<String> itemSnList = new ArrayList<String>();
                    // 从list获取
                    for (int i = 0; i < list.size(); i++) {
                        if (list.get(i) != null) {
                            itemSnList.add(list.get(i).get("_KEY") == null ? ""
                                    : StrKit.toString(list.get(i).get("_KEY")));
                        }
                    }
                    PrintHelper PrintHelper = new PrintHelper();
                    for (int i = 0; i < itemSnList.size(); i++) {
                        Map<String, Object> labelMap = PrintHelper.getLabelDetailInfo(labelId,
                                itemSnList.get(i), dataAuth, loginName);
                        if (labelMap == null || labelMap.size() == 0) {
                            transactionManager.rollback(status);
                            return Result.fail(ResponseCode.BAD_REQUEST, "未找到模板打印的数据");
                        }
                        List<Map> list1 = (List<Map>) labelMap.get("resultList");

                        if (list1 == null || list1.size() == 0) {
                            transactionManager.rollback(status);
                            return Result.fail(ResponseCode.BAD_REQUEST, "未找到模板打印的数据");
                        }

                        if (count == 0) {
                            labMap = labelMap;
                            leblist = list1;
                            count++;
                        } else {
                            leblist.add(list1.get(0));
                        }
                    }
                    Map<String, Object> getHtmlMap = new HashMap<String, Object>();
                    Map<String, Object> tempMap = new HashMap<String, Object>();
                    tempMap.put("LABELCSS", labelCss);
                    tempMap.put("label_width", labelWidth);
                    tempMap.put("label_length", labelLength);
                    tempMap.put("l_width", lWidth);
                    tempMap.put("l_length", lLength);
                    tempMap.put("label_row", labelRow);
                    tempMap.put("label_col", labelCol);
                    tempMap.put("vertical_spacing", verticalSpacing);
                    tempMap.put("horizontal_spacing", horizontalSpacing);
                    tempMap.put("IS_DOC_FLAG", isDocFlag);
                    tempMap.put("rotate_type", rotateType);
                    getHtmlMap.put("labelData", tempMap);
                    getHtmlMap.put("subList", null);
                    getHtmlMap.put("resultList", leblist);
                    tempMap.put("rulerl_width", (StrKit.isBlank(rulerWidth) ? 1.0 : "" + (Double.valueOf(rulerWidth) / 100)));
                    ScmTempPrint scmTempPrint = new ScmTempPrint();
                    Map<String, Object> generateHtmlMap = scmTempPrint.generateHtml(getHtmlMap, 1, 0, "2");
                    List<String> printStringList = getHtml(generateHtmlMap);
                    fileTxtList = getHtmlTxt(generateHtmlMap, pixel, StrKit.isBlank(rulerWidth) ? 1.0 : Double.valueOf(rulerWidth));
                    if (printStringList != null && printStringList.size() != 0) {
                        map.put("LABELCSS", printStringList);
                    } else {
                        map.put("LABELCSS", "");
                    }
                } else {
                    map.put("resultList", list);
                }
            }
            map.put("labelType", labelType);
            map.put("ruler_width", rulerWidth);
            Map<String, Object> maps = CommonMethod.saveFileUrl(map, "/fs/public", "/buss/comp/temp/printer", fileTxtList, context);

            if (maps.get("falseMsg") != null) {
                transactionManager.rollback(status);
                return Result.fail(ResponseCode.SERVER_ERROR, maps.get("falseMsg"));
            }

            List<String> pathList = (List<String>) maps.get("fileList");
            map.put("photo", pathList);
            map.put("contents", list);
            transactionManager.commit(status);
            return Result.success(map);
        } catch (Exception e) {
            transactionManager.rollback(status);
//					  Logger logging = LoggerFactory.getLogger(This.class);
//					  logging.error("打印异常:" + this.getClass(), e);
            return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("打印异常:", "pda_info") + (e.toString() == null ? "" : e.toString()));
        }
    }

    public List<String> getHtml(Map<String, Object> map) {
        List<String> bodyList = (List<String>) map.get("bodyInfo");
        List<String> infoList = new ArrayList<String>();
        try {
            for (int i = 0; i < bodyList.size(); i++) {
                StringBuffer out = new StringBuffer();

                out.append("<html>");
                out.append("<head>");//
                out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
                out.append("<title>jatoolsPrinter打印</title>");//
                out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
                //out.append("<style>");
                out.append(map.get("styleInfo"));
                //out.append("</style>");
                out.append("</head>");
                out.append("<body style=\"margin:0;\">");
                out.append(bodyList.get(i));
                out.append("</body></html>");
                String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());

                infoList.add(returnStr);
            }
        } catch (IOException e) {
            Result.fail(ResponseCode.BAD_REQUEST, "getHtml异常:" + (e.toString() == null ? "" : e.toString()));
        }
        return infoList;
    }

    public List<String> getHtmlTxt(Map<String, Object> map, double pixel, double rulerlWidth) {
        List<String> bodyList = (List<String>) map.get("bodyInfo");
        List<String> infoList = new ArrayList<String>();
        try {
            for (int i = 0; i < bodyList.size(); i++) {
                StringBuffer out = new StringBuffer();

                out.append("<html>");
                out.append("<head>");//
                out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
                out.append("<title>jatoolsPrinter打印</title>");//
                out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
                //out.append("<style>");
                out.append(map.get("styleInfo"));
                //out.append("</style>");
                out.append("</head>");
                out.append("<body style=\"margin:0;\">");
                double scale = pixel / (rulerlWidth / 100);
                out.append("<div style=\"transform-origin:0 0;transform: scale(" + scale + ")\">");
                out.append(bodyList.get(i));
                out.append("</div>");
                out.append("</body></html>");
                //String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
                //List<String> list = new ArrayList<String>();
                //list.add(out.toString());
                //System.out.println(out.toString());
                infoList.add(out.toString());
                //System.out.println(returnStr);
                //infoList.add(returnStr);
            }
        } catch (Exception e) {
            Result.fail(ResponseCode.BAD_REQUEST, "getHtmlTxt异常:" + (e.toString() == null ? "" : e.toString()));
        }
        return infoList;
    }
}
