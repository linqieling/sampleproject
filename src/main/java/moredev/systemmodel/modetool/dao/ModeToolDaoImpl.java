package moredev.systemmodel.modetool.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.baseinfo.instruct.model.entity.CommandList;
import moredev.systemmodel.modetool.model.vo.FwTaskLogVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcLogVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcParaLogVo;

@Repository
public class ModeToolDaoImpl implements IModeToolDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<SelectorDataSourceVo> getDmpInfo() {
		// TODO Auto-generated method stub
		String sql = "SELECT DISTINCT DMP_ID AS LABEL , IP AS VALUE FROM T_DMP_IP_REFERENCE ORDER BY DMP_ID";
		return daoSupport.queryForBeanList(sql, SelectorDataSourceVo.class);
	}

	@Override
	public List<SelectorDataSourceVo> getServerAddress() {
		// TODO Auto-generated method stub
		String sql = "SELECT DISTINCT TFP_IP AS VALUE, TFP_IP AS LABEL FROM T_FRAMEWORK_POR ORDER BY TFP_IP";
		return daoSupport.queryForBeanList(sql, SelectorDataSourceVo.class);
	}

	@Override
	public List<SelectorDataSourceVo> getServerMac() {
		// TODO Auto-generated method stub
		String sql = "SELECT DISTINCT TFP_IP AS VALUE, TFP_MAC AS LABEL FROM T_FRAMEWORK_POR ORDER BY TFP_IP";
		return daoSupport.queryForBeanList(sql, SelectorDataSourceVo.class);
	}

	@Override
	public PagingResult<FwTaskLogVo> getTaskLog(String serverMac, Date beginTime, Date endTime, String inputText,
			String returnText, String taskId, Pager pager) {
		// TODO Auto-generated method stub
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT A.* FROM T_FW_TASK_LOG A WHERE 1=1 ";
		String where = "";
		if (StrKit.isNotBlank(serverMac)) {
			where += "  and a.tfp_mac = ? ";
			list.add(serverMac);
		}
		if (StrKit.isNotBlank(beginTime)) {
			where += "  and a.tftl_in_date >= ? ";
			list.add(DateKit.format(beginTime, "yyyy-MM-dd HH:mm:ss"));
		}
		if (StrKit.isNotBlank(endTime)) {
			where += "  and a.tftl_in_date <= ? ";
			list.add(DateKit.format(endTime, "yyyy-MM-dd HH:mm:ss"));
		}
		if (StrKit.isNotBlank(inputText)) {
			where += "  and a.tftl_name LIKE '%' || ? || '%' ";
			list.add(inputText);
		}
		if (StrKit.isNotBlank(taskId)) {
			where += "  and a.tftl_id = ? ";
			list.add(taskId);
		}
		if (StrKit.isNotBlank(returnText)) {
			sql = "SELECT DISTINCT A.* " + "  FROM T_FW_TASK_LOG A " + "  JOIN T_FW_TASK_PROC_PARA_LOG B "
					+ "    ON A.TFTL_ID = B.TFTL_ID " + " WHERE 1=1  ";
			where += " AND B.TFTPL_NAME = 'RES' " + " AND B.TFTPL_VALUE LIKE ?";
			list.add("%" + returnText + "%");
		}
		return daoSupport.pageForBeanList(sql + where + " ORDER BY TFTL_IN_DATE DESC", list.toArray(), pager,
				FwTaskLogVo.class);
	}

	@Override
	public List<FwTaskProcLogVo> getTaskProcLog(String tftlId) {
		// TODO Auto-generated method stub
		List<Object> list = new ArrayList<Object>();
		list.add(tftlId);
		String sql = " SELECT * FROM T_FW_TASK_PROC_LOG WHERE TFTL_ID=? ORDER BY TFTRL_ST_DATE ";
		return daoSupport.queryForBeanList(sql, list.toArray(), FwTaskProcLogVo.class);
	}

	@Override
	public List<FwTaskProcParaLogVo> getProcParam(String tftlId, String tftrlName) {
		// TODO Auto-generated method stub
		List<Object> list = new ArrayList<Object>();
		list.add(tftlId);
		list.add(tftrlName);
		String sql = "SELECT * FROM T_FW_TASK_PROC_PARA_LOG WHERE TFTL_ID= ? AND TFTRL_NAME=? ";
		return daoSupport.queryForBeanList(sql, list.toArray(), FwTaskProcParaLogVo.class);
	}

	@Override
	public PagingResult<CommandList> getCommandList(String tclCode, String tclName, Pager pager) {
		// TODO Auto-generated method stub

		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT A.TCL_CODE,A.TCL_NAME,A.TCL_TYPE FROM T_COMMAND_LIST A WHERE 1=1 ";
		String where = "";
		if (StrKit.isNotBlank(tclCode)) {
			where += "  and a.TCL_CODE = ? ";
			list.add(tclCode);
		}
		if (StrKit.isNotBlank(tclName)) {
			where += "  and a.TCL_NAME = ? ";
			list.add(tclName);
		}
		return daoSupport.pageForBeanList(sql + where + " ORDER BY TCL_CODE ", list.toArray(), pager,
				CommandList.class);
	}

	@Override
	public List<Map<String, Object>> getUserSource(List<String> procNames) {
		// TODO Auto-generated method stub
		String sql = "select name, line, text\n" + "  from user_source\n" + " where name in ('"
				+ StrKit.join("','", procNames.toArray()) + "')\n" + " order by name, line\n";
		return daoSupport.queryForMapList(sql);
	}

}
