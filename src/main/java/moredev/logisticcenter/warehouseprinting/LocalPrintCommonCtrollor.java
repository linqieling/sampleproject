package moredev.logisticcenter.warehouseprinting;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.split.PrintLog;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.template.dao.BussCodePrintDao;
import com.more.mes.common.utils.print.PrintHelper;

import moredev.common.cls.ScmTempPrint;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import net.bytebuddy.asm.Advice.This;

@RestController
@RequestMapping("/webmvc/api/warehouseprinting/localprint")
public class LocalPrintCommonCtrollor {
	private Logger logging = LoggerFactory.getLogger(This.class);
	/**
	 * @Description: 根据关联单号获得物料清单
	 * @param @param  docNo
	 * @param @return 参数
	 * @return List<WmsStockInfo> 返回类型
	 * @author chs
	 * @date 2022年11月28日
	 */
	private final Log log = LogFactory.getLog(This.class);



	@PostMapping("/localPrint")
	@ResponseBody
	public <T> T localPrint() {

		String jsnStr = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(jsnStr);
		DaoSupport daoSupport = HttpRequestContextHolder.getHttpRequestContext().getDaoSupport();
		String itemSn = jsonObject.optString("itemSn");
		String itemCode = jsonObject.optString("itemCode");
		String itemNum = jsonObject.optString("itemNum");// 1
		String addType = jsonObject.optString("addType");
		String labelId = jsonObject.optString("labelId");
		String labelVal = jsonObject.optString("labelVal");
		String labelInfo = jsonObject.optString("labelInfo");
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			String splitSource = "1";
			BussTemplateDao bussTemplateDao = new BussTemplateDao();
			Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, itemSn, dataAuth, addType,
					null);
			if (addType.equals("3")) {
				JSONArray optJSONArray = jsonObject.optJSONArray("labelInfo");
				labelDetailInfo.put("resultList", optJSONArray);
			}
			// 标签子集数据
			List<Map<String, Object>> subList = new ArrayList<Map<String, Object>>();

			// 模板是否是清单打印
			Map<String, Object> temMap = (Map<String, Object>) labelDetailInfo.get("labelData");
			String isDocFlag = StrKit.toString(temMap.get("DOC_FLAG"));
			if ("Y".equals(isDocFlag)) {
				// 数据项数据
				List<Map<String, Object>> resultList = (List<Map<String, Object>>) labelDetailInfo.get("resultList");
				// 获取子集数据源
				List<Map<String, Object>> moreSourceByScm = bussTemplateDao.getMoreSourceByScm(labelId, dataAuth);
				String identicalKey;
				if (null != moreSourceByScm && moreSourceByScm.size() > 0) {
					// 获取自己数据源的sql语句
					String sqlText;
					PrintHelper helper = new PrintHelper();
					for (Map<String, Object> map : resultList) {
						for (Entry<String, Object> entry : map.entrySet()) {
							// 单个标签子集数据
							Map<String, Object> subMap = new HashMap<String, Object>();
							for (Map<String, Object> subsetMap : moreSourceByScm) {
								// 获取数据项名称
								String dataItemsName = StrKit.toString(subsetMap.get("DATA_ITEMS_NAME"));
								if (entry.equals(dataItemsName)) {
									// 获取查询sql
									sqlText = StrKit.toString(subsetMap.get("SQL_TEXT"));
									// 获取
									// 获取打印数据-子集数据源信息
									List<Map<String, Object>> subLabelInfo = bussTemplateDao.getSubLabelInfo(labelId,
											sqlText, StrKit.toString(entry.getValue()),
											subsetMap.get("DATA_ITEMS_ALIAS").toString(), dataAuth);
									subMap.put(entry.getKey(), subLabelInfo);
									subMap.put("maxCount", subLabelInfo.size());
									subMap.put("minCount", 0);
									break;
								}
							}
							subList.add(subMap);
						}
					}
				}
			}
			labelDetailInfo.put("subList", subList);
			ScmTempPrint scmTempPrint = new ScmTempPrint();
			resMap = scmTempPrint.generateHtml(labelDetailInfo, 0, 0);
			Map<String, Object> saveLabelDetailInfo = this.saveLabelDetailInfo(labelId, itemCode, itemSn, dataAuth,
					userId, itemNum, addType, labelVal, splitSource, daoSupport);
			String code = StrKit.toString(saveLabelDetailInfo.get("code"));
			if ("200".equals(code)) {
				return (T) resMap;
			} else {
				return (T) Result.fail("打印失败");
			}
		} catch (Exception e) {
			// TODO: handle exception
			log.error("打印失败" + e.getMessage());
			return (T) Result.fail("打印失败");
		}

	}
	/**
	 * 保存scm打印保存
	 */
	public Map<String, Object> saveLabelDetailInfo(String labelId, String itemCode, String itemSn, String dataAuth,
			String userId, String itemNum, String addType, String labelVal, String splitSource, DaoSupport daoSupport) {
		UserDetail user = ServiceFacade.getUserDetailService().getUserDetail(userId);
		Map<String, Object> labelMap = new HashMap<String, Object>();
		BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
		try {
			String id = IdKit.randomUUID().replaceAll("-", "");
			PrintLog printLog = new PrintLog();
			printLog.setDataAuth(dataAuth);
			printLog.setCreateUser(userId);
			printLog.setId(id);
			printLog.setPrintSource("1");
			printLog.setPrintType(addType);
			printLog.setTemplateId(labelId);
			printLog.setItemSn(itemSn);
			if (!StringUtils.isBlank(itemNum)) {
				BigDecimal tempNum = new BigDecimal(itemNum);
				printLog.setItemQty(tempNum);
			}
			printLog.setPrintConteent(labelVal);
			printLog.setItemCode(itemCode);
			printLog.setPrintConteent(labelVal);
			daoSupport.insert(printLog);
			if (StringUtils.isNotBlank(itemSn)) {
				CoItemSnLog coItemSnLog = new CoItemSnLog();
				coItemSnLog.setDataAuth(dataAuth);
				coItemSnLog.setCreateUser(userId);
				coItemSnLog.setCreateTime(new Date());
//				coItemSnLog.setId(IdKit.randomUUID().replaceAll("-", ""));
				coItemSnLog.setId(id);
				coItemSnLog.setItemSn(itemSn);
				if (!StringUtils.isBlank(itemNum)) {
					BigDecimal tempNum = new BigDecimal(itemNum);
					coItemSnLog.setItemQty(tempNum);
				}

				coItemSnLog.setEmpName(user.getName() + "(" + user.getLoginName() + ")");
				coItemSnLog.setOperateType(addType);
				if ("2".equals(splitSource)) {
					coItemSnLog.setOperateType("本地标签打印");
				} else if ("1".equals(addType)) {
					coItemSnLog.setOperateType("本地标签打印重打");
				} else if ("2".equals(addType)) {
					coItemSnLog.setOperateType("拆分打印");
				} else if ("3".equals(addType)) {
					coItemSnLog.setOperateType("自定义打印");
				} else if ("4".equals(addType)) {
					coItemSnLog.setOperateType("清单打印");
				} else {
					coItemSnLog.setOperateType(addType);
				}
				coItemSnLog.setItemCode(itemCode);
				coItemSnLog.setMemo("WEB端打印");

				List<WmsMidItem> wmsMidItemList = daoSupport.queryForBeanList(
						"select * from t_wms_mid_item where item_sn=? and data_auth = ? ",
						new Object[] { itemSn, dataAuth }, WmsMidItem.class);
				WmsMidItem wmsMidItem = null;
				if (null != wmsMidItemList && wmsMidItemList.size() > 0) {
					wmsMidItem = wmsMidItemList.get(0);
				}
				if (wmsMidItem != null) { 
					coItemSnLog.setDeptId(StrKit.toString(wmsMidItem.getDeptId()));
					coItemSnLog.setItemQty(wmsMidItem.getItemQty());
					// 保存物料SN操作记录表
					coItemSnLog.setDocNo(StrKit.toString(wmsMidItem.getDocNo()));
					coItemSnLog.setItemId(StrKit.toString(wmsMidItem.getItemCodeId()));
				} else {
					List<Map<String, Object>> tempList = new ArrayList<Map<String, Object>>();
					tempList = bussCodePrintDao.getWmsStockInfo(itemSn, dataAuth);
					if ((tempList != null) && tempList.size() > 0) { 
						coItemSnLog.setDeptId(StrKit.toString(tempList.get(0).get("DEPT_ID")));
						coItemSnLog.setItemQty(new BigDecimal(StrKit.toString(tempList.get(0).get("ITEM_QTY"))));
						// 保存物料SN操作记录表
						coItemSnLog.setDocNo(StrKit.toString(StrKit.toString(tempList.get(0).get("IN_DOC"))));
						coItemSnLog.setItemId(StrKit.toString(tempList.get(0).get("ITEM_CODE_ID")));
					}
				}
				daoSupport.insert(coItemSnLog);
			}
			labelMap.put("code", "200");
			return labelMap;
		} catch (Exception e) {
			// TODO: handle exception
			log.error("条码打印失败", e);
			labelMap.put("code", "500");
			return labelMap;
		}

	}

}
