package moredev.configinfo.warehouse.blacklist.dao;

import java.util.Date;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonDao;
import moredev.configinfo.warehouse.blacklist.model.entity.WmsReceiveBlacklist;

/**
 * @Description: 物料黑名单数据库操作类
 * @version 1.0
 * @author hqj
 * @date 2022年12月6日 上午9:45:38
 */
public class ReceiveBlackListDao extends CommonDao {

	/**
	 * 
	 * @Description:获取指定条件的物料黑名单数据的数量
	 * @author hqj
	 * @date 2022年12月6日 上午9:48:42
	 * @param itemCodeId
	 * @param supplierId
	 * @param lotNo
	 * @param productDateStart
	 * @param dataAuth
	 * @return
	 */
	public long getCount(String itemCodeId, String supplierId, String lotNo, Date productDateStart, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsReceiveBlacklist> queryWrapper = WrapperBuilder.create(WmsReceiveBlacklist.class);
		queryWrapper.eq(WmsReceiveBlacklist::getItemCodeId, itemCodeId)
				.eq(WmsReceiveBlacklist::getSupplierId, supplierId).eq(WmsReceiveBlacklist::getDataAuth, dataAuth)
				.eq(StrKit.isNotBlank(lotNo), WmsReceiveBlacklist::getLotNo, lotNo)
				.eq(null != productDateStart, WmsReceiveBlacklist::getProductDateStart, productDateStart);
		long count = daoSupport.count(queryWrapper);
		return count;
	}

}

