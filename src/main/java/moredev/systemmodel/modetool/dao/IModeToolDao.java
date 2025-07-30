package moredev.systemmodel.modetool.dao;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.baseinfo.instruct.model.entity.CommandList;
import moredev.systemmodel.modetool.model.vo.FwTaskLogVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcLogVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcParaLogVo;

public interface IModeToolDao {

	/**
	 * 
	 * @MethodName: getDmpInfo
	 * @Description: 获取查询条件DMP 信息
	 * @author wzy
	 * @return List<SelectorDataSourceVo>
	 * @date 2023-03-17
	 */
	List<SelectorDataSourceVo> getDmpInfo();

	/**
	 * 
	 * @MethodName: getServerAddress
	 * @Description: 获取查询条件主机地址 信息
	 * @author wzy
	 * @return List<SelectorDataSourceVo>
	 * @date 2023-03-17
	 */
	List<SelectorDataSourceVo> getServerAddress();

	/**
	 * 
	 * @MethodName: getDmpInfo
	 * @Description: 获取查询条件Mac 信息
	 * @author wzy
	 * @return List<SelectorDataSourceVo>
	 * @date 2023-03-17
	 */
	List<SelectorDataSourceVo> getServerMac();

	PagingResult<FwTaskLogVo> getTaskLog(String serverMac, Date beginTime, Date endTime, String inputText,
			String returnText, String taskId, Pager pager);

	/**
	 * 
	 * @MethodName: getDmpInfo
	 * @Description: 获取存储过程 信息
	 * @author wzy
	 * @return List<FwTaskProcLogVo>
	 * @date 2023-03-17
	 */
	List<FwTaskProcLogVo> getTaskProcLog(String tftlId);

	List<FwTaskProcParaLogVo> getProcParam(String tftlId, String tftrlName);

	PagingResult<CommandList> getCommandList(String tclCode, String tclName, Pager pager);

	List<Map<String, Object>> getUserSource(List<String> procNames);
}
