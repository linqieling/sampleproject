package moredev.systemmodel.modetool.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.util.db.EnumDbType;

import moredev.baseinfo.instruct.model.entity.CommandList;
import moredev.common.cls.command.CommandDbHelper;
import moredev.systemmodel.modetool.dao.ModeToolDaoImpl;
import moredev.systemmodel.modetool.model.vo.AssignmentLogVo;
import moredev.systemmodel.modetool.model.vo.CommandInfoVo;
import moredev.systemmodel.modetool.model.vo.FwTaskLogVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcLogVo;
import moredev.systemmodel.modetool.model.vo.FwTaskProcParaLogVo;

@Service
public class ModeToolServiceImpl implements IModeToolService {
	@Autowired
	private ModeToolDaoImpl toolDaoImpl;
	@Override
	public Object initModeToolQueryInfo() {
		// TODO Auto-generated method stub
		List<SelectorDataSourceVo> dmpInfoList = toolDaoImpl.getDmpInfo();

		List<SelectorDataSourceVo> serverAddressList = toolDaoImpl.getServerAddress();

		List<SelectorDataSourceVo> serverMacList = toolDaoImpl.getServerMac();

		Map<String, List<SelectorDataSourceVo>> resMap = new HashMap<String, List<SelectorDataSourceVo>>();

		resMap.put("dmpInfoList", dmpInfoList);
		resMap.put("serverAddressList", serverAddressList);
		resMap.put("serverMacList", serverMacList);
		return Result.success(resMap);
	}

	@Override
	public Object getAssignmentLog(Map<String, Object> map) {
		// TODO Auto-generated method stub
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		PagingResult<FwTaskLogVo> pagingResult = new PagingResult<FwTaskLogVo>();
		AssignmentLogVo logVo = null;
		try {
			logVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), AssignmentLogVo.class);
			Pager pager = Pager.byPage(logVo.getOffset(), logVo.getLimit());
			pagingResult = toolDaoImpl.getTaskLog(logVo.getServerMac(), logVo.getBeginTime(),
					logVo.getEndTime(), logVo.getInputText(), logVo.getReturnText(), logVo.getTaskId(), pager);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return Result.success(pagingResult);
	}

	@Override
	public Object getTaskProcLog(Map<String, Object> map) {
		// TODO Auto-generated method stub
		List<FwTaskProcLogVo> pagingResult = new ArrayList<FwTaskProcLogVo>();
		AssignmentLogVo logVo = null;
		try {
			logVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), AssignmentLogVo.class);
			pagingResult = toolDaoImpl.getTaskProcLog(logVo.getTftlId());
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return Result.success(pagingResult);
	}

	@Override
	public Object getProcParam(Map<String, Object> map) {
		// TODO Auto-generated method stub
		List<FwTaskProcParaLogVo> pagingResult = new ArrayList<FwTaskProcParaLogVo>();
		AssignmentLogVo logVo = null;

		try {
			logVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), AssignmentLogVo.class);
			pagingResult = toolDaoImpl.getProcParam(logVo.getTftlId(), logVo.getTftrlName());
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return Result.success(pagingResult);
	}

	@Override
	public Object getDebugFile(Map<String, Object> map) {
		// TODO Auto-generated method stub
		AssignmentLogVo logVo = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
		OutputStream output = null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			logVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), AssignmentLogVo.class);
			output = response.getOutputStream();
			response.reset();
			response.setContentType("application/text");
			if (StrKit.equals(EnumDbType.ORACLE_DB_TYPE.getDbType(),
					ServiceFacade.getDaoSupport().getDbType().getName())) {
				response.setHeader("Content-disposition",
						"attachment; filename=" + java.net.URLEncoder.encode("debug", "UTF-8") + ".tst");
				output.write(
						getOrclTestScript(logVo.getTftrlName(),
								toolDaoImpl.getProcParam(logVo.getTftlId(), logVo.getTftrlName()))
								.getBytes("UTF-8"));
			} else {
				response.setHeader("Content-disposition",
						"attachment; filename=" + java.net.URLEncoder.encode("debug", "UTF-8") + ".sql");
				output.write(getPgTestScript(logVo.getTftrlName(),
						toolDaoImpl.getProcParam(logVo.getTftlId(), logVo.getTftrlName()), userPrincipal.getLoginName())
								.getBytes("UTF-8"));
			}



		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			try {
				if (null != output) {
					output.close();
				}

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return null;

	}

	private String getPgTestScript(String procedure_name, List<FwTaskProcParaLogVo> procParam, String loginName) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> mList = new ArrayList<Map<String, Object>>();
		try {
			mList = new CommandDbHelper().getProcParam(procedure_name);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		int arg_count = mList.size();
		StringBuilder debug = new StringBuilder();
		debug.append("CREATE OR REPLACE FUNCTION \"_debug_function_" + loginName + "\"($param) \r\n");

		debug.append("  RETURNS \"pg_catalog\".\"record\" AS $BODY$ \r\n");
		debug.append("BEGIN \r\n");
		debug.append("	BEGIN\r\n");
		debug.append("		SELECT * \r\n");
		debug.append("		FROM \r\n");
		debug.append("        " + procedure_name + "(\r\n");

		StringBuilder debug_value = new StringBuilder();
		StringBuilder debug_param = new StringBuilder();
		StringBuilder debug_select = new StringBuilder();

		if (procParam != null && procParam.size() > 0) {
			// 参数类型
			for (FwTaskProcParaLogVo paraLogVo : procParam) {
				Map aMap = mList.stream().filter(n -> n.get("ARGUMENT_NAME").equals(paraLogVo.getTftplName()))
						.findFirst().get();
				String paramType = "";
				if (aMap.get("DATA_TYPE").equals("TIMESTAMP WITHOUT TIME ZONE")) {
					paramType = "TIMESTAMP";
				}
				if (aMap.get("DATA_TYPE").equals("CHARACTER VARYING")) {
					paramType = "VARCHAR";
				}
				if (aMap.get("DATA_TYPE").equals("TEXT")) {
					paramType = "TEXT";
				}
				if (aMap.get("DATA_TYPE").equals("INTEGER")) {
					paramType = "INTEGER";
				}
				if (aMap.get("DATA_TYPE").equals("BIGINT")) {
					paramType = "BIGINT";
				}
				if (aMap.get("DATA_TYPE").equals("NUMERIC")) {
					paramType = "NUMERIC";
				}
				String paramName = paraLogVo.getTftplName().toLowerCase();
				if (paraLogVo.getTftplType().equals("OUT")) {
					if (debug_value.length() == 0) {
						debug_value.append("INTO STRICT ");
					}
					debug_param.append("OUT _" + paramName + " " + paramType + ",");
					debug_value.append("_" + paramName + ",");
					debug_select.append(paramName + ",");
					continue;
				}
				debug.append(
						"           " + paramName + ":='" + paraLogVo.getTftplValue() + "'::"
						+ paramType + ",\r\n");

			}

		}
		if (debug_value.length() > 0) {
			debug_value.deleteCharAt(debug_value.length() - 1);
			debug_param.deleteCharAt(debug_param.length() - 1);
			debug_select.deleteCharAt(debug_select.length() - 1);
		}
		debug.append(") " + debug_value.toString() + " ;\r\n");
		debug.append("		raise EXCEPTION 'rollback' USING errcode = '40000';--code for transaction_rollback\r\n");
		debug.append("		EXCEPTION\r\n ");
		debug.append("			WHEN OTHERS THEN--利用异常回滚\r\n");
		debug.append("			\r\n");
		debug.append("		END;\r\n");
		debug.append("END $BODY$\r\n");
		debug.append("  LANGUAGE plpgsql VOLATILE\r\n");
		debug.append("  COST 100\r\n");
		String gebugStr = debug.toString();
		if (debug_param.indexOf(",") == -1) {
			gebugStr = gebugStr.replace("record", "text");
		}
		if (debug_param.length() == 0) {
			gebugStr = gebugStr.replace("record", "void");
		} else {
			gebugStr = gebugStr.replace("SELECT *", "SELECT " + debug_select.toString());
		}

		return gebugStr.replace(",\r\n)", ")").replace("$param", debug_param.toString()) + "debug.sql";
	}

	@Override
	public String getOrclTestScript(String procedure_name, List<FwTaskProcParaLogVo> procParam) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> mList = new ArrayList<Map<String, Object>>();
		try {
			mList = new CommandDbHelper().getProcParam(procedure_name);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		int arg_count = mList.size();
		StringBuilder debug = new StringBuilder();
		debug.append("PL/SQL Developer Test script 3.0\n" + (arg_count + 5) + "\n" + "BEGIN\n"
				+ "-- Call the procedure\n" + "-- Create by Web Debug Tool\n" + procedure_name + "(");

		StringBuilder debug_value = new StringBuilder();

		if (procParam != null && procParam.size() > 0) {
			// 参数类型
			for (FwTaskProcParaLogVo paraLogVo : procParam) {
				// 更改类型代码 5-string 4-float 12-date
				int type_number = 5;

				Map aMap = mList.stream().filter(n -> n.get("ARGUMENT_NAME").equals(paraLogVo.getTftplName()))
						.findFirst().get();

				if (aMap.get("DATA_TYPE").equals("DATE")) {
					type_number = 12;
				}
				if (aMap.get("IN_OUT").equals("IN/OUT") && paraLogVo.getTftplType().equals("OUT")) {
					continue;
				}
				debug.append("\n" + paraLogVo.getTftplName() + "=> :" + paraLogVo.getTftplName() + ",");

				debug_value.append(
						"\n" + paraLogVo.getTftplName() + "\n1\n" + paraLogVo.getTftplValue() + "\n" + type_number);

			}
		}
		debug.append(");\nEND;\n" + arg_count + debug_value.toString() + "\n0" + "debug.tst");
		return debug.toString().replace(",)", ")");
	}

	@Override
	public Object getCommandInfo(CommandInfoVo infoVo) {
		// TODO Auto-generated method stub
		PagingResult<CommandList> pagingResult = new PagingResult<CommandList>();
		Pager pager = Pager.byPage(infoVo.getOffset(), infoVo.getLimit());
		pager.setPageNo(infoVo.getOffset());
		pagingResult = toolDaoImpl.getCommandList(infoVo.getTclCode(), infoVo.getTclName(), pager);
		return Result.success(pagingResult);
	}

	@Override
	public Object exportCommandConfig(CommandInfoVo infoVo) {
		// TODO Auto-generated method stub
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		String filePath = System.getProperty("catalina.home") + File.separator + "storage" + File.separator + "zip";
		File tempFile = new File(filePath);
		if (!tempFile.exists()) {
			tempFile.mkdirs();
		}
		tempFile = new File(
				FilePathKit.join(filePath, infoVo.getTclCode() + ".zip"));

		FileOutputStream zipStream = null;
		InputStream inputStream = null;
		String fullPath = context.getRequest().getScheme() + "://" + context.getRequest().getServerName() + ":"
				+ context.getRequest().getServerPort() + "/";
		String realPath = null;
		try {
			if (!tempFile.exists()) {
				tempFile.createNewFile();
			}
			// output = response.getOutputStream();
			ByteArrayOutputStream mStream = exportCommand(infoVo.getTclCode());
			zipStream = new FileOutputStream(tempFile);
			mStream.writeTo(zipStream);

			inputStream = new FileInputStream(FilePathKit.join(filePath, infoVo.getTclCode() + ".zip"));
			realPath = ServiceFacade.getStorageService()
					.uploadPublicFile(FilePathKit.join("comp" + File.separator + "zip", infoVo.getTclCode() + ".zip"),
							inputStream, false);
			tempFile.delete();
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		} finally {
			try {
				if (null != zipStream) {
					zipStream.close();
				}

				if (null != inputStream) {
					inputStream.close();
				}

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		return Result.success(fullPath + ServiceFacade.getStorageService().getOpenFileUrl(realPath));
	}

	private ByteArrayOutputStream exportCommand(String cmdCode) throws IOException {
		// TODO Auto-generated method stub
		StringBuilder zlpzStr = new StringBuilder();
		// 初始删除语句
		zlpzStr.append("delete from T_COMMAND_LIST where TCL_CODE in ('" + cmdCode + "');\n");
		zlpzStr.append(
				"delete from T_PROCEDURE_LIST T where T.WPL_CODE in (select r.wpl_code from T_COMMAND_ATION_PROCE r where r.tcl_code='"
						+ cmdCode + "');\n");
		zlpzStr.append("delete from T_COMMAND_ACTION_FLOW where TCL_CODE in ('" + cmdCode + "');\n");
		zlpzStr.append("delete from T_COMMAND_ATION_PROCE where TCL_CODE in ('" + cmdCode + "');\n\n");

		CommandDbHelper mDbHelper = new CommandDbHelper();
		Map mCmdInfo = mDbHelper.getCommandInfo(cmdCode);
		// 指令信息insert语句
		zlpzStr.append(String.format(
				"insert into T_COMMAND_LIST(TCL_CODE, TCL_NAME, TCL_TYPE, TCL_DE_INPUT, TCL_REMARK, TCL_SYS_FLAG, TCL_CLASSIFY)"
						+ " values('%s','%s','%s','%s','%s','%s','%s');\n\n",
				StrKit.toString(mCmdInfo.get("TCL_CODE")), StrKit.toString(mCmdInfo.get("TCL_NAME")),
				StrKit.toString(mCmdInfo.get("TCL_TYPE")), StrKit.toString(mCmdInfo.get("TCL_DE_INPUT")),
				StrKit.toString(mCmdInfo.get("TCL_REMARK")), StrKit.toString(mCmdInfo.get("TCL_SYS_FLAG")),
				StrKit.toString(mCmdInfo.get("TCL_CLASSIFY"))));
		List<Map<String, Object>> mActionList = mDbHelper.getCommandAction(cmdCode);

		if (mActionList != null && mActionList.size() > 0) {
			for (Map mAction : mActionList) {
				zlpzStr.append(String.format(
						"insert into T_COMMAND_ACTION(TCL_CODE, TOA_CODE, TCA_INDEX, TCA_ERR_ACTION, TCA_TYPE, TCA_PARA_TYPE)"
								+ " values('%s','%s','%s','%s','%s','%s');\n",
						StrKit.toString(mAction.get("TCL_CODE")), StrKit.toString(mAction.get("TOA_CODE")),
						StrKit.toString(mAction.get("TCA_INDEX")), StrKit.toString(mAction.get("TCA_ERR_ACTION")),
						StrKit.toString(mAction.get("TCA_TYPE")), StrKit.toString(mAction.get("TCA_PARA_TYPE"))));
			}
		}
		zlpzStr.append("\n");
		List<Map<String, Object>> mActionParamList = mDbHelper.getCommandActionParam(cmdCode);
		if (mActionParamList != null && mActionParamList.size() > 0) {
			for (Map mAction : mActionList) {
				zlpzStr.append(String.format(
						"insert into T_OPERATION_ACTION(TOA_CODE, TOA_NAME, TOA_MSG_CODE, TOA_PARAM_CODE, TOA_PARAM_LEN, TOA_TYPE, TOA_REMARK, TOA_CLASSIFY, ID)"
								+ "  values('%s','%s','%s','%s','%s','%s','%s','%s','%s');\n",
						StrKit.toString(mAction.get("TOA_CODE")), StrKit.toString(mAction.get("TOA_NAME")),
						StrKit.toString(mAction.get("TOA_MSG_CODE")), StrKit.toString(mAction.get("TOA_PARAM_CODE")),
						StrKit.toString(mAction.get("TOA_PARAM_LEN")), StrKit.toString(mAction.get("TOA_TYPE")),
						StrKit.toString(mAction.get("TOA_REMARK")), StrKit.toString(mAction.get("TOA_CLASSIFY")),
						StrKit.toString(mAction.get("ID"))));
			}
		}
		zlpzStr.append("\n");
		List<Map<String, Object>> mFlowList = mDbHelper.getCommandActionFlow(cmdCode);
		if (mFlowList != null && mFlowList.size() > 0) {
			for (Map mFlow : mFlowList) {
				zlpzStr.append(String.format(
						"insert into T_COMMAND_ACTION_FLOW(TCL_CODE, TOA_CODE, TCAF_FLOW_CODE, TCAF_NEXT_FLOW, TCAF_REMARK)"
								+ "  values('%s','%s','%s','%s','%s');\n",
						StrKit.toString(mFlow.get("TCL_CODE")), StrKit.toString(mFlow.get("TOA_CODE")),
						StrKit.toString(mFlow.get("TCAF_FLOW_CODE")),
						StrKit.toString(mFlow.get("TCAF_NEXT_FLOW")),
						StrKit.toString(mFlow.get("TCAF_REMARK"))));
			}
		}
		zlpzStr.append("\n");
		List<Map<String, Object>> mProcList = mDbHelper.getCommandProc(cmdCode);
		Map<String, String> mProcFile = new HashMap();
		if (mProcList != null && mProcList.size() > 0) {
			List<String> procNames = new ArrayList<String>();
			for (Map mProc : mProcList) {
				String name = StrKit.toString(mProc.get("WPL_CODE"));
				if (procNames.indexOf(name) == -1) {
					// 存储过程insert语句
					zlpzStr.append(String.format(
							"insert into T_PROCEDURE_LIST( WPL_CODE, WPL_NAME, WPL_TYPE, WPL_REMARK, WPL_DESC, ID) "
									+ "values('%s','%s','%s','%s','%s','%s');\n",
							StrKit.toString(mProc.get("WPL_CODE")), StrKit.toString(mProc.get("WPL_NAME")),
							StrKit.toString(mProc.get("WPL_TYPE")), StrKit.toString(mProc.get("WPL_REMARK")),
							StrKit.toString(mProc.get("WPL_DESC")), StrKit.toString(mProc.get("ID"))));
				}
				procNames.add(name);
			}
			zlpzStr.append("\n");
			for (Map mProc : mProcList) {
				zlpzStr.append(String.format(
						"insert into T_COMMAND_ATION_PROCE(WPL_CODE, TCL_CODE, TOA_CODE, TOA_INDEX)"
								+ " values('%s','%s','%s','%s');\n",
						StrKit.toString(mProc.get("WPL_CODE")), StrKit.toString(mProc.get("TCL_CODE")),
						StrKit.toString(mProc.get("TOA_CODE")), StrKit.toString(mProc.get("TOA_INDEX"))));
			}
			List<Map<String, Object>> mProcContentList = toolDaoImpl.getUserSource(procNames);
			if (mProcContentList != null && mProcContentList.size() > 0) {
				for (Map mProcContent : mProcContentList) {
					String name = StrKit.toString(mProcContent.get("NAME"));
					String line = StrKit.toString(mProcContent.get("LINE"));
					String text = StrKit.toString(mProcContent.get("TEXT"));
					if (line.equals("1")) {
						text = "CREATE OR REPLACE " + text;
					}
					if (mProcFile.containsKey(name)) {
						mProcFile.put(name, mProcFile.get(name) + text);
					} else {
						mProcFile.put(name, text);
					}
				}
			}
		}
		Map<String, byte[]> mOutStream = new HashMap();
		for (String key : mProcFile.keySet()) {
			mOutStream.put(key + ".txt", mProcFile.get(key).getBytes("UTF-8"));
		}
		mOutStream.put("zlpz.txt", zlpzStr.toString().getBytes("UTF-8"));
		ByteArrayOutputStream outStream = compress(mOutStream);
		return outStream;
	}

	/**
	 * 压缩文件并返回文件流
	 *
	 * @param map 文件2进制流Map
	 * @return 返回压缩后的文件流
	 * @throws IOException
	 * @author caojf
	 */
	public ByteArrayOutputStream compress(Map<String, byte[]> map) throws IOException {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		ZipOutputStream zipOut = new ZipOutputStream(byteArrayOutputStream);
		Set<Map.Entry<String, byte[]>> entries = map.entrySet();
		for (Map.Entry<String, byte[]> entry : entries) {
			zipOut.putNextEntry(new ZipEntry(entry.getKey()));
			zipOut.write(entry.getValue());
		}
		zipOut.close();
		return byteArrayOutputStream;
	}


}
