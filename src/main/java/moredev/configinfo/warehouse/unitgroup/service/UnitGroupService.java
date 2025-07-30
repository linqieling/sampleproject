package moredev.configinfo.warehouse.unitgroup.service;

import moredev.configinfo.warehouse.unitgroup.dao.UnitGroupDao;

/**
 * @ClassName	计量单位组业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月1日上午11:14:59
 */
public class UnitGroupService {
	UnitGroupDao unitGroupDao =new UnitGroupDao();
	/**@Description: TODO 计量单位组是否存在
	 * @param unitGroup
	 * @param dataAuth
	 * @param object
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年12月1日 上午11:21:11
	 */
	public int isExistCoUnitGroup(String unitGroup, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count=unitGroupDao.isExistCoUnitGroup(unitGroup,dataAuth,id);
		return count;
	}

}
