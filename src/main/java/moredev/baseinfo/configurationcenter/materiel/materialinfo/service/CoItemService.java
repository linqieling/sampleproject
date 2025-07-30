package moredev.baseinfo.configurationcenter.materiel.materialinfo.service;

import java.math.BigDecimal;
import java.util.List;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.dao.CoItemDao;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年10月30日 上午11:36:00
 */
public class CoItemService {
	private CoItemDao coItemDao = new CoItemDao();
	/**
	 * 
	 * @Description: 判断参数大小，确保不产生逻辑性错误； 当前校验： 1. 最大安全库存不可小于最小安全库存（允许相等）
	 *               2.LCR上限值、LCR下限值、LCR标准值应满足 上限值>标准值>下限值（允许相等）
	 * @author hqj
	 * @date 2022年10月30日 上午11:51:43
	 * @param cie
	 */
	public void compareParam(CoItemExtend cie) {
		BigDecimal maxStock = cie.getMaxStock(); // 最大安全库存
		BigDecimal minStock = cie.getMinStock(); // 最小安全库存
		if (null != maxStock && null != minStock && maxStock.compareTo(minStock) < 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("最大安全库存不可小于最小安全库存", "default_module"));
		}

		String isLcr = cie.getIsLcr();// 是否LCR测试

		// isLcr 为Y时 ，认为 lcrMax、lcrMin、lcrStand 不为空 则需要满足 lcrMin <lcrStand<lcrMax
		if ("Y".equals(isLcr)) {
			BigDecimal lcrMax = cie.getLcrMax(); // LCR上限值
			BigDecimal lcrMin = cie.getLcrMin(); // LCR下限值
			BigDecimal lcrStand = cie.getLcrStand(); // LCR 标准值
			if (lcrStand.compareTo(lcrMin) < 0 || lcrMax.compareTo(lcrStand) < 0 || lcrMax.compareTo(lcrMin) < 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("LCR上限值、LCR下限值、LCR标准值应满足 上限值>=标准值>=下限值", "default_module"));
			}
		}
	}

	/**
	 * 
	 * @Description:对物料进行唯一性校验
	 * @author hqj
	 * @date 2022年10月30日 上午11:58:04
	 * @param coItem
	 * @param userPrincipal
	 */
	public void isExist(CoItem coItem, UserPrincipal userPrincipal) {
		String dataAuth = userPrincipal.getDataAuth();
		String itemCode = coItem.getItemCode();
		long count = coItemDao.getCoItemCountByItemCode(itemCode, dataAuth);

		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一组织机构下物料料号不允许相同", "default_module"));
		}

	}

	public void checkItemSpec(String itemCode, String dataAuth, String item_spec) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql;
		sql = "SELECT COUNT(1) FROM T_CO_ITEM T WHERE T.ITEM_CODE = ? AND T.DATA_AUTH = ? AND ITEM_SPEC = ? AND MATERIAL_TYPE = ? AND IS_DEL ='N'";
		int count = daoSupport.queryForInt(sql, new Object[] { itemCode, dataAuth, item_spec, "2" }); // 查询同规格下是否存在相同物料料号
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一组织机构下,物料类型为规格物料时，不允许存在同规格的相同物料料号", "default_module"));
		}
		sql = "SELECT COUNT(1) FROM T_CO_ITEM T WHERE T.ITEM_CODE = ? AND T.DATA_AUTH = ? AND MATERIAL_TYPE != ?  AND IS_DEL ='N'";
		count = daoSupport.queryForInt(sql, new Object[] { itemCode, dataAuth, "2" });
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一组织机构下,物料类型为规格物料时，不允许与物料类型不为规格物料的其余物料存在相同物料料号", "default_module"));
		}
	}
	
	public List<CoItem> getItemInfo(String lastTime){
		return coItemDao.getCoItemInfo(lastTime);
	}
	
	public List<CoItemExtend> getItemExtendInfo(String lastTime){
		return coItemDao.getCoItemExtendInfo(lastTime);
	}

	public List<CoItem> getDelItemInfo(String lastTime) {
		return coItemDao.getDelCoItemInfo(lastTime);
	}

}
