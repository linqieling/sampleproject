package moredev.productionctrl.productioncontrol.reworkmanage.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.productioncontrol.reworkmanage.dao.IReworkDao;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2024年2月6日 下午5:51:09
 */
@Repository
public class ReworkDaoImpl extends BaseDaoImpl<ReworkInfo> implements IReworkDao {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<ReworkDetail> getDetailNotIn(List<String> idList, String reworkId) {
		// 2024/04/28 lj #38714 存在产品都不选择的情况，将查询条件的添加增加判断  
		IWrapper<ReworkDetail> qWrapper = WrapperBuilder.create(ReworkDetail.class);
		qWrapper.eq(ReworkDetail::getReworkId, reworkId);
		if (!idList.isEmpty()) {
			qWrapper.notIn(ReworkDetail::getId, idList);
		}
		List<ReworkDetail> reworkDetailList = daoSupport.findAll(qWrapper);
		return reworkDetailList;
	}

	@Override
	public void insertDetail(List<ReworkDetail> reworkDetailAdd) {
		daoSupport.insertBatch(reworkDetailAdd);
	}

	@Override
	public void deleteUploadFileDataBatch(String relevantFileGroupId, List<String> relevantFileIdList) {
		String delSql = "DELETE FROM MS_UPLOAD_FILE WHERE ID NOT IN (?) AND GROUP_ID = ?";
		daoSupport.executeSQL(delSql, new Object[] { relevantFileIdList, relevantFileGroupId });
	}

	@Override
	public void updateUploadFileDataBatch(String relevantFileGroupId, List<String> relevantFileIdList) {
		String updateSql = "UPDATE MS_UPLOAD_FILE SET GROUP_ID = ? WHERE ID IN (?)";
		daoSupport.executeSQL(updateSql, new Object[] { relevantFileGroupId, relevantFileIdList });
	}

//	@Override
//	public ReworkDetail getdetailById(String id) {
//		return daoSupport.find(id, ReworkDetail.class);
//	}

}

