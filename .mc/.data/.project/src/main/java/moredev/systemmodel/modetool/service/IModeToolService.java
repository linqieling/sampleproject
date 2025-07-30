package moredev.systemmodel.modetool.service;

import java.util.List;
import java.util.Map;

import moredev.systemmodel.modetool.model.vo.CommandInfoVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcParaLogVo;

public interface IModeToolService {

	Object initModeToolQueryInfo();

	Object getAssignmentLog(Map<String, Object> map);

	Object getTaskProcLog(Map<String, Object> map);

	Object getProcParam(Map<String, Object> map);

	Object getDebugFile(Map<String, Object> map);

	String getOrclTestScript(String tftrl_name, List<FwTaskProcParaLogVo> procParam);

	Object getCommandInfo(CommandInfoVo infoVo);
	
	Object exportCommandConfig(CommandInfoVo infoVo);

}
