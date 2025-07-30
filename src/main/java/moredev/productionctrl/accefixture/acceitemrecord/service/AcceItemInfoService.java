package moredev.productionctrl.accefixture.acceitemrecord.service;

import moredev.productionctrl.accefixture.acceitemrecord.dao.AcceItemInfoDao;

/**
 * @ClassName 	辅料建档业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月30日上午11:26:10
 */
public class AcceItemInfoService {
	
	AcceItemInfoDao acceItemInfoDao=new AcceItemInfoDao();

	public int existItmeCodeId(String itemCodeId, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count=acceItemInfoDao.existItmeCodeId(itemCodeId,dataAuth,id);
		return count;
	}
	
	

}
