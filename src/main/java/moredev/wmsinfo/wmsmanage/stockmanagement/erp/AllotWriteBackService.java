package moredev.wmsinfo.wmsmanage.stockmanagement.erp;

import java.util.List;
import java.util.Map;

/**
 * @Title 调拨erp回传
 * @Description 调拨界面操作
 * @ClassName AllotWriteBackService
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-11-4 wzy 创建类 
 */
public class AllotWriteBackService extends AllotWriteBackBase {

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
