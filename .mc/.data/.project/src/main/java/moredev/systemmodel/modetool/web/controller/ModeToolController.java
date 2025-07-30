package moredev.systemmodel.modetool.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import moredev.systemmodel.modetool.model.vo.CommandInfoVo;
import moredev.systemmodel.modetool.service.ModeToolServiceImpl;

/**
 * @Title 调试生成工具
 * @Description 调试生成工具
 * @ClassName CollectionController
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-3-10 wzy 创建类
 */
@RestController
@RequestMapping("/webmvc/api/modeTool")
public class ModeToolController {

	@Autowired
	private ModeToolServiceImpl toolServiceImpl;

	/**
	 * 
	 * @MethodName: initModeToolQueryInfo
	 * @Description: 初始化调试生成工具查询信息
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/initModeToolQueryInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object initModeToolQueryInfo() {
		return toolServiceImpl.initModeToolQueryInfo();
	}

	/**
	 * 
	 * @MethodName: getAssignmentLog
	 * @Description: 查询任务日志信息
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/getAssignmentLog", method = RequestMethod.POST)
	@ResponseBody
	public Object getAssignmentLog(@RequestBody Map<String, Object> map) {

		return toolServiceImpl.getAssignmentLog(map);
	}

	/**
	 * 
	 * @MethodName: getAssignmentLog
	 * @Description: 查询任务日志信息
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/getTaskProcLog", method = RequestMethod.POST)
	@ResponseBody
	public Object getTaskProcLog(@RequestBody Map<String, Object> map) {
		return toolServiceImpl.getTaskProcLog(map);
	}

	/**
	 * 
	 * @MethodName: getProcParam
	 * @Description: 查询存储执行信息
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/getProcParam", method = RequestMethod.POST)
	@ResponseBody
	public Object getProcParam(@RequestBody Map<String, Object> map) {
		return toolServiceImpl.getProcParam(map);
	}

	/**
	 * 
	 * @MethodName: getCommandInfo
	 * @Description: 查询指令信息
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/getCommandInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object getCommandInfo(@RequestBody CommandInfoVo infoVo) {
		return toolServiceImpl.getCommandInfo(infoVo);
	}

	/**
	 * 
	 * @MethodName: getDebugFile
	 * @Description: 生成调式文件
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/getDebugFile", method = RequestMethod.POST)
	@ResponseBody
	public Object getDebugFile(@RequestBody Map<String, Object> map) {
		return toolServiceImpl.getDebugFile(map);
	}

	/**
	 * 
	 * @MethodName: exportCommandConfig
	 * @Description: 导出指令
	 * @author wzy
	 * @return Object
	 * @date 2023-3-10
	 */
	@RequestMapping(value = "/exportCommandConfig", method = RequestMethod.POST)
	@ResponseBody
	public Object exportCommandConfig(@RequestBody CommandInfoVo infoVo) {
		return toolServiceImpl.exportCommandConfig(infoVo);
	}
}
