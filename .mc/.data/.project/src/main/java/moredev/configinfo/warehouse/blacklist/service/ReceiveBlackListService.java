package moredev.configinfo.warehouse.blacklist.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.warehouse.blacklist.dao.ReceiveBlackListDao;
import moredev.configinfo.warehouse.blacklist.model.entity.WmsReceiveBlacklistTime;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年12月6日 上午9:45:14
 */
public class ReceiveBlackListService {
	private ReceiveBlackListDao receiveBlackListDao = new ReceiveBlackListDao();
	/**
	 * 
	 * @Description:根据物料编号、供应商判断是否存在相同记录
	 * @author hqj
	 * @date 2022年9月2日 下午2:49:32
	 * @param itemCode
	 * @param supplierCode
	 * @param dataAuth
	 * @param productDateStart
	 * @param lotNo
	 * @param dataAuth
	 */
	public  void isExist(String itemCodeId, String supplierId, String lotNo, Date productDateStart,
			String dataAuth) {
		long count = receiveBlackListDao.getCount(itemCodeId, supplierId, lotNo, productDateStart, dataAuth);

		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("当前记录已经存在，无需重复添加", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:新增表单时间校验
	 * @author hqj
	 * @date 2022年12月23日 下午3:01:56
	 * @param children
	 */
	public void checkDate(List<? extends InsertFormDomain> children) {
		List<Map<String, Date>> datesList = new ArrayList<Map<String, Date>>();
		for (int i = 0; i < children.size(); i++) {
			WmsReceiveBlacklistTime wmsReceiveBlacklistTime = (WmsReceiveBlacklistTime) children.get(i).getDomain();
			Date effectiveDateStart = wmsReceiveBlacklistTime.getEffectiveDateStart();
			Date effectiveDateEnd = wmsReceiveBlacklistTime.getEffectiveDateEnd();

			if (null == effectiveDateStart || null == effectiveDateEnd) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("有效起始日期/有效结束日期不允许为空", "default_module"));
			}
			if (DateKit.compare(effectiveDateStart, effectiveDateEnd) < 0) {
				Map<String, Date> dateMap = new HashMap<String, Date>();
				dateMap.put("start", effectiveDateStart);
				dateMap.put("end", effectiveDateEnd);
				compareDate(dateMap, datesList);
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("有效结束日期不能小于有效开始日期", "default_module"));
			}
		}
		
	}

	/**
	 * 
	 * @Description:更新表单时间校验
	 * @author hqj
	 * @date 2022年12月23日 下午3:02:21
	 * @param children
	 */
	public void checkUpdateDate(List<? extends UpdateFormDomain> children) {
		List<Map<String, Date>> datesList = new ArrayList<Map<String, Date>>();
		for (int i = 0; i < children.size(); i++) {
			UpdateFormDomain updateFormDomain = children.get(i);
			// 跳过校验被删除的明细内容
			if ("delete".equals(updateFormDomain.getSysAction())) {
				continue;
			}
			WmsReceiveBlacklistTime wmsReceiveBlacklistTime = (WmsReceiveBlacklistTime) updateFormDomain.getDomain();
			Date effectiveDateStart = wmsReceiveBlacklistTime.getEffectiveDateStart();
			Date effectiveDateEnd = wmsReceiveBlacklistTime.getEffectiveDateEnd();

			if (null == effectiveDateStart || null == effectiveDateEnd) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("有效起始日期/有效结束日期不允许为空", "default_module"));
			}
			if (DateKit.compare(effectiveDateStart, effectiveDateEnd) < 0) {
				Map<String, Date> dateMap = new HashMap<String, Date>();
				dateMap.put("start", effectiveDateStart);
				dateMap.put("end", effectiveDateEnd);
				compareDate(dateMap, datesList);
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("有效结束日期不能小于有效开始日期", "default_module"));
			}
		}

	}

	/**
	 * 
	 * @Description: 判断dateMap 中的时间与datesList中的时间是否存在时间交叉
	 * @author hqj
	 * @date 2022年12月23日 下午3:02:40
	 * @param dateMap
	 * @param datesList
	 */
	private void compareDate(Map<String, Date> dateMap, List<Map<String, Date>> datesList) {
		boolean flag = true;
		Date startDate = dateMap.get("start");
		Date endDate = dateMap.get("end");
		for (int i = 0; i < datesList.size(); i++) {
			Map<String, Date> tempMap = datesList.get(i);
			Date tempStartDate = tempMap.get("start");
			Date tempEndDate = tempMap.get("end");
			if(compareDate(startDate, tempMap) || compareDate(endDate, tempMap) ||
					compareDate(tempStartDate, dateMap) || compareDate(tempEndDate, dateMap)) {
				flag = false;
				break;
			}
		}
		if(flag) {
			datesList.add(dateMap);
		} else {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("有效周期存在交叉，无法保存", "default_module"));
		}
	}

	private boolean compareDate(Date date, Map<String, Date> dateMap) {
		Date tempStartDate = dateMap.get("start");
		Date tempEndDate = dateMap.get("end");
		boolean result = false;
		if (DateKit.compare(date, tempStartDate) > 0 && DateKit.compare(date, tempEndDate) < 0) {
			result = true;
		}
		return result;
	}

	public static void main(String[] args) {
		int compare = DateKit.compare(DateKit.yesterday(), new Date());
		System.out.println(compare);
	}
}

