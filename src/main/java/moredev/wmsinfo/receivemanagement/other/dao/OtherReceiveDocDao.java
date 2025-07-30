package moredev.wmsinfo.receivemanagement.other.dao;

import java.util.List;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.wmsinfo.receivemanagement.dao.ReceiveDocDao;

/**
 * @Description: 其他入库单数据操作类
 * @version 1.0
 * @author hqj
 * @date 2022年12月9日 上午11:49:05
 */
public class OtherReceiveDocDao extends ReceiveDocDao {

	public List<SelectorDataSourceVo> getSelectorList() {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<SelectorDataSourceVo> selectorList = daoSupport.queryForBeanList(
				"SELECT DISPATCH_SN AS VALUE , DISPATCH_NAME AS LABEL FROM T_WMS_DOC_DISPATCH_TYPE ",
				SelectorDataSourceVo.class);
		return selectorList;
	}

}

