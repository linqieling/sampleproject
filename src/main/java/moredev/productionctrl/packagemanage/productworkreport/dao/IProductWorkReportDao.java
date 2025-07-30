package moredev.productionctrl.packagemanage.productworkreport.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.productionctrl.packagemanage.productworkreport.model.vo.UpFileVo;

public interface IProductWorkReportDao extends BaseDao {

	List<Map<String, Object>> getGroupInfo(String moId, String dataAuth);

	List<Map<String, Object>> getUserWork(String userId, String moId, String groupId, String dataAuth);

	List<UpFileVo> getFileInfoList(String groupId);
}
