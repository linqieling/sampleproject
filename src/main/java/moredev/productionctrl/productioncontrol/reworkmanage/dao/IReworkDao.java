package moredev.productionctrl.productioncontrol.reworkmanage.dao;

import java.util.List;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2024年2月6日 下午5:50:43
 */
public interface IReworkDao extends BaseDao<ReworkInfo> {

	List<ReworkDetail> getDetailNotIn(List<String> idList, String id);

	void insertDetail(List<ReworkDetail> reworkDetailAdd);

	void deleteUploadFileDataBatch(String relevantFileGroupId, List<String> relevantFileIdList);

	void updateUploadFileDataBatch(String relevantFileGroupId, List<String> relevantFileIdList);

//	ReworkDetail getdetailById(String id);

}

