package moredev.wmsinfo.wmsmanage.stockmanagement.erp;

import java.util.List;
import java.util.Map;

public class OutOrderWriteBackService extends OutOrderWriteBackBase {

	/**
     * 
     * @param listDetail 待回写erp的集合
     * @return 返回处理的集合，在原有的集合的里面添加两个字段（res，msg）表示处理回写成功或者失败以及信息
     * @see 
     */
	@Override
	public List<Map<String, Object>> dealData(List<Map<String, Object>> listDetail) {
		// TODO Auto-generated method stub
		 int size=listDetail.size();
	        for(int i=0;i<size;i++) {
	            Map<String,Object> temp=listDetail.get(i);
	            temp.put("res", "OK");
	            temp.put("msg", "处理成功");
	        }
	        return listDetail;
	}

}
