package moredev.common.cls.command;

import java.io.Serializable;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.algorithm.enums.AlgorParamType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.MCConstants;

public class 	CommandOperator implements Serializable {
	private final Log log = LogFactory.getLog(CommandOperator.class);

	// 数据库操作对象，不进行序列化
	private CommandDbHelper mCommandDbHelper;
	/*
	 * 1.当前参数(_CURRENT_PARAM)：仅对当前动作有效 2.系统参数集(_SYS_PARAM)：初始化赋值，总是有效
	 * 3.指令参数集(_CMD_PARAM)：当前指令内有效，初始化指令清空，指令执行完清空
	 * 4.指令集参数集(_CMD_SET_PARAM)：当前指令集内有效，切换工作中心清空
	 * 5.最后动作参数集(_LAST_PARAM)：当前指令内有效，执行过最后动作后清空，指令执行完清空
	 * 6.输出参数集(_OUT_PARAM)：当前指令内有效，指令执行完清空 当前参数>系统参数集>指令参数集>指令集参数集>最后动作参数集>输出参数集
	 */
	private Map<String, Object> _SYS_PARAM, _CURRENT_PARAM, _CMD_PARAM, _CMD_SET_PARAM, _LAST_PARAM, _OUT_PARAM;

	// 获取当前参数列表
	public Map<String, Map> getParams() {
		Map<String, Map> mMap = new HashMap<String, Map>();
		mMap.put("_SYS_PARAM", _SYS_PARAM);
		mMap.put("_CURRENT_PARAM", _CURRENT_PARAM);
		mMap.put("_CMD_PARAM", _CMD_PARAM);
		mMap.put("_CMD_SET_PARAM", _CMD_SET_PARAM);
		mMap.put("_LAST_PARAM", _LAST_PARAM);
		mMap.put("_OUT_PARAM", _OUT_PARAM);
		return mMap;
	}

	public static HttpServletRequest request;

	/*
	 * 1.M_SERVER_SN(VARCHAR) 当前服务SN 2.M_SERVER_PORT(VARCHAR) 当前服务端口
	 * 3.M_DEVICE_SN(VARCHAR) 当前设备SN 4.M_DEVICE_PORT(VARCHAR) 当前设备端口
	 * 5.M_WORKSTATION_SN(VARCHAR) 当前工作中心SN 6.M_WORKSTATION_NAME(VARCHAR) 当前工作中名称
	 * 7.M_CUR_CMD_CODE(VARCHAR) 当前指令代码 8.M_CUR_CMD_NAME(VARCHAR) 当前指令名称
	 * 9.M_CUR_CMD_ID(VARCHAR) 当前指令本次执行唯一标识（GUID） 10.M_CUR_CMD_STTIME (datetime)
	 * 指令开始时间
	 */
	private String mEmpNo, mEmpId, mDataAuth, mServerIp, mServerMac, mClientIp, mClientMac;
	// 当前工作中心所有有权限的指令集合
	private List<String> mCommandList;
	// 当前指令
	private CommandModel mCurrentCommand;

	// 获取当前指令
	public CommandModel getCurrentCommand() {
		return this.mCurrentCommand;
	}

	// 类型 车间/仓库
	private int cmdType;

	public void setCmdType(int cmdType) {
		this.cmdType = cmdType;
	}

	// 指令消息
	private CommandMessage mMessage;
	// 分支动作之前的动作
	private ActionModel mErrBeforeAction;
	// 最后NG信息
	private String mLastNgMessage;
	// 日志记录工具
	private CommandLogHelper mLogHelper;
	// 语言列表
	private Map<String, String> mLangMap;
	// 语言类型 zh_CN/en_US
	private String mLangType;

	public Map<String, String> getmLangMap() {
		return mLangMap;
	}

	public void setmLangMap(Map<String, String> mLangMap) {
		this.mLangMap = mLangMap;
	}

	public String getmLangType() {
		return mLangType;
	}

	public void setmLangType(String mLangType) {
		this.mLangType = mLangType;
	}

	// 获取指令消息
	public CommandMessage getMessage() {
		return mMessage;
	}

	/**
	 * @Description: 构造函数
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public CommandOperator(String mEmpNo, String mEmpId, String mDataAuth, String mServerIp, String mServerMac,
			String mClientIp, String mClientMac, int cmdType) {

		this.mEmpId = mEmpId;
		this.mEmpNo = mEmpNo;
		this.mDataAuth = mDataAuth;
		this.mClientIp = mClientIp;
		this.mClientMac = mClientMac;
		this.mServerIp = mServerIp;
		this.cmdType = cmdType;

		if (StrKit.isEmpty(this.mServerIp)) {
			this.mServerIp = getCurrentIp();
		}

		this.mServerMac = mServerMac;
		if (StrKit.isEmpty(this.mServerMac)) {
			if ("".equals(MCConstants.SERVER_MAC)) {
				MCConstants.SERVER_MAC = getCurrentMac();
				this.mServerMac = MCConstants.SERVER_MAC;
			} else {
				this.mServerMac = MCConstants.SERVER_MAC;
			}

		}

		// 初始化参数集合
		_SYS_PARAM = new HashMap();
		_CURRENT_PARAM = new HashMap();
		_CMD_PARAM = new HashMap();
		_CMD_SET_PARAM = new HashMap();
		_LAST_PARAM = new HashMap();
		_OUT_PARAM = new HashMap();
		mMessage = new CommandMessage();

		mCommandDbHelper = new CommandDbHelper();
		// 记录服务器mac和ip信息
		mLogHelper = new CommandLogHelper(this.mServerMac, this.mServerIp, this.mClientMac, this.mClientIp);
		mLogHelper.SaveFrameworkPor();

		// init();
	}

	/**
	 * @Description: 指令系统初始化
	 * @Param: mEmpNo:员工号 mEmpId:员工ID mDataAuth:组织机构
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private CommandMessage init() {
		// 系统参数
		_SYS_PARAM.clear();
		_SYS_PARAM.put("M_SERVER_SN", this.mServerIp);
		_SYS_PARAM.put("M_DEVICE_SN", this.mClientIp);
		_SYS_PARAM.put("M_SERVER_MAC", this.mServerMac);
		_SYS_PARAM.put("M_EMP", this.mEmpNo);
		_SYS_PARAM.put("M_EMP_ID", this.mEmpId);
		_SYS_PARAM.put("M_DATA_AUTH", this.mDataAuth);
		Object locale = null;
		try {
			if (StrKit.isNotBlank(this.mLangType)) {
				locale = mLangType;
			} else {
				locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
			}
		} catch (Exception ex) {

		}
		if (locale == null) {
			_SYS_PARAM.put("M_LANG", "zh_CN");
		} else {
			_SYS_PARAM.put("M_LANG", locale.toString());
		}
		// 当前参数
		_CURRENT_PARAM.clear();
		// 指令参数
		_CMD_PARAM.clear();
		// 指令集参数
		_CMD_SET_PARAM.clear();
		// 最后动作参数
		_LAST_PARAM.clear();
		// 输出参数
		_OUT_PARAM.clear();
		mCurrentCommand = null;

		mMessage.setTipsMessage(getLangText("INPUT WORKSTATION"));
		return mMessage;
	}

	/**
	 * @Description: 初始化工作中心
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private CommandMessage initWorkStation(String wrokStationSn) {
		Map param = new HashMap();
		param.put("WORKSTATION", wrokStationSn);
		mCommandList = mCommandDbHelper.getCommandList(_SYS_PARAM.get("M_EMP_ID").toString(), param, 1, this.mDataAuth);
		try {
			log.info("initWorkStation::::" + JsonKit.toJson(mCommandList));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Map mMap = mCommandDbHelper.getWorkStationInfo(wrokStationSn, 1, this.mDataAuth);
		if (mMap == null) {
			mMessage.setTipsMessage(getLangText("INPUT WORKSTATION"));
			mMessage.setReturnMessage(getLangText("WORKSTATION NG"));
			mMessage.setFlag(false);
			return mMessage;
		}
		// 当前参数
		_CURRENT_PARAM.clear();
		// 指令参数
		_CMD_PARAM.clear();
		// 指令集参数
		_CMD_SET_PARAM.clear();
		// 最后动作参数
		_LAST_PARAM.clear();
		// 输出参数
		_OUT_PARAM.clear();

		_SYS_PARAM.put("M_WORK_STATIONSN", mMap.get("AREA_SN"));
		_SYS_PARAM.put("M_WORK_STATIONID", mMap.get("ID"));// wxw将工作中心的ID改为CA_ID
		_SYS_PARAM.put("M_WORKSTATION_NAME", mMap.get("AREA_NAME"));
		_SYS_PARAM.put("M_GROUP_CODE", mMap.get("CA_GROUP"));

		mMessage.setTipsMessage(getLangText("INPUT CMD"));
		mMessage.setReturnMessage(getLangText("WORKSTATION OK"));

//        _CMD_SET_PARAM.put("M_EMP", this.mEmpNo);
//        _CMD_SET_PARAM.put("M_EMP_ID", this.mEmpId);
//        _CMD_SET_PARAM.put("M_DATA_AUTH", this.mDataAuth);

		this.mCurrentCommand = null;
		return mMessage;
	}

	/**
	 * @Description: 初始化仓库
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private CommandMessage initWhCode(String whCode) {
		Map param = new HashMap();
		param.put("WH_CODE", whCode);
		mCommandList = mCommandDbHelper.getCommandList(_SYS_PARAM.get("M_EMP_ID").toString(), param, 2, this.mDataAuth);
		try {
			log.info("CommandMessage::::" + JsonKit.toJson(mCommandList));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Map mMap = mCommandDbHelper.getWorkStationInfo(whCode, 2, this.mDataAuth);
		if (mMap == null) {
			mMessage.setTipsMessage(getLangText("INPUT WHCODE"));
			mMessage.setReturnMessage(getLangText("WHCODE NG"));
			mMessage.setFlag(false);
			return mMessage;
		}
		// 当前参数
		_CURRENT_PARAM.clear();
		// 指令参数
		_CMD_PARAM.clear();
		// 指令集参数
		_CMD_SET_PARAM.clear();
		// 最后动作参数
		_LAST_PARAM.clear();
		// 输出参数
		_OUT_PARAM.clear();

		_SYS_PARAM.put("M_WH_CODE", mMap.get("AREA_SN"));// 仓库

		mMessage.setTipsMessage(getLangText("INPUT CMD"));
		mMessage.setReturnMessage(getLangText("WHCODE OK"));

		this.mCurrentCommand = null;
		return mMessage;
	}

	/**
	 * @Description: 初始化单据类型
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public CommandMessage initDocType(String docType) {
		Map param = new HashMap();
		param.put("DOC_TYPE", docType);
		param.put("WH_CODE", _SYS_PARAM.get("M_WH_CODE").toString());
		mCommandList = mCommandDbHelper.getCommandList(_SYS_PARAM.get("M_EMP_ID").toString(), param, 3, this.mDataAuth);
		try {
			log.info("initDocType::::" + JsonKit.toJson(mCommandList));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Map mMap = mCommandDbHelper.getWorkStationInfo(docType, 3, this.mDataAuth);
		if (mMap == null) {
			mMessage.setTipsMessage(getLangText("INPUT DOCTYPE"));
			mMessage.setReturnMessage(getLangText("DOCTYPE NG"));
			mMessage.setFlag(false);
			return mMessage;
		}
		// 当前参数
		_CURRENT_PARAM.clear();
		// 指令参数
		_CMD_PARAM.clear();
		// 指令集参数
		_CMD_SET_PARAM.clear();
		// 最后动作参数
		_LAST_PARAM.clear();
		// 输出参数
		_OUT_PARAM.clear();

		_SYS_PARAM.put("M_DOC_TYPE", mMap.get("DOC_TYPE"));// 单据类型

		mMessage.setTipsMessage(getLangText("INPUT CMD"));
		mMessage.setReturnMessage(getLangText("DOCTYPE OK"));

		this.mCurrentCommand = null;
		return mMessage;
	}

	/**
	 * @Description: 初始化单据
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public CommandMessage initDocNo(String docNo) {
		Map mMap = mCommandDbHelper.getWorkStationInfo(docNo, 4, this.mDataAuth);
		if (mMap == null) {
			mMessage.setTipsMessage(getLangText("INPUT DOCNO"));
			mMessage.setReturnMessage(getLangText("DOCNO NG"));
			mMessage.setFlag(false);
			return mMessage;
		}
		// 当前参数
		_CURRENT_PARAM.clear();
		// 指令参数
		_CMD_PARAM.clear();
		// 指令集参数
		_CMD_SET_PARAM.clear();
		// 最后动作参数
		_LAST_PARAM.clear();
		// 输出参数
		_OUT_PARAM.clear();

		_SYS_PARAM.put("M_DOC_NO", mMap.get("DOC_NO"));// 单据号

		mMessage.setTipsMessage(getLangText("INPUT CMD"));
		mMessage.setReturnMessage(getLangText("DOCNO OK"));

		this.mCurrentCommand = null;
		return mMessage;
	}

	/**
	 * @Description: 初始化指令
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private CommandMessage initCommand(String cmdCode) {
		if (mCommandList.indexOf(cmdCode) == -1) {
			try {
				log.info("initCommand::::" + JsonKit.toJson(mCommandList));
				log.info("initCommand::::" + cmdCode);
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			mMessage.setReturnMessage(getLangText("CMD NG") + " No executive authority or Command not exists");
			mMessage.setTipsMessage(getLangText("INPUT CMD"));
			mMessage.setFlag(false);
			return mMessage;
		}
		mCurrentCommand = getCommandInfo(cmdCode);
		// 设置系统参数
		_SYS_PARAM.put("M_CUR_CMD_CODE", mCurrentCommand.getCommandCode());
		_SYS_PARAM.put("M_CUR_CMD_NAME", mCurrentCommand.getCommandName());
		_SYS_PARAM.put("M_CUR_CMD_ID", IdKit.simpleUUID());
		_SYS_PARAM.put("M_CUR_CMD_STTIME", DateKit.now());
		// _SYS_PARAM.put("M_WH_CODE", "WMS");
		_OUT_PARAM.clear();
		_LAST_PARAM.clear();
		_CMD_PARAM.clear();
		_CURRENT_PARAM.clear();
		// 执行指令初始化动作 COMMANDINIT
		try {
			mLogHelper.getTaskLogModel().TFTL_PROCE_DATE = mLogHelper.getNowTime();
			execCommandAction();
			mLogHelper.getTaskLogModel().TFTL_PROCE_EN_DATE = mLogHelper.getNowTime();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		if (mMessage.getFlag()
				&& (mMessage.getReturnMessage().equals("OK") || mMessage.getReturnMessage().equals(""))) {
			mMessage.setReturnMessage(mCurrentCommand.getCommandName() + " OK");
			mMessage.setTipsMessage(getLangText(mCurrentCommand.getNextAction().getActionMessage()));
		}
		if (mMessage.getFlag() == false) {
			// mMessage.setTipsMessage(CommMethod.getText("INPUT CMD"));
			exitCommand();
		}
		return mMessage;
	}

	/**
	 * @Description: 退出指令
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private void exitCommand() {
		this.mCurrentCommand = null;
		mMessage.setTipsMessage(getLangText("INPUT CMD"));
		_LAST_PARAM.clear();
		_CURRENT_PARAM.clear();
		_OUT_PARAM.clear();
		_CMD_PARAM.clear();
	}

	/**
	 * @Description: 初始化存储过程参数, 给存储过程赋值当前各个参数集的参数 * 1.当前参数(_CURRENT_PARAM)：仅对当前动作有效
	 *               * 2.系统参数集(_SYS_PARAM)：初始化赋值，总是有效 *
	 *               3.指令参数集(_CMD_PARAM)：当前指令内有效，初始化指令清空，指令执行完清空 *
	 *               4.指令集参数集(_CMD_SET_PARAM)：当前指令集内有效，切换工作中心清空 *
	 *               5.最后动作参数集(_LAST_PARAM)：当前指令内有效，执行过最后动作后清空，指令执行完清空 *
	 *               6.输出参数集(_OUT_PARAM)：当前指令内有效，指令执行完清空 *
	 *               当前参数>系统参数集>指令参数集>指令集参数集>最后动作参数集>输出参数集
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private void initProcedureParams(ProcedureModel proc) {
		for (String key : _OUT_PARAM.keySet()) {
			proc.setProcParamValue(key, _OUT_PARAM.get(key));
		}
		for (String key : _LAST_PARAM.keySet()) {
			proc.setProcParamValue(key, _LAST_PARAM.get(key));
		}
		for (String key : _CMD_SET_PARAM.keySet()) {
			proc.setProcParamValue(key, _CMD_SET_PARAM.get(key));
		}
		for (String key : _CMD_PARAM.keySet()) {
			proc.setProcParamValue(key, _CMD_PARAM.get(key));
		}
		for (String key : _SYS_PARAM.keySet()) {
			proc.setProcParamValue(key, _SYS_PARAM.get(key));
		}
		for (String key : _CURRENT_PARAM.keySet()) {
			proc.setProcParamValue(key, _CURRENT_PARAM.get(key));
		}
	}

	/**
	 * @Description: 结果OK的时候，按参数保存方式更新参数
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private void updateParamInfo(ActionModel nextAction) {
		String _currentText = StrKit.toString(_CURRENT_PARAM.get(nextAction.getActionParam()));
		String _currentParam = nextAction.getActionParam();
		if (StrKit.isEmpty(_currentParam)) {
			return;
		}
		String _currentParamSaveType = nextAction.getParamSaveType();
		// 参数保存方式 指令集
		if ("01".equals(_currentParamSaveType)) {
			// 赋值指令集参数集
			_CMD_SET_PARAM.put(_currentParam, _currentText);
		}
		// 参数保存方式 指令
		if ("02".equals(_currentParamSaveType)) {
			// 赋值指令参数集
			_CMD_PARAM.put(_currentParam, _currentText);
		}
		// 参数保存方式 循环至最后动作
		if ("03".equals(_currentParamSaveType)) {
			// 赋值最后动作参数集
			if (_LAST_PARAM.get(_currentParam + "_ALL_DATA") != null) {
				_LAST_PARAM.put(_currentParam + "_ALL_DATA",
						_LAST_PARAM.get(_currentParam + "_ALL_DATA").toString() + "|" + _currentText);
			} else {
				_LAST_PARAM.put(_currentParam + "_ALL_DATA", _currentText);
			}
			_LAST_PARAM.put(_currentParam, _currentText);
		}
		// 参数保存方式 最后动作
		if ("04".equals(_currentParamSaveType)) {
			// 赋值最后动作参数集
			_LAST_PARAM.put(_currentParam, _currentText);

		}

		if (nextAction.getActionType().indexOf("A") > -1) {
			_LAST_PARAM.clear();
			_OUT_PARAM.clear();
		}
	}

	/**
	 * @Description: 执行当前指令动作 成功提交|失败回滚
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private CommandMessage execCommandAction() throws SQLException {
		ActionModel nextAction = mCurrentCommand.getNextAction();
		mLogHelper.addOptLog("execCommandAction[" + this.getCurrentCommand().getCommandCode() + ": "
				+ nextAction.getActionCode() + "] Start");
		List<ProcedureParamModel> params;
		String nextActionCode = "";
		for (ProcedureModel proc : nextAction.getProceList()) {

			mLogHelper.addOptLog("execProcedure[" + proc.getProcCode() + "] Start");
			proc = SerializationUtils.clone(proc);
			mLogHelper.addOptLog("initProcedure[" + proc.getProcCode() + "] Start");
			// 初始化存储过程参数
			initProcedureParams(proc);
			mLogHelper.InsertProc(proc);
			mLogHelper.InsertProcPara(proc.getProcParams());
			mLogHelper.addOptLog("initProcedure[" + proc.getProcCode() + "] End");
			try {
				params = mCommandDbHelper.execProcedure(proc);
				params.forEach(n -> {
					// 给输出参数集合赋值
					_OUT_PARAM.put(n.getParamName(), n.getParamValue());
				});
				mLogHelper.UpdateProcPara(params);
				ProcedureParamModel flowcodeParam = null;
				if (params.stream().filter(n -> n.getParamName().equals("FLOWCODE")).count() > 0) {
					flowcodeParam = params.stream().filter(n -> n.getParamName().equals("FLOWCODE")).findFirst().get();
				}
				if (params.stream().filter(n -> n.getParamName().equals("DEFAULTINPUT")).count() > 0) {
					mMessage.setDefaultInput(
							StrKit.toString(params.stream().filter(n -> n.getParamName().equals("DEFAULTINPUT"))
									.findFirst().get().getParamValue()).replace("@@", ""));
				}
				// 返回的RES
				if (params.stream().filter(n -> n.getParamName().equals("RES")).count() > 0) {
					String res = params.stream().filter(n -> n.getParamName().equals("RES")).findFirst().get()
							.getParamValue().toString();
					mMessage.setReturnMessage(res);

					if (mMessage.getReturnMessage().startsWith("OK") == false) {
						mMessage.setFlag(false);
						// mCommandDbHelper.rollback();
						// 分支动作
						if (StrKit.isNotEmpty(nextAction.getErrAction())) {
							String flowcode = flowcodeParam == null ? ""
									: StrKit.toString(flowcodeParam.getParamValue());
							// 存在流程码且流程码不在指令动作配置里面的时候，停留在当前动作，不执行分支动作
							if ("".equals(flowcode) || nextAction.getFlowList().stream()
									.filter(n -> n.getFlowCode().equals(flowcode)).count() > 0) {

								// 分支动作只执行一层
								if (mErrBeforeAction != null) {
									mCurrentCommand.setNextAction(SerializationUtils.clone(mErrBeforeAction));
									mErrBeforeAction = null;
								} else {
									mErrBeforeAction = SerializationUtils.clone(nextAction);
									mCurrentCommand.setNextAction(mCurrentCommand.getActionList().stream()
											.filter(n -> n.getActionCode().equals(nextAction.getErrAction()))
											.findFirst().get());
									_CURRENT_PARAM.put(mCurrentCommand.getNextAction().getActionParam(),
											_CURRENT_PARAM.get(mErrBeforeAction.getActionParam()));
									mMessage.setFlag(true);
									mLastNgMessage = mMessage.getReturnMessage();
									return execCommandAction();
								}
							}
						}
						if (mErrBeforeAction != null) {
							mMessage.setReturnMessage(mLastNgMessage + " | " + mMessage.getReturnMessage());
							mCurrentCommand.setNextAction(SerializationUtils.clone(mErrBeforeAction));
							mErrBeforeAction = null;
						}
						break;
					} else {
						mErrBeforeAction = null;
					}
					if (mMessage.getReturnMessage().equals("OK") && !nextAction.getActionCode().equals("COMMANDINIT")) {
						mMessage.setReturnMessage(getLangText(nextAction.getActionMessage()) + " OK");
					}
					mMessage.setExpandMessage(res);
				}
				// mCommandDbHelper.commit();
				// 有flowcode的情况
				if (flowcodeParam != null && flowcodeParam.getParamValue() != null) {
					String flowcode = StrKit.toString(flowcodeParam.getParamValue());
					if (nextAction.getFlowList().stream().filter(n -> n.getFlowCode().equals(flowcode)).count() > 0) {
						nextActionCode = nextAction.getFlowList().stream().filter(n -> n.getFlowCode().equals(flowcode))
								.findFirst().get().getNextActionCode();
						break;
					} else if (nextAction.getFlowList().size() == 0) {

					} else {
						nextActionCode = nextAction.getActionCode();
						break;
					}
				}
			} catch (NullPointerException e) {
				TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
				mMessage.setReturnMessage("java.lang.NullPointerException");
				mMessage.setFlag(false);
				// mCommandDbHelper.rollback();
				break;
			} catch (Exception e) {
				mMessage.setReturnMessage(e.getMessage());
				mMessage.setFlag(false);
				// mCommandDbHelper.rollback();
				break;
			} finally {
				mLogHelper.UpdateProc(proc);
				mLogHelper.addOptLog("execProcedure[" + proc.getProcCode() + "] End");
			}
		}
		mLogHelper.getTaskLogModel().TFTL_OUT_DATE = mLogHelper.getNowTime();
		// 执行成功状态
		if (mMessage.getFlag()) {
			// 更新参数
			updateParamInfo(nextAction);
			// 如果是退出指令类型
			if (nextAction.getActionType().indexOf("B") > -1) {
				// 退出当前指令
				exitCommand();
			} else {
				if (!"".equals(nextActionCode)) {
					String _nextActionCode = nextActionCode;
					mCurrentCommand.setNextAction(mCurrentCommand.getActionList().stream()
							.filter(n -> n.getActionCode().equals(_nextActionCode)).findFirst().get());
				} else if (nextAction.getParamSaveType().equals("03")) {
					// 如果是循环到最后动作，则停留在当前动作
				} else {
					int idx = nextAction.getActionIndex() + 1;
					if (idx > mCurrentCommand.getActionList().size() - 1) {
						idx = 1;
					}
					int _idx = idx;
					mCurrentCommand.setNextAction(mCurrentCommand.getActionList().stream()
							.filter(n -> n.getActionIndex() == _idx).findFirst().get());
				}

			}
		}
		// 动作完成清空当前参数
		_CURRENT_PARAM.clear();
		mLogHelper.getTaskLogModel().TFTL_OUT_EN_DATE = mLogHelper.getNowTime();
		if (mCurrentCommand != null) {
			mMessage.setTipsMessage(getLangText(mCurrentCommand.getNextAction().getActionMessage()));
		}
		mLogHelper.addOptLog("execCommandAction[" + nextAction.getActionCode() + "] End");
		return mMessage;
	}

	// 输入值
	private CommandMessage inputString(String text) throws SQLException {
		_CURRENT_PARAM.put(mCurrentCommand.getNextAction().getActionParam(), text);
		_OUT_PARAM.put("M_PART_DESC", "");
		mMessage = execCommandAction();
		return mMessage;
	}

	/**
	 * @Description: 指令输入值操作
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public CommandMessage input(String text) {

		try {
			mCommandDbHelper.initConn();
			// log初始化
			mLogHelper.initInfo(this.mEmpId);
			mLogHelper.setSaveOptLog("1".equals(_SYS_PARAM.get("_LOG")));
			// mLogHelper.setSaveOptLog(true);
			mLogHelper.getTaskLogModel().TFTL_NAME = text;
			// message 初始化 begin
			mMessage.setInputString(text);
			mMessage.setFlag(true);
			mMessage.setReturnMessage("");
			mMessage.setTipsMessage("");
			mMessage.setDefaultInput("");
			mMessage.setExpandMessage("");
			// message 初始化 end
			// 任务开始时间
			mLogHelper.getTaskLogModel().TFTL_PROCE_DATE = mLogHelper.getNowTime();
			if ("INIT".equals(text.toUpperCase())) {
				init();
				return mMessage;
			}
			// 判断类型
			if (this.cmdType == 1) {
				// 车间
				// 初始化工作中心
				if (_SYS_PARAM.get("M_WORK_STATIONSN") == null) {
					initWorkStation(text);
					return mMessage;
				}
			} else if (this.cmdType == 2) {
				// 初始化仓库
				if (_SYS_PARAM.get("M_WH_CODE") == null) {
					initWhCode(text);
					return mMessage;
				}
			}
			if ("EXIT".equals(text.toUpperCase())) {
				exitCommand();
				if (mMessage.getReturnMessage().equals("")) {
					mMessage.setReturnMessage("EXIT OK");
				}
				return mMessage;
			}
			if (this.mCurrentCommand == null || this.mCommandList.indexOf(text) > -1) {
				initCommand(text);
				return mMessage;
			}
			mLogHelper.addOptLog("inputString(" + text + ") Start");
			inputString(text);
			mLogHelper.addOptLog("inputString(" + text + ") End");
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// 任务结束时间
			mLogHelper.getTaskLogModel().TFTL_PROCE_EN_DATE = mLogHelper.getNowTime();
			// mLogHelper.getTaskLogModel().TFTL_PROCE =
			// mLogHelper.getTaskLogModel().TFTL_PROCE_EN_DATE -
			// mLogHelper.getTaskLogModel().TFTL_PROCE_DATE;
			mLogHelper.SaveTaskLog();
		}
		return mMessage;
	}

	/**
	 * @Description: 获取指令完整信息
	 * @Param:
	 * @return: 指令完整模型信息
	 * @Author:caojf
	 * @Date:2020-07-30 增加java类算法支持 caojf
	 * @Date:2020-09-25 增加数据库占位符${db.dialect}支持 caojf
	 */
	public CommandModel getCommandInfo(String cmdCode) {
		CommandModel mCommand = new CommandModel();
		Map cmdMap = mCommandDbHelper.getCommandInfo(cmdCode);
		List<Map<String, Object>> cmdAction = mCommandDbHelper.getCommandAction(cmdCode);
		List<Map<String, Object>> cmdActionFlow = mCommandDbHelper.getCommandActionFlow(cmdCode);
		List<Map<String, Object>> cmdActionParam = mCommandDbHelper.getCommandActionParam(cmdCode);
		List<Map<String, Object>> cmdProc = mCommandDbHelper.getCommandProc(cmdCode);
		List<Map<String, Object>> cmdProcParam = null;
		try {
			cmdProcParam = mCommandDbHelper.getCommandProcParam(cmdCode);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (cmdMap != null) {
			mCommand.setCommandCode(cmdCode);
			mCommand.setCommandName(StrKit.toString(cmdMap.get("TCL_NAME")));
			mCommand.setActionList(new ArrayList<ActionModel>());

			// 存储过程参数
			List<ProcedureParamModel> mProcParamList = new ArrayList<ProcedureParamModel>();
			if (cmdProcParam != null && cmdProcParam.size() > 0) {
				cmdProcParam.forEach(n -> {
					ProcedureParamModel mParam = new ProcedureParamModel();
					mParam.setProcCode(StrKit.toString(n.get("OBJECT_NAME")));
					mParam.setParamDataType(StrKit.toString(n.get("DATA_TYPE")));
					mParam.setParamIndex(StrKit.toInt(StrKit.toString(n.get("POSITION")), 0));
					mParam.setParamInOutType(StrKit.toString(n.get("IN_OUT")));
					mParam.setParamName(StrKit.toString(n.get("ARGUMENT_NAME")));
					mParam.setParamValue(null);
					mProcParamList.add(mParam);
				});
			}
			// 动作存储过程
			List<ProcedureModel> mProcList = new ArrayList<ProcedureModel>();
			if (cmdProc != null && cmdProc.size() > 0) {
				cmdProc.forEach(n -> {
					ProcedureModel mProc = new ProcedureModel();
					mProc.setProcCode(StrKit.toString(n.get("WPL_CODE")));
					mProc.setActionCode(StrKit.toString(n.get("TOA_CODE")));
					mProc.setCommandCode(StrKit.toString(n.get("TCL_CODE")));
					mProc.setProcIndex(StrKit.toInt(StrKit.toString(n.get("TOA_INDEX")), 0));
					mProc.setProcName(StrKit.toString(n.get("WPL_NAME")));
					mProc.setClassId(StrKit.toString(n.get("MS_CLASS_CODE_ID")));
					mProc.setExecuteType(StrKit.toString(n.get("WPL_EXECUTE_TYPE")));
					mProc.setProcParams(mProcParamList.stream().filter(m -> m.getProcCode().equals(mProc.getProcCode()))
							.collect(Collectors.toList()));

					mProcList.add(mProc);
				});
			}

			List<ActionModel> mActionList = mCommand.getActionList();
			// 动作
			if (cmdAction != null && cmdAction.size() > 0) {
				cmdAction.forEach(n -> {
					ActionModel mAction = new ActionModel();
					mAction.setCommandCode(cmdCode);
					mAction.setActionCode(StrKit.toString(n.get("TOA_CODE")));
					mAction.setActionIndex(StrKit.toInt(StrKit.toString(n.get("TCA_INDEX")), 0));
					mAction.setActionType(StrKit.toString(n.get("TCA_TYPE")));
					mAction.setErrAction(StrKit.toString(n.get("TCA_ERR_ACTION")));
					mAction.setParamSaveType(StrKit.toString(n.get("TCA_PARA_TYPE")));
					mAction.setFlowList(new ArrayList<FlowModel>());
					mAction.setProceList(
							mProcList.stream().filter(m -> m.getActionCode().equals(mAction.getActionCode()))
									.collect(Collectors.toList()));
					mActionList.add(mAction);
				});
			}
			// 动作流程码
			if (cmdActionFlow != null && cmdActionFlow.size() > 0) {
				cmdActionFlow.forEach(n -> {
					ActionModel mAction = mActionList.stream().filter(m -> m.getActionCode().equals(n.get("TOA_CODE")))
							.findFirst().get();
					FlowModel mFlow = new FlowModel();
					mFlow.setActionCode(StrKit.toString(n.get("TOA_CODE")));
					mFlow.setCommandCode(StrKit.toString(n.get("TCL_CODE")));
					mFlow.setFlowCode(StrKit.toString(n.get("TCAF_FLOW_CODE")));
					mFlow.setNextActionCode(StrKit.toString(n.get("TCAF_NEXT_FLOW")));
					mFlow.setRemark(StrKit.toString(n.get("TCAF_REMARK")));
					mAction.getFlowList().add(mFlow);
				});
			}
			// 动作参数
			if (cmdActionParam != null && cmdActionParam.size() > 0) {
				cmdActionParam.forEach(n -> {
					ActionModel mAction = mActionList.stream().filter(m -> m.getActionCode().equals(n.get("TOA_CODE")))
							.findFirst().get();
					mAction.setActionName(StrKit.toString(n.get("TOA_NAME")));
					mAction.setActionMessage(StrKit.toString(n.get("TOA_MSG_CODE")));
					mAction.setActionParam(StrKit.toString(n.get("TOA_PARAM_CODE")));
					if (n.get("TOA_PARAM_LEN") == null || "".equals(n.get("TOA_PARAM_LEN"))) {
						mAction.setActionParamLength(0);
					} else {
						mAction.setActionParamLength(StrKit.toInt(StrKit.toString(n.get("TOA_PARAM_LEN")), 0));
					}
					// mAction.setActionRemark(StrKit.toString(n.get("TOA_REMARK")));
				});
			}
		}
		mCommand.setNextAction(mCommand.getActionList().stream().filter(n -> n.getActionCode().equals("COMMANDINIT"))
				.findFirst().get());
		return mCommand;
	}

	/**
	 * @Description: 添加系统参数
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void addSysParam(String name, String value) {
		if (_SYS_PARAM == null) {
			_SYS_PARAM = new HashMap();
		}
		_SYS_PARAM.put(name, value);
	}

	/**
	 * @Description: 添加当前参数
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void addCurrentParam(String name, String value) {
		if (_CURRENT_PARAM == null) {
			_CURRENT_PARAM = new HashMap();
		}
		_CURRENT_PARAM.put(name, value);
	}

	/**
	 * @Description: 获取当前IP
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public static String getCurrentIp() {
		InetAddress addr = null;
		String ip = "";
		String hostName = "";
		try {
			addr = InetAddress.getLocalHost();
			ip = addr.getHostAddress().toString(); // 获取本机ip
			hostName = addr.getHostName().toString(); // 获取本机计算机名称
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}
		return ip;
	}

	/**
	 * @Description: 获取当前MAC地址
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public static String getCurrentMac() {
		String macAddress = "";
		try {
			InetAddress inetAddress = InetAddress.getLocalHost();
			// 貌似此方法需要JDK1.6。
			byte[] mac = NetworkInterface.getByInetAddress(inetAddress).getHardwareAddress();
			// 下面代码是把mac地址拼装成String
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < mac.length; i++) {
				if (i != 0) {
					sb.append("-");
				}
				// mac[i] & 0xFF 是为了把byte转化为正整数
				String s = Integer.toHexString(mac[i] & 0xFF);
				sb.append(s.length() == 1 ? 0 + s : s);
			}
			// 把字符串所有小写字母改为大写成为正规的mac地址并返回
			macAddress = sb.toString().trim().toUpperCase();
		} catch (Exception ex) {

		}
		return macAddress;
	}

	/**
	 * @Description: 转换dmp参数类型到存储过程参数类型
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<ProcedureParamModel> convertToProcPram(Map<String, AlgorParamType> mParams, String procCode) {
		List<ProcedureParamModel> mProcPrams = new ArrayList<ProcedureParamModel>();
		int i = 0;
		for (String key : mParams.keySet()) {
			AlgorParamType mType = (AlgorParamType) mParams.get(key);
			ProcedureParamModel _procPram = new ProcedureParamModel();
			_procPram.setParamDataType("object");
			_procPram.setParamName(key);
			_procPram.setParamIndex(i);
			_procPram.setProcCode(procCode);
			_procPram.setParamInOutType(mType == AlgorParamType.In ? "IN" : "OUT");
			mProcPrams.add(_procPram);
			i++;
		}
		return mProcPrams;
	}

	/**
	 * @Description: 获取多语言
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public String getLangText(String text) {
		String resText = "";
		if (this.mLangMap != null && this.mLangMap.containsKey(text)) {
			resText = StrKit.toString(this.mLangMap.get(text));
		} else {
			resText = ServiceFacade.getMessageSource().getProText(text, "default_module");
		}
		return resText;
	}

	/**
	 * @Description: 关闭数据库连接
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void CloseConnetion() {
		if (mCommandDbHelper != null) {
			mCommandDbHelper.CloseConnetion();
		}
	}

	public CommandDbHelper getmCommandDbHelper() {
		return mCommandDbHelper;
	}

	public void setmCommandDbHelper(CommandDbHelper mCommandDbHelper) {
		this.mCommandDbHelper = mCommandDbHelper;
	}

	public Map<String, Object> get_SYS_PARAM() {
		return _SYS_PARAM;
	}

	public void set_SYS_PARAM(Map<String, Object> _SYS_PARAM) {
		this._SYS_PARAM = _SYS_PARAM;
	}

	public Map<String, Object> get_CURRENT_PARAM() {
		return _CURRENT_PARAM;
	}

	public void set_CURRENT_PARAM(Map<String, Object> _CURRENT_PARAM) {
		this._CURRENT_PARAM = _CURRENT_PARAM;
	}

	public Map<String, Object> get_CMD_PARAM() {
		return _CMD_PARAM;
	}

	public void set_CMD_PARAM(Map<String, Object> _CMD_PARAM) {
		this._CMD_PARAM = _CMD_PARAM;
	}

	public Map<String, Object> get_CMD_SET_PARAM() {
		return _CMD_SET_PARAM;
	}

	public void set_CMD_SET_PARAM(Map<String, Object> _CMD_SET_PARAM) {
		this._CMD_SET_PARAM = _CMD_SET_PARAM;
	}

	public Map<String, Object> get_LAST_PARAM() {
		return _LAST_PARAM;
	}

	public void set_LAST_PARAM(Map<String, Object> _LAST_PARAM) {
		this._LAST_PARAM = _LAST_PARAM;
	}

	public Map<String, Object> get_OUT_PARAM() {
		return _OUT_PARAM;
	}

	public void set_OUT_PARAM(Map<String, Object> _OUT_PARAM) {
		this._OUT_PARAM = _OUT_PARAM;
	}

	public static HttpServletRequest getRequest() {
		return request;
	}

	public static void setRequest(HttpServletRequest request) {
		CommandOperator.request = request;
	}

	public String getmEmpNo() {
		return mEmpNo;
	}

	public void setmEmpNo(String mEmpNo) {
		this.mEmpNo = mEmpNo;
	}

	public String getmEmpId() {
		return mEmpId;
	}

	public void setmEmpId(String mEmpId) {
		this.mEmpId = mEmpId;
	}

	public String getmDataAuth() {
		return mDataAuth;
	}

	public void setmDataAuth(String mDataAuth) {
		this.mDataAuth = mDataAuth;
	}

	public String getmServerIp() {
		return mServerIp;
	}

	public void setmServerIp(String mServerIp) {
		this.mServerIp = mServerIp;
	}

	public String getmServerMac() {
		return mServerMac;
	}

	public void setmServerMac(String mServerMac) {
		this.mServerMac = mServerMac;
	}

	public String getmClientIp() {
		return mClientIp;
	}

	public void setmClientIp(String mClientIp) {
		this.mClientIp = mClientIp;
	}

	public String getmClientMac() {
		return mClientMac;
	}

	public void setmClientMac(String mClientMac) {
		this.mClientMac = mClientMac;
	}

	public List<String> getmCommandList() {
		return mCommandList;
	}

	public void setmCommandList(List<String> mCommandList) {
		this.mCommandList = mCommandList;
	}

	public CommandModel getmCurrentCommand() {
		return mCurrentCommand;
	}

	public void setmCurrentCommand(CommandModel mCurrentCommand) {
		this.mCurrentCommand = mCurrentCommand;
	}

	public int getCmdType() {
		return cmdType;
	}

	public CommandMessage getmMessage() {
		return mMessage;
	}

	public void setmMessage(CommandMessage mMessage) {
		this.mMessage = mMessage;
	}

	public ActionModel getmErrBeforeAction() {
		return mErrBeforeAction;
	}

	public void setmErrBeforeAction(ActionModel mErrBeforeAction) {
		this.mErrBeforeAction = mErrBeforeAction;
	}

	public String getmLastNgMessage() {
		return mLastNgMessage;
	}

	public void setmLastNgMessage(String mLastNgMessage) {
		this.mLastNgMessage = mLastNgMessage;
	}

	public CommandLogHelper getmLogHelper() {
		return mLogHelper;
	}

	public void setmLogHelper(CommandLogHelper mLogHelper) {
		this.mLogHelper = mLogHelper;
	}
}
