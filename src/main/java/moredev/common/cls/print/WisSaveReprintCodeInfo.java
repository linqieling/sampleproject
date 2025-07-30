package moredev.common.cls.print;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.split.PrintLog;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.BussCodePrint;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import net.bytebuddy.asm.Advice.This;

/**
 * PDA条码打印--条码重打/自定义打印保存类
 * @author 李长斌 2023-05-25
 */
public class WisSaveReprintCodeInfo {
	public void getLabelDetailInfo(String deptId,String labelId, String itemCode, String itemSn, String dataAuth, String userId,
			String userName, String itemNum, String addType, String labelVal, String splitSource) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> labelMap = new HashMap<String, Object>();
		try {
			String uuid =IdKit.simpleUUID(); //StrKit.uuid();
//料号为空
			if (StrKit.isBlank(itemCode)) {
				Map<String, String> valueMap = JsonKit.jsonToMap(labelVal, String.class, String.class);
				Map tempalteInfo = BussCodePrint.getLabelSourceInfo(labelId, dataAuth);
				if (StrKit.isNotBlank(tempalteInfo)) {

					String NUM_ALIAS = StrKit.isBlank((String) (tempalteInfo.get("NUM_ALIAS"))) ? ""
							: tempalteInfo.get("NUM_ALIAS").toString();
					String CODE_ALIAS = StrKit.isBlank((String) (tempalteInfo.get("CODE_ALIAS"))) ? ""
							: tempalteInfo.get("CODE_ALIAS").toString();
					List<Map<String, Object>> tempItemList = BussCodePrint.getLabelDataInfo(labelId, dataAuth);
					
					if (StrKit.isNotBlank(NUM_ALIAS)) {
						for (int i = 0; i < tempItemList.size(); i++) {
							Map<String, Object> temp = tempItemList.get(i);
							if (temp.get("COLUMN_NAME").equals(NUM_ALIAS)) {
								NUM_ALIAS = temp.get("DATA_ITEMS_NAME").toString();
								break;
							}
						}
					}
					if (StrKit.isNotBlank(CODE_ALIAS)) {
						for (int i = 0; i < tempItemList.size(); i++) {
							Map<String, Object> temp = tempItemList.get(i);
							if (temp.get("COLUMN_NAME").equals(CODE_ALIAS)) {
								CODE_ALIAS = temp.get("DATA_ITEMS_NAME").toString();
								break;
							}
						}
					}

					if (valueMap.containsKey(NUM_ALIAS)) {
						itemNum = valueMap.get(NUM_ALIAS);
					}
					if (valueMap.containsKey(CODE_ALIAS)) {
						itemCode = valueMap.get(CODE_ALIAS);
					}
				}
			}

			double tempNum = 0;
			try {
				if (!StrKit.isBlank(itemNum)) {
					tempNum = Double.valueOf(itemNum);
				}
			} catch (Exception e) {
				logging.error("========itemNum解析异常开始=============");
				logging.error(e.getMessage());
				logging.error("========itemNum解析异常结束=============");
			}
			PrintLog printLog = new PrintLog();
			printLog.setDataAuth(dataAuth);
			printLog.setCreateUser(userId);
			printLog.setId(uuid);
			printLog.setPrintSource("1");
			printLog.setPrintType(addType);
			printLog.setTemplateId(labelId);
			printLog.setItemSn(itemSn);
			/**
			 * 2021-1.7 zwm 增加物料料号
			 */
			printLog.setItemCode(itemCode);
			printLog.setItemQty(new BigDecimal(tempNum));
			printLog.setPrintConteent(labelVal);
			printLog.setCreateTime(DateKit.currentTime());
			printLog.setDeptId(deptId);

			daoSupport.insert(printLog);
			if (StrKit.isNotBlank(itemSn)) {
				CoItemSnLog itemSnLog = new CoItemSnLog();
				itemSnLog.setDataAuth(dataAuth);
				itemSnLog.setCreateUser(userId);
				itemSnLog.setEmpName(userName);
				itemSnLog.setId(uuid);
				itemSnLog.setItemSn(itemSn);
				itemSnLog.setItemQty(new BigDecimal(tempNum));
				List<Map> list;
// addType 1 条码重打  3 自定义打印
				list = CommonMethod.getDictVal("PRINT_TYPE", addType);

				itemSnLog.setOperateType(list.get(0).get("VAL").toString());
				itemSnLog.setItemCode(itemCode);
//保存物料SN操作记录表
				daoSupport.insert(itemSnLog);
			}
		} catch (Exception e) {
//BussLogger.productError(this.getClass(),e);
			e.printStackTrace();
			logging.error("========数据解析异常开始=============");
			logging.error(e.getMessage());
			logging.error("========数据解析异常结束=============");
		}
	}
}
