package moredev.qmsinfo.testitemsetting.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.qmsinfo.testitemsetting.service.TestItemSettingService;

/**
 * @ClassName 检验项目设置 控制层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年10月11日
 */

@RestController
@RequestMapping("/webmvc/api/testItemSettingConterller")
public class TestItemSettingConterller {
	
	@Autowired
	TestItemSettingService testItemSettingServcie;
	
	
	/**@Description: TODO methods
	 * @param 
	    data: {
	        settingType: settingType,
	        settingName: settingName,
	        testStep: testStep,
	        itemCodeId: itemCodeId,
	        itemGenre: itemGenre,
	        itemName: itemName,
	        itemSpec: itemSpec,
	        custId: custId,
	        itemModel: itemModel,
	        supplierId: supplierId,
	        groupCode: groupCode,
	        testModel: testModel,
	        tableTestItemDetail: tableTestItemDetail
	    }
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年10月11日 
	 */
	@PostMapping("/qmInspectTempletCopy")
	@ResponseBody
	public Response qmInspectTempletCopy(@RequestBody Map<String,Object> map) {
		return testItemSettingServcie.qmInspectTempletCopy(map);
		
		
	}
	
}
