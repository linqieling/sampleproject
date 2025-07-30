package moredev.productionctrl.productioncontrol.repairmanage.web.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.ViewRepairWorkstation;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnMisjudgeInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.RepairHttpVo;
import moredev.productionctrl.productioncontrol.repairmanage.service.IRepairService;
import net.bytebuddy.asm.Advice.This;

/**
 * @Description: 维修管理相关控制类
 * @version 1.0
 * @author wzy
 * @date 2023年3月17日
 */
@RestController
@RequestMapping("/webmvc/api/repair")
public class RepairController {
	private Logger logging = LoggerFactory.getLogger(This.class);
	@Autowired
	private IRepairService repairServiceImpl;
	
	
	
	/**
	 * 
	 * @Description: 开始维修
	 * @author zy
	 * @date 2023年07月24日
	 * @return
	 */
	 @PostMapping("/startRepair")
	    @ResponseBody
	    public Object startRepair(@RequestBody JSONObject jsonObject) {
		 	String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
	        return repairServiceImpl.startRepair(jsonObject, userId);
	    }
	 
    /**
     * 
     * @Description: 产品维修-查询是否超时
     * @author zy
     * @date 2023年02月24日
     * @return
     */
    @PostMapping("/isTimeOut")
    @ResponseBody
    public Object isTimeOut(@RequestBody RepairHttpVo httpVo) {
        return repairServiceImpl.isTimeOut(httpVo);
    }
		
	/**
	 * 
	 * @Description: 产品维修-获取不良信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getProductError")
	@ResponseBody
	public Object getProductError(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getProductError(httpVo);
	}

	/**
	 * 
	 * @Description: 产品维修-获取不良现象
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getErrorDesc")
	@ResponseBody
	public Object getErrorDesc(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getErrorDesc(httpVo);
	}

	/**
	 * 
	 * @Description: 产品维修-保存不良信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/saveErrorInfo")
	@ResponseBody
	public Object saveErrorInfo(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.saveErrorInfo(httpVo);
	}

	/**
	 * 
	 * @Description: 产品维修-获取知识库信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getRepairInfo")
	@ResponseBody
	public Object getRepairInfo(@RequestBody Map<String, String> map) {
		return repairServiceImpl.getRepairInfo(map.get("id"));
	}


	/**
	 * 
	 * @Description: 产品维修-删除不良信息
	 * @author wzy
	 * @date 2023年 02月24日
	 * @return
	 */
	@PostMapping("/productDelErrorConfirm")
	@ResponseBody
	public Object productDelErrorConfirm(@RequestBody Map<String, String> map) {
		return repairServiceImpl.delErrorConfirm(map.get("idArr").split(","));
	}

	/**
	 * 
	 * @Description: 产品维修 - 获取产品结构信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getTechItemInfo")
	@ResponseBody
	public Object getTechItemInfo(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getTechItemInfo(httpVo);
	}

	/**
	 * 
	 * @Description: 产品维修-获取产品BOM信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getProjectBom")
	@ResponseBody
	public Object getProjectBom(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getProjectBom(httpVo);
	}

	/**
	 * 
	 * @Description: 产品维修-获取料站信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getMaterialTable")
	@ResponseBody
	public Object getMaterialTable(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getMaterialTable(httpVo);
	}

	/**
	 * 
	 * @Description: 产品维修-添加误判消息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/saveMisjudgeInfo")
	@ResponseBody
	public Object saveMisjudgeInfo(@RequestBody WipSnMisjudgeInfo judgeInfo) {
		return repairServiceImpl.saveMisjudgeInfo(judgeInfo);
	}

	/**
	 * 
	 * @Description: 产品维修-获取组件信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/queryKeypList")
	@ResponseBody
	public Object queryKeypList(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.queryKeypList(httpVo);
	}
	
	/**
	 * 
	 * @Description: 产品维修-保存产品报废/拆解信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/saveScrapInfo")
	@ResponseBody
	@RepeatSubmit
	public Object saveScrapInfo(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.saveScrapInfo(httpVo);
	}
	/**
	 * 
	 * @Description: 产品维修-通过点位获取不良料号信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getErrorItem")
	@ResponseBody
	public Object getErrorItem(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getErrorItem(httpVo);
	}
	
	/**
	 * 
	 * @Description: 产品维修-通过物料SN获取不良料号信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getItemSnInfo")
	@ResponseBody
	public Object getItemSnInfo(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.getItemSnInfo(httpVo);
	}
	
	/**
	 * 
	 * @Description: 产品维修-通过物料SN获取不良料号信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/saveRepairInfo")
	@ResponseBody
	public Object saveRepairInfo(@RequestBody Map<String, Object> requestMap) {
 		return repairServiceImpl.saveRepairInfo(requestMap);
	}
	
	/**
	 * 
	 * @Description: 产品维修-替换保存
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/saveReplaceKeypInfo")
	@ResponseBody
	public Object saveReplaceKeypInfo(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.saveReplaceKeypInfo(httpVo);
	} 
	/**
	 * 
	 * @Description: 产品维修-完成维修
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/completeRepair")
	@ResponseBody
	public Object completeRepair(@RequestBody RepairHttpVo httpVo) {
		return repairServiceImpl.completeRepair(httpVo);
	} 

	/**
	 * 
	 * @Description: 审核通过产品报废/拆解信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/checkRepairAudit/{id}")
	@ResponseBody
	public Object checkRepairAudit(@PathVariable("id") String id) {

		return repairServiceImpl.checkRepairAudit(id);
	}

	/**
	 * @Title 加载维修完成的审核信息
	 * @Description 加载维修完成的审核信息
	 * @Author wzy
	 * @Copyright: Copyright © 2011-2020 morewis
	 * @ChangeLog: 2023-4-3 创建类
	 * 
	 */
	@PostMapping("/getRepairAuditList/{id}")
	@ResponseBody
	public Object getRepairAuditList(@PathVariable("id") String id) {

		return repairServiceImpl.getRepairAuditList(id);
	}

	/**
	 * 
	 * @Description: 审核通过产品报废/拆解信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/auditScrapInfo")
	@ResponseBody
	public Object auditScrapInfo(@RequestBody Map<String, Object> map) {

		return repairServiceImpl.auditScrapInfo(map);
	}

	/**
	 * 
	 * @Description: 加载产品维修基本信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getProductInfoById")
	@ResponseBody
	public Object getProductInfoById(@RequestBody RepairHttpVo httpVo) {

		return repairServiceImpl.getProductInfoById(httpVo);
	}

	/**
	 * @Title 产品sn按enter键获取信息
	 * @Description 产品sn按enter键获取信息
	 * @ClassName getProSnInfo
	 * @author wzy
	 * @date 2023年06月25日
	 */
	@PostMapping("/getProSnInfo")
	@ResponseBody
	public Object getProSnInfo(@RequestBody RepairHttpVo httpVo) {
		logging.error("=======================httpVo==="+httpVo.getWorkStationSn());
		return repairServiceImpl.getProSnInfo(httpVo);
	}

	/**
	 * @Title 维修信息
	 * @Description 维修信息
	 * @ClassName DetailErrorInfo
	 * @author wzy
	 * @date 2023年02月24日
	 */
	@PostMapping("/getDetailErrorInfo/{id}")
	@ResponseBody
	public Object getDetailErrorInfo(@PathVariable("id") String id) {

		return repairServiceImpl.getDetailErrorInfo(id);
	}
	
	@PostMapping("/checkSn")
	@ResponseBody
	public Object checkSn(@RequestBody Map<String, Object> map) {
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String itemCode = (String) map.get("itemCode");
		String keypSnReplace = (String)map.get("keypSnReplace");
		return repairServiceImpl.checkSnByProcedure(itemCode,dataAuth,keypSnReplace);
	}
	
	@PostMapping("/checkIdOnList")
	@ResponseBody
	public Object checkIdOnList(@RequestBody Map<String, Object> map) {
		String workStationId = (String) map.get("workStationId");
		if(workStationId == null) {
			return Result.success("OK");
		}
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		List<ViewRepairWorkstation> resList = repairServiceImpl.getViewRepWorkInfoByUserIdAndDataAuth(dataAuth,userId);
		if(!resList.isEmpty()) {
			for(ViewRepairWorkstation info : resList) {
				if(workStationId.equals(info.getMkey())) {
					return Result.fail("NG");
				}
			}
		}
		return Result.success("OK");
	}
	
	@PostMapping("/getParentSnById")
	@ResponseBody
	public Object getParentSnById(@RequestBody Map<String, Object> map) {
		String workStationId = (String) map.get("workStationId");
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String parentSn = repairServiceImpl.getParentSnById(workStationId,dataAuth);
		return Result.success("OK",parentSn);
	}

	@PostMapping("/getProSnListByGroupCode")
	public Object getProSnListByGroupCode(@RequestBody Map<String, Object> map) {
		String groupCode = (String) map.get("groupCode");
		List<String> proSnList = repairServiceImpl.getProSnListByGroupCode(groupCode);
		return Result.success(proSnList);
	}
 
	@PostMapping("/getProSnByProSn")
	public Object getProSnByProSn(@RequestBody Map<String, Object> map) {
		String groupCode = (String) map.get("groupCode");
		String proSn = (String) map.get("proSn");
		List<Map<String, Object>> proSnList = repairServiceImpl.getProSnByProSn(groupCode, proSn);
		if (proSnList.size() == 1) {
			return Result.success(proSnList);
		}else if (proSnList.size() > 1){
			return Result.fail("产品SN存在重复");
		}else {
			return Result.fail("产品SN不存在");
		}
	}
	
	@PostMapping("/getWipWipTrackingById")
	@ResponseBody
	public Object getWipWipTrackingById(@RequestBody RepairHttpVo httpVo) {

		return repairServiceImpl.getWipWipTrackingById(httpVo);
	}

	
}
