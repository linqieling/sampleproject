package moredev.supplychain.n2synchronization;

import java.util.List;
import java.util.Map;

/**
 * @ClassName  n2同步供应链业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月18日下午1:58:54
 */
public class ToScmSyncImplService {
	BussToScmSyncImpl bussToScmSyncImpl=new BussToScmSyncImpl();
	public List<Map<String, Object>> getSysPraIntData() {
		// TODO Auto-generated method stub
	    List<Map<String, Object>> list=	bussToScmSyncImpl.getSysPraIntData();
		return list;
	}
	public int getOnylSysPraInt(String n2DataAuth) {
		// TODO Auto-generated method stub
		int count=bussToScmSyncImpl.getOnylSysPraInt(n2DataAuth);
		return count;
	}
	public List<Map<String, Object>> getWmsReceiveDocList(String n2DataAuth) {
		List<Map<String, Object>> list=bussToScmSyncImpl.getWmsReceiveDocList(n2DataAuth);
		return list;
	}
	public List<Map<String, Object>> getWmsReceiveDocItemList(String docNo, String n2DataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussToScmSyncImpl.getWmsReceiveDocItemList(docNo,n2DataAuth);
		return list;
	}
	/**@Description: 更新出库信息
	 * @param docNo
	 * @param n2_DATA_AUTH
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月18日 
	 */
	public void updateWmsReceiveDoc(String docNo, String n2DataAuth) {
		bussToScmSyncImpl.updateWmsReceiveDoc(docNo,n2DataAuth);		
	}

}
