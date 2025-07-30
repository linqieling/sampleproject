package moredev.qmsinfo.testitemsetting.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface TestItemSettingService {

	/**@Description: 检验项目设置 复制功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年10月11日 
	 */
	Response qmInspectTempletCopy(Map<String, Object> map);

}
