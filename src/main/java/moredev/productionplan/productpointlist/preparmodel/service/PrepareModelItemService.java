package moredev.productionplan.productpointlist.preparmodel.service;

import java.util.List;
import java.util.Map;

import moredev.productionplan.productpointlist.preparmodel.dao.PrepareModelItemDao;
/**
 * @ClassName	产品检查项目配置业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月2日下午3:55:09
 */
public class PrepareModelItemService {
	PrepareModelItemDao prepareModelItemDao=new PrepareModelItemDao();
	/**@Description: TODO 通过模板id查找检查项目
	 * @param templateId
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年12月2日 下午4:28:07
	 */
	public List<Map<String, Object>> getByTepmIdpmPrepareItemList(String templateId, String dataAuth) {
		// TODO Auto-generated method stub
		
		List<Map<String, Object>> list=prepareModelItemDao.getByTepmIdpmPrepareItemList(templateId,dataAuth);
		return list;
	}
	public int getIsExistByModelCodeId(String itemCodeId, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count=prepareModelItemDao.getIsExistByModelCodeId(itemCodeId,dataAuth,id);
		return count;
	}

}
