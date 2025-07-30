package moredev.productionctrl.productioncontrol.reworkmanage.service;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.List;

/**
 * 
 * @ClassName: IReworkService
 * @Description: 返工管理service
 * @author wangxiang
 * @date 2023-03-23 15:57:49
 */
public interface IReworkService extends BaseService<ReworkInfo>{

	void initReworkInfo(ReworkInfo reworkInfo, JSONObject docInfo);

	String getUpLoadFileListGroupId(JSONArray relevantFileJa);

	List<String> getUpLoadFileIdList(JSONArray relevantFileJa);

	List<ReworkDetail> getDetailNotIn(List<ReworkDetail> reworkDetailUpdate, String id);

//	void checkDetailCanDel(List<ReworkDetail> delReworkDetails);

	void checkDetailCanAdd(ReworkInfo reworkInfo, List<ReworkDetail> reworkDetailAdd);

//	void updateDetail(List<ReworkDetail> reworkDetailUpdate);

	void insertDetail(List<ReworkDetail> reworkDetailAdd);

	BigDecimal updateDetailCheck(List<ReworkDetail> reworkDetailUpdate, BigDecimal total,
			List<ReworkDetail> delReworkDetails, List<String> snRelidList);

	BigDecimal addDetailCheck(String dataAuth, List<ReworkDetail> reworkDetailAdd, BigDecimal total,
			List<ReworkDetail> delReworkDetails, List<String> snRelidList, List<String> addSnRelIdList,
			ReworkInfo reworkInfo);

	void determineReworkInfo(ReworkInfo reworkInfo, UserPrincipal userPrincipal,Boolean isOpen); 

	void dealUploadFileDataBatch(String relevantFileGroupId, List<String> relevantFileIdList);

}
