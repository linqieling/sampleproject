package moredev.wmsinfo.wmsmanage.stockmanagement.erp;

import java.util.List;
import java.util.Map;

public class InvertoryWriteBackService extends InvertoryWriteBackBase {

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
