package moredev.common.cls.command;

import java.io.Serializable;
import java.lang.management.ManagementFactory;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.sun.management.OperatingSystemMXBean;

import moredev.systemmodel.datacollection.model.entity.FrameworkPor;
import moredev.systemmodel.datacollection.model.entity.FwTaskLog;
import moredev.systemmodel.datacollection.model.entity.FwTaskOptLog;
import moredev.systemmodel.datacollection.model.entity.FwTaskProcLog;
import moredev.systemmodel.datacollection.model.entity.FwTaskProcParaLog;

/**
 * @author caojf
 * @Title log记录类
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since
 */
public class CommandLogHelper implements Serializable {
	private Logger log = LoggerFactory.getLogger(this.getClass());
	private long beginTime;
	private String id;
	private String mac;
	private String ip;
	private String clientIp;
	private String clientMac;

	private Boolean isSaveOptLog = false;

	private TaskLogModel taskModel;
	private List<TaskProcLogModel> taskProcList;
	private List<TaskProcParaModel> taskProcParaList;
	private List<TaskOptLogModel> taskOptList;

	public TaskLogModel getTaskLogModel() {
		return taskModel;
	}

	public CommandLogHelper(String mac, String ip, String clientMac, String clientIp) {
		this.beginTime = System.currentTimeMillis();
		this.id = IdKit.simpleUUID();
		this.mac = mac;
		this.ip = ip;
		this.clientIp = clientIp;
		this.clientMac = clientMac;

	}

	/**
	 * @Description: 获取当前时间
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public long getNowTime() {
		return System.currentTimeMillis();
	}

	/**
	 * @Description: 获取时间差
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public long getTimeDiff() {
		return System.currentTimeMillis() - this.beginTime;
	}

	/**
	 * @Description: 获取格式化的TFTL_NAME
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public String getNameFormat(String name) {
		// 190.160.7.13:9999190.160.7.13:9999WMSSL001
		return this.ip + "\u0002" + this.clientIp + "\u0002" + "WEB" + "\u0002" + name;
	}

	/**
	 * @Description: 初始化信息
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void initInfo(String empId) {
		this.beginTime = System.currentTimeMillis();
		this.id = IdKit.simpleUUID();
		this.taskModel = new TaskLogModel();
		this.taskModel.TFTL_ID = this.id;
		this.taskModel.TFP_MAC = mac;
		this.taskModel.CREATE_USER = empId;
		this.taskModel.TFTL_IN_DATE = beginTime;
		this.taskModel.CREATE_TIME = DateKit.currentTime();

		this.taskProcList = new ArrayList<TaskProcLogModel>();
		this.taskProcParaList = new ArrayList<TaskProcParaModel>();
		this.taskOptList = new ArrayList<TaskOptLogModel>();

	}

	public void InsertProc(ProcedureModel proc) {
		TaskProcLogModel p = new TaskProcLogModel();
		p.TFTRL_ST_DATE = getNowTime();
		p.CREATE_USER = this.taskModel.CREATE_USER;
		p.CREATE_TIME = DateKit.currentTime();
		p.TFTL_ID = this.id;
		p.TFTRL_NAME = proc.getProcCode();
		this.taskProcList.add(p);
	}

	public void UpdateProc(ProcedureModel proc) {
		TaskProcLogModel p = this.taskProcList.get(this.taskProcList.size() - 1);
		if (p.TFTRL_NAME.equals(proc.getProcCode())) {
			p.TFTRL_EN_DATE = getNowTime();
			p.TFTRL_PROCE_MIL = p.TFTRL_EN_DATE - p.TFTRL_ST_DATE;
		}
	}

	public void InsertProcPara(List<ProcedureParamModel> params) {
		if (params != null && params.size() > 0) {
			params.forEach(n -> {
				if (n.getParamInOutType().equals("IN") || n.getParamInOutType().equals("IN/OUT")
						|| n.getParamInOutType().equals("INOUT")) {
					TaskProcParaModel p = new TaskProcParaModel();
					p.TFTL_ID = this.id;
					p.TFTPL_NAME = n.getParamName();
					p.TFTPL_TYPE = "IN";
					p.TFTRL_NAME = n.getProcCode();
					p.TFTPL_VALUE = n.getParamValue();
					taskProcParaList.add(p);
				} else {
					TaskProcParaModel p = new TaskProcParaModel();
					p.TFTL_ID = this.id;
					p.TFTPL_NAME = n.getParamName();
					p.TFTPL_TYPE = "OUT";
					p.TFTRL_NAME = n.getProcCode();
					p.TFTPL_VALUE = n.getParamValue();
					taskProcParaList.add(p);
				}
			});
		}
	}

	public void UpdateProcPara(List<ProcedureParamModel> params) {
		if (params != null && params.size() > 0) {
			params.forEach(n -> {
				if (n.getParamInOutType().equals("OUT") || n.getParamInOutType().equals("IN/OUT")
						|| n.getParamInOutType().equals("INOUT")) {
					List<TaskProcParaModel> mParams = taskProcParaList.stream()
							.filter(x -> x.TFTPL_NAME.equals(n.getParamName()) && x.TFTPL_TYPE.equals("OUT")
									&& x.TFTRL_NAME.equals(n.getProcCode()))
							.collect(Collectors.toList());
					if (mParams != null && mParams.size() > 0) {
						TaskProcParaModel p = mParams.get(0);
						p.TFTPL_VALUE = n.getParamValue();
					} else {
						TaskProcParaModel p = new TaskProcParaModel();
						p.TFTL_ID = this.id;
						p.TFTPL_NAME = n.getParamName();
						p.TFTPL_TYPE = "OUT";
						p.TFTRL_NAME = n.getProcCode();
						p.TFTPL_VALUE = n.getParamValue();
						taskProcParaList.add(p);
					}
				}
			});
		}
	}

	public void addOptLog(TaskOptLogModel optLog) {
		this.taskOptList.add(optLog);
	}

	public void addOptLog(String opType, String memo) {
		TaskOptLogModel optLog = new TaskOptLogModel();
		optLog.TFTL_ID = this.id;
		optLog.CREATE_TIME = DateKit.currentTime();
		SimpleDateFormat dateformat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		optLog.OP_TIME = dateformat.format(System.currentTimeMillis());
		optLog.CURR_TIME = System.currentTimeMillis();
		optLog.OP_TYPE = opType;
		optLog.MEMO = memo;
		this.taskOptList.add(optLog);
	}

	public void addOptLog(String opType) {
		addOptLog(opType, "");
	}

	/**
	 * @Description: 保存Framework记录
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void SaveFrameworkPor() {
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务隔离级别为：可重复读
//		definition.setIsolationLevel(IsolationLevel.REPEATABLE_READ);
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String sql = "SELECT * FROM T_FRAMEWORK_POR WHERE TFP_MAC = ?";
			log.info("[指令配置-------------------------------》 参数：]"+mac);
			FrameworkPor frameworkPor = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { mac },
					FrameworkPor.class);
			if (frameworkPor == null) {
				OperatingSystemMXBean osmxb = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

				frameworkPor = new FrameworkPor();
				frameworkPor.setTfpMac(mac);
				frameworkPor.setTfpIp(ip);
				frameworkPor.setTfpCpu(new BigDecimal(Runtime.getRuntime().availableProcessors()));
				frameworkPor.setTfpMemory(new BigDecimal(osmxb.getTotalPhysicalMemorySize() / 1024 / 1024));
				frameworkPor.setTfpNetVer(System.getProperty("java.version"));
				ServiceFacade.getDaoSupport().insert(frameworkPor);
				/*
				 * try { modelService.getConnection().commit(); } catch (SQLException e) {
				 * e.printStackTrace(); }
				 */
			} else {
				if (!frameworkPor.getTfpIp().equals(ip)) {
					frameworkPor.setTfpIp(ip);
					ServiceFacade.getDaoSupport().update(frameworkPor);
					/*
					 * try { modelService.getConnection().commit(); } catch (SQLException e) {
					 * e.printStackTrace(); }
					 */
				}
			}
			transactionManager.commit(status);
		} catch (Throwable ex) {
			transactionManager.rollback(status);
			throw ex;
		}
	}

	/**
	 * @Description: 保存TaskLog
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void SaveTaskLog() {
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务隔离级别为：可重复读
//		definition.setIsolationLevel(IsolationLevel.REPEATABLE_READ);
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			FwTaskLog taskLog = new FwTaskLog();
			taskLog.setTftlId(this.taskModel.TFTL_ID);
			taskLog.setTfpMac(this.taskModel.TFP_MAC);
			taskLog.setTftlName(getNameFormat(this.taskModel.TFTL_NAME));
			taskLog.setTftlInDate(toDateString(beginTime));
			taskLog.setTftlProceDate(toDateString(this.taskModel.TFTL_PROCE_DATE));
			taskLog.setTftlProceEnDate(toDateString(this.taskModel.TFTL_PROCE_EN_DATE));
			taskLog.setTftlOutDate(toDateString(this.taskModel.TFTL_OUT_DATE));
			taskLog.setTftlOutEnDate(toDateString(this.taskModel.TFTL_OUT_EN_DATE));
			taskLog.setTftlWait(new BigDecimal(0));
			taskLog.setTftlProce(new BigDecimal(this.taskModel.TFTL_PROCE_EN_DATE - this.taskModel.TFTL_PROCE_DATE));
			taskLog.setTftlResWait(new BigDecimal(0));
			taskLog.setTftlRes(new BigDecimal(0));
			taskLog.setCreateUser(this.taskModel.CREATE_USER);
			taskLog.setCreateTime(this.taskModel.CREATE_TIME);
			ServiceFacade.getDaoSupport().insert(taskLog);

			this.taskProcList.forEach(n -> {
				FwTaskProcLog taskProcLog = new FwTaskProcLog();
				taskProcLog.setId(IdKit.simpleUUID());
				taskProcLog.setCreateTime(n.CREATE_TIME);
				taskProcLog.setTftrlName(n.TFTRL_NAME);
				taskProcLog.setTftrlStDate(StrKit.toString(n.TFTRL_ST_DATE));
				taskProcLog.setTftrlEnDate(StrKit.toString(n.TFTRL_EN_DATE));
				taskProcLog.setTftlId(n.TFTL_ID);
				taskProcLog.setTftrlProceMil(new BigDecimal(n.TFTRL_PROCE_MIL));
				ServiceFacade.getDaoSupport().insert(taskProcLog);
			});

			this.taskProcParaList.forEach(n -> {
				FwTaskProcParaLog procParaLog = new FwTaskProcParaLog();
				procParaLog.setId(IdKit.simpleUUID());
				procParaLog.setTftlId(n.TFTL_ID);
				procParaLog.setTftplName(n.TFTPL_NAME);
				procParaLog.setTftrlName(n.TFTRL_NAME);
				procParaLog.setTftplType(n.TFTPL_TYPE);
				procParaLog.setTftplValue(StrKit.toString(n.TFTPL_VALUE));
				ServiceFacade.getDaoSupport().insert(procParaLog);
			});
			if (isSaveOptLog || this.taskModel.TFTL_PROCE_EN_DATE - this.taskModel.TFTL_PROCE_DATE > 2000) {
				long time = 0;
				for (TaskOptLogModel n : this.taskOptList) {
					FwTaskOptLog taskOptLog = new FwTaskOptLog();
					taskOptLog.setId(IdKit.simpleUUID());
					taskOptLog.setTftlId(n.TFTL_ID);
					taskOptLog.setCreateTime(n.CREATE_TIME);
					taskOptLog.setOpType(n.OP_TYPE);
					taskOptLog.setOpTime(n.OP_TIME);
					taskOptLog.setMemo(n.MEMO);
					taskOptLog.setDiffTime(new BigDecimal(time == 0 ? 0 : n.CURR_TIME - time));
					taskOptLog.setCurrTime(new BigDecimal(n.CURR_TIME));
					ServiceFacade.getDaoSupport().insert(taskOptLog);
					time = n.CURR_TIME;
				}
			}
			transactionManager.commit(status);
		} catch (Throwable ex) {
			transactionManager.rollback(status);
			throw ex;
		}
		/*
		 * try { modelService.getConnection().commit();
		 * 
		 * } catch (SQLException e) { e.printStackTrace(); }
		 */
	}

	private String toDateString(long date) {
		if (date > 0) {
			return new Timestamp(date).toString();
		} else {
			return "";
		}
	}

	public void setSaveOptLog(Boolean saveOptLog) {
		isSaveOptLog = saveOptLog;
	}

	public class TaskLogModel implements Serializable {
		// 任务id
		public String TFTL_ID;
		// mac地址
		public String TFP_MAC;
		// 任务名称
		public String TFTL_NAME;
		// 任务进入时间
		public long TFTL_IN_DATE;
		// 任务开始处理时间
		public long TFTL_PROCE_DATE;
		// 任务处理结束时间
		public long TFTL_PROCE_EN_DATE;
		// 任务结果发送开始时间
		public long TFTL_OUT_DATE;
		// 任务结果发送结束时间
		public long TFTL_OUT_EN_DATE;
		// //处理等待时间
//        public long TFTL_WAIT;
//        //处理时间
//        public long TFTL_PROCE;
//        //发送等待时间
//        public long TFTL_RES_WAIT;
//        //发送时间
//        public long TFTL_RES;
		public String CREATE_USER;
		public Date CREATE_TIME;

	}

	public class TaskProcLogModel implements Serializable {
		public String TFTL_ID;
		public String TFTRL_NAME;
		public long TFTRL_ST_DATE;
		public long TFTRL_EN_DATE;
		public long TFTRL_PROCE_MIL;
		public String CREATE_USER;
		public Date CREATE_TIME;
	}

	public class TaskProcParaModel implements Serializable {
		public String TFTL_ID;
		public String TFTRL_NAME;
		public String TFTPL_NAME;
		public Object TFTPL_VALUE;
		public String TFTPL_TYPE;
	}

	public class TaskOptLogModel implements Serializable {
		public String TFTL_ID;
		public String OP_TYPE;
		public Date CREATE_TIME;
		public String OP_TIME;
		public String MEMO;
		public long CURR_TIME;
		public long DIFF_TIME;

	}
}