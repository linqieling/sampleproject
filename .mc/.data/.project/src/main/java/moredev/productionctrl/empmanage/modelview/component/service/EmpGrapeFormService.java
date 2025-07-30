package moredev.productionctrl.empmanage.modelview.component.service;


import java.util.Map;

import com.more.fw.api.result.Response;

/**
 * @ClassName  葡萄图wisform版本
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年8月14日
 */
public interface EmpGrapeFormService {

	/**@Description: 获取葡萄颜色颜色范围接口
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年8月14日 
	 */
	Response getNumRangeColorsList();

	/**@Description: 获取葡萄图主表数据
	 * @param param
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年8月14日 
	 */
	Response getEmpGrapeFormListByUerdId(Map<String, Object> param);

}
