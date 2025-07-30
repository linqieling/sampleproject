package moredev.wmsinfo.msdmanagement.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.msdmanagement.dao.MsdManagementDao;
import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdRule;
import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdRuleDetail;

/**
 * @Description:MSD服务类
 * @version 1.0
 * @author hqj
 * @date 2022年12月7日 下午2:03:41
 */
public class MsdManagementService {
	private MsdManagementDao msdManagementDao = new MsdManagementDao();

	/**
	 * 
	 * @Description: 判断Msd等级是否存在
	 * @author hqj
	 * @date 2022年12月7日 下午2:18:33
	 * @param msdLevel
	 * @param dataAuth
	 */
	public void isMsdLevelExist(String msdLevel, String dataAuth, String id) {
		long count = msdManagementDao.getMsdLevelCount(msdLevel, dataAuth, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一组织机构下不允许出现多个相同MSD等级", "default_module"));
		}
	}

	/**
	 * 
	 * @Description: 校验Msd管控规则的唯一性
	 * @author hqj
	 * @date 2022年12月7日 下午2:34:15
	 * @param wmsMsdRule
	 * @param dataAuth
	 * @param compare
	 */
	public void checkRuleDataIsExist(WmsMsdRule wmsMsdRule, String dataAuth, int compare) {
		String ruleName = wmsMsdRule.getRuleName();
		String ruleId = wmsMsdRule.getId();
		long count = msdManagementDao.getMsdRuleDataCount(ruleName, dataAuth, ruleId);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同组织机构下存在相同规则名称的管控规则", "default_module"));
		}

	}

	public void checkRuleData(WmsMsdRule wmsMsdRule) {
		BigDecimal thicknessTop = wmsMsdRule.getThicknessTop();
		BigDecimal thicknessBottom = wmsMsdRule.getThicknessBottom();
		if (!compare(thicknessTop, thicknessBottom)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("厚度下限不应大于厚度上限", "default_module"));
		}
	}

	/**
	 * 如果其中某个参数为空返回true 否则判断 bigInt 是否大于smallInt 大于返回true 否则返回false
	 * 
	 * @param bigInt
	 * @param smallInt
	 * @return
	 */
	private static boolean compare(BigDecimal bigInt, BigDecimal smallInt) {
		boolean result = true;
		if (null != bigInt && null != smallInt) {
			if (bigInt.compareTo(smallInt) < 0) {
				result = false;
			}
		}
		return result;
	}

	/**
	 * 
	 * @Description: 更新时的明细表单校验
	 * @author hqj
	 * @date 2022年11月23日 下午2:20:44
	 * @param children
	 */
	public void checkDetailData(List<UpdateFormDomain> children) {
		List<WmsMsdRuleDetail> wmsMsdRuleDetails = new ArrayList<WmsMsdRuleDetail>();
		for (UpdateFormDomain updateFormDomain : children) {
			BaseDomain domain = updateFormDomain.getDomain();
			String sysAction = updateFormDomain.getSysAction();
			if ("delete".equals(sysAction))
				continue;
			if (domain instanceof WmsMsdRuleDetail) {
				WmsMsdRuleDetail wmsMsdRuleDetail = (WmsMsdRuleDetail) domain;
				wmsMsdRuleDetails.add(wmsMsdRuleDetail);
				checkDetailData(wmsMsdRuleDetail);
			}
		}
		checkBakeTemp(wmsMsdRuleDetails);
	}

	/**
	 * 
	 * @Description: 新增时的明细表单校验
	 * @author hqj
	 * @date 2022年11月23日 下午2:21:01
	 * @param children
	 * @param dataAuth
	 */
	public void checkDetailData(List<InsertFormDomain> children, String dataAuth) {
		List<WmsMsdRuleDetail> wmsMsdRuleDetails = new ArrayList<WmsMsdRuleDetail>();
		for (InsertFormDomain insertFormDomain : children) {
			BaseDomain domain = insertFormDomain.getDomain();
			if (domain instanceof WmsMsdRuleDetail) {
				WmsMsdRuleDetail wmsMsdRuleDetail = (WmsMsdRuleDetail) domain;
				wmsMsdRuleDetails.add(wmsMsdRuleDetail);
				checkDetailData(wmsMsdRuleDetail);
			}
		}
		checkBakeTemp(wmsMsdRuleDetails);
	}

	/**
	 * 
	 * @Description: 明细表单校验 烘烤上限时长>烘烤下限时长 暴露时长上限>暴露时长下限
	 * @author hqj
	 * @date 2022年11月23日 下午2:21:19
	 * @param wmsMsdRuleDetail
	 */
	private void checkDetailData(WmsMsdRuleDetail wmsMsdRuleDetail) {
		BigDecimal bakeUpperLimit = wmsMsdRuleDetail.getBakeUpperLimit();
		BigDecimal bakeLowerLimit = wmsMsdRuleDetail.getBakeLowerLimit();
		if (!compare(bakeUpperLimit, bakeLowerLimit)) { // 烘烤上限时长 小于烘烤下限时长时 抛出异常
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("存在烘烤上限时长小于烘烤下限时长的明细数据", "default_module"));
		}
		BigDecimal exposureLowerLimit = wmsMsdRuleDetail.getExposureLowerLimit();
		BigDecimal exposureUpperLimit = wmsMsdRuleDetail.getExposureUpperLimit();

		if (!compare(exposureUpperLimit, exposureLowerLimit)) { // 暴露时长上限小于暴露时长下限 抛出异常
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("存在暴露时长上限小于暴露时长下限的明细数据", "default_module"));
		}

	}

	/**
	 * 
	 * @Description: 明细表中烘烤温度不能交叉
	 * @author hqj
	 * @date 2022年11月23日 下午2:23:02
	 * @param wmsMsdRuleDetails
	 */
	private void checkBakeTemp(List<WmsMsdRuleDetail> wmsMsdRuleDetails) {
		List<Map<String, BigDecimal>> list = new ArrayList<Map<String, BigDecimal>>();
		for (int i = 0; i < wmsMsdRuleDetails.size(); i++) {
			WmsMsdRuleDetail wmsMsdRuleDetail = wmsMsdRuleDetails.get(i);
			BigDecimal bakeTemp = wmsMsdRuleDetail.getBakeTemp(); // 烘烤温度
			BigDecimal bakeDeviation = wmsMsdRuleDetail.getBakeDeviation(); // 烘烤偏差
			if (null != bakeTemp && null != bakeDeviation) {
				Map<String, BigDecimal> bakeRange = new HashMap<String, BigDecimal>(2);
				bakeRange.put("small", bakeTemp.subtract(bakeDeviation));
				bakeRange.put("big", bakeTemp.add(bakeDeviation));
				if (isBetween(bakeRange, list)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("输入的温度区域存在交叉", "default_module"));
				} else {
					list.add(bakeRange);
				}

			}
		}

	}

	/**
	 * 
	 * @Description: 校验区间是否存在交集
	 * @author hqj
	 * @date 2022年12月7日 下午3:20:55
	 * @param bakeRange
	 * @param list
	 * @return
	 */
	private boolean isBetween(Map<String, BigDecimal> bakeRange, List<Map<String, BigDecimal>> list) {
		boolean result = false;
		BigDecimal bigBakeRange = bakeRange.get("big");
		BigDecimal smallBakeRange = bakeRange.get("small");
		for (int i = 0; i < list.size(); i++) {
			Map<String, BigDecimal> tempBakeRange = list.get(i);
			BigDecimal bigTemp = tempBakeRange.get("big");
			BigDecimal smallTemp = tempBakeRange.get("small");
			// 当前烘烤温度上限大于旧数据中的烘烤下限小于旧数据中的烘烤上限
			if ((compare(bigBakeRange, smallTemp) && compare(bigTemp, bigBakeRange))
					|| (compare(smallBakeRange, smallTemp) && compare(bigTemp, smallBakeRange))) {
				result = true;
				break;
			}
		}
		return result;
	}

	public void compareData(BigDecimal remindTime, BigDecimal singExposureTime) {
		if (remindTime.compareTo(singExposureTime) > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("单次暴露提醒时长不能大于标准单次暴露时长", "default_module"));
		}
	}

}

