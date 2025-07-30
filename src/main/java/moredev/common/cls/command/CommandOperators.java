package moredev.common.cls.command;

import java.io.Serializable;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.common.tools.StrKit;

public class CommandOperators implements Serializable {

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
	public CommandOperators(String mEmpNo, String mEmpId, String mDataAuth, String mServerIp, String mServerMac,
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
			this.mServerMac = getCurrentMac();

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
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();
                byte[] mac = networkInterface.getHardwareAddress();
                if (mac != null && mac.length > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                    }
                    macAddress = sb.toString();
                    break; // 找到第一个有效的 MAC 地址后立即退出循环
                }
            }
        } catch (SocketException ex) {
            ex.printStackTrace();
        }
        return macAddress;
	}

}
