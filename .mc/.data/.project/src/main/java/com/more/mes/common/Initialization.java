package com.more.mes.common;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.common.tools.DateKit;

public class Initialization {
	/**
	 * 新建立的组织机构--带出参数配置，单据类型 已当前变量的组织机构为主
	 * 
	 */
	public static String TIMER_MAIN_DATA_AUTH = "1";

	// 参数配置初始数据
	public static List<SysParameterIni> parameterIniList;

	// 单据类型初始数据
	public static List<PublicMmsDocType> docTypeList;

	// 单据类型初始数据

	/**
	 * @Description:MSD敏湿等级基础数据
	 * @Param:dataAuth 组织机构
	 * @Return: list：参数配置基础数据
	 * @Author: wzy
	 * @ChangeLog: 2020-10-28 wzy 创建方法
	 */

	/**
	 * @Description:参数配置基础数据
	 * @Param:dataAuth 组织机构
	 * @Return: list：参数配置基础数据
	 * @Author: wzy
	 * @ChangeLog: 2020-10-28 wzy 创建方法
	 */
	public static List<SysParameterIni> addParameter(String dataAuth) {
		SysParameterIni parameterIni;
		List<SysParameterIni> list = new ArrayList<SysParameterIni>();
		/* 全局参数 begin */
//		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G001", null, "标签打印协同平台地址", "N", null, "标签打印协同平台地址",
//				"在标签模板界面维护",
//				"1", 0, "1", "http://190.160.2.122:8099/morelabel");
//		list.add(parameterIni);
//
//		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G002", null, "标签打印协同平台登录名", "N", null, "标签打印协同平台登录名",
//				"在标签模板界面维护", "1", 0, "1", "kf");
//		list.add(parameterIni);
//
//		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G003", null, "标签打印协同平台登录密码", "N", null, "标签打印协同平台登录密码",
//				"在标签模板界面维护", "1", 0, "1", "1");
//		list.add(parameterIni);
//
//		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G004", null, "触发器同步标签打印协同平台打印信息最后时间", "N", null,
//				"触发器同步云标签打印信息最后时间", "触发器->02.云标签->下载打印任务", "1", 0, "1", "2020-03-09 09:23:47");
//		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G006", null, "ERP回写失败重复次数", "Y", null, "ERP回写失败重复次数",
				null, "1", 0, "1", "2");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G007", null, "当前产品启用模块(多个模块用半角逗号分隔)", "Y", null,
				"当前产品启用模块",
				"数据字典：PRODUCT_MODULE，多个模块用半角逗号分隔" + "0.仓库(WMS),1.贴片(SMT),2.插件(DIP),3.包装(PACK), 4.组装(ASSY),5.品质(QM)",
				"1", 0, "1", "0,1,2");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G009", "", "标签打印协同平台接口地址", "N", "", "标签打印协同平台同步标签接口前缀",
				"标签打印协同平台同步标签接口前缀", "1", 0, "1", "http://190.160.2.123:9999/ml");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G010", "", "0:不启用|1:启用", "N", "", "标签打印协同平台同步接口摩尔号",
				"标签打印协同平台同步接口摩尔号", "1", 0, "1", "");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G011", "0", "0:不启用|1:启用", "Y", "", "定时同步标签打印协同平台接口",
				"定时同步标签打印协同平台接口", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G012", "", "", "N", "", "标签打印协同平台接口APPID",
				"标签打印协同平台接口APPID",
				"1", 0, "1", "");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "MES", "G013", "", "", "N", "", "标签打印协同平台接口APPKEY",
				"标签打印协同平台接口APPKEY",
				"1", 0, "1", "");
		list.add(parameterIni);

		/* 全局参数 end */

		/* 品质参数 begin */
		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM001", null, "0:不启用|1:启用", "Y", null, "管控物料保质期", null,
				"3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM002", null, "0:不启用|1:启用", "Y", null, "抽样还样交接", null,
				"3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM003", null, "0:不启用|1:启用", "Y", null, "自动开立 IPQC巡检单",
				"此开关开启时，触发器逻辑才会生效", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM004", null, "0:不启用|1:启用", "Y", null, "管控检验设备校准有效期",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM005", null, "0:不启用|1:启用", "Y", null, "SMT阶制令单进行LCR检测",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM007", null, "0:不启用|1:启用", "Y", null, "IQC抽样还样功能",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM008", null, "0:不启用|1:启用", "Y", null, "复检出入库功能", null,
				"3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM009", null, "0:不启用|1:启用", "Y", null, "让步接收算入检验批合格率",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM009", null, "0:不启用|1:启用", "Y", null, "让步接收算入检验批合格率",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM010", "0", "0:不启用|1:启用", "Y", null, "不良处理物料校验",
				"不启用，条码解析成功无物料返回的情况，不允许替换SN", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "QM", "QM011", "0", "0:不启用|1:启用", "Y", "", "上料、续料是否进行QC确认",
				"上料、续料是否进行QC确认", "3", 0, "1", "0");
		list.add(parameterIni);

		/* 品质参数 end */

		/* SMT参数 begin */
		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT001", null, "0:不启用|1:启用", "Y", null, "管控冰箱存放辅料",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT002", null, "0:不启用|1:启用", "Y", null, "辅料FIFO管控",
				null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT003", null, "0:不启用|1:启用", "Y", null, "辅料入库必须关联采购单",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT004", null, "0:不启用|1:启用", "Y", null, "同一批次辅料放置同一库位",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT005", "", "0:不启用|1:启用", "Y", "", "退库辅料优先使用", "",
				"3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT006", null, "钢网上线后需下线清洗的时长(H)", "Y", null,
				"钢网上线后需下线清洗的时长(H)", "管控值设置0时为不管控", null, 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT007", null, "0:不启用|1:启用", "Y", null, "钢网下线后需清洗完成",
				"管控值设置0时为不管控", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT008", null, "钢网下线提醒清洗的时长(H)", "Y", null,
				"钢网下线提醒清洗的时长(H)", "管控值设置0时为不管控", null, 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT009", null, "0：一个联板计数一次|1：两个联板计数一次", "Y", null,
				"刮刀计数方式", null, "2", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT010", "0", "0:不启用|1:启用", "Y", "",
				"是否校验料站表物料在 BOM 范围内",
				"系统校验料站表中的物料料号、物料点位是否和对应产品 BOM 中的料号一致，如不一 致进行提醒。如产品 BOM 中无点位信息，则不做点位的校验。如开关关闭则 不做此校验。", "3", 0, "1",
				"0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT011", null, "0:不启用|1:启用", "N", null,
				"钢网上线后需下线清洗的时长管控", null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT012", null, "0:不启用|1:启用", "N", null, "钢网下线清洗的时长管控",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT013", "0", "0:不启用|1:启用", "Y", "", "制令单上线管控生产指示单",
				"制令单下达同样适用", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT014", "1", "0:不启用|1:启用", "N", "", "管控物料SN唯一性",
				"物料上料续料", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT015", "", "0:不启用|1:启用", "Y", "", "关联PCB物料SN",
				"PCB关联使用", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT016", "1", "0:不启用|1:启用", "Y", "", "生产用料是否启用仓库发料",
				"上料防错/PCB物料关联等", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT017", "", "0:不启用|1:启用", "Y", "",
				"管控 PCB 板拆包到印刷的暴露时长", "P板关联为PCB拆包开始时间", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT018", "", "0:不启用|1:启用", "Y", "", "是否启用续料替换FEEDER",
				"", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT019", "", "0:不启用|1:启用", "Y", "", "过站校验物料/辅料上料完成",
				"", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT020", "", "0:不启用|1:启用", "Y", "",
				"下料时物料和 FEEDER、制令单是否解绑", "", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT021", "", "0:不启用|1:启用", "Y", "", "是否允许同罐辅料上多条线", "",
				"3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT022", "", "0:不启用|1:启用", "Y", "", "是否管控辅料实际用量", "",
				"3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT023", "", "0:不启用|1:启用", "Y", "", "投入校验P板关联",
				"投入指令使用到", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT024", null, "辅料上料间隔：生产产品数（PCS)", "Y", null,
				"辅料上料间隔：生产产品数（PCS)", null, "1", 0, "1", "5");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT025", null, "辅料上料间隔：生产时间（H)", "Y", null,
				"辅料上料间隔：生产时间（H)", null, "1", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "SMT", "SMT026", "0", "0:不启用|1:启用", "Y", "", "禁止跨工单上料", "上料比对",
				"3", 0, "1", "0");
		list.add(parameterIni);

		/* SMT参数 end */

		/* 仓库参数 begin */

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS001", "0", "0:不启用|1:启用", "Y", null, "入库单外部输入单号",
				"采购入库指令使用到", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS002", null, "0 不管控，具体数量为管控限制SN数", "Y", null,
				"电子货架库位管控数量", "电子货架库位管控数量，上库位指令使用到", "1", 0, "1", "2");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS003", null, "首套料生产最小时间(H)", "Y", null,
				"首套料生产最小时间(H)", "首套料生产最小时间，单位：小时。生产领料首套料备料计算首套数量时使用。", "1", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS004", null, "0:不启用|1:启用", "Y", null, "是否需要启用库管员盘点",
				"8.7", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS005", null, "0:不启用|1:启用", "Y", null, "是否启用多制令单合并备料",
				null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS006", null, "0:不启用|1:启用", "Y", null, "同盘物料允许备多个制令单",
				null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS007", null, "0:不启用|1:启用", "Y", null,
				"是否启用采购收料管控最高库存", null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS008", "3", "1:选择|2:自动|3:手动", "Y", null,
				"拣货超发物料拆分模式", null, "2", 0, "1", "3");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS009", null, "0:不启用|1:启用", "Y", null,
				"单据明细仓库与作业仓库一致性管控", "其他仓库单据同样适用", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS010", "0", "0:不启用|1:启用", "Y", null, "仓库库位存放策略管控",
				null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS011", null, "货架闪灯次数", "Y", null, "仓库货架闪灯次数", null,
				"1", 0, "1", "10");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS012", "0", "0:不启用|1:启用", "Y", null, "拣货超发物料自动拆分",
				"成品拣货同样适用", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS014", null, "条码拆分打印标题", "Y", null, "条码拆分打印标题",
				"条码拆分打印使用", "1", 0, "1", "福建摩尔软件有限公司");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS015", "0", "0:不启用|1:启用", "Y", null, "货架亮灯功能",
				"盘点管理同样适用", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS016", "1", "0:不允许|1:允许", "Y", null,
				"盘点时不在库存的物料默认盘盈", null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS018", "1", "0:不启用|1:启用", "Y", null, "货架拣货管控库管员物料",
				"当开启的时候，判断该SN物料是否是库管员管控的物料(数据查询库管员物料管控界面所对应的表)，如果是库管员管控物料，判断当前用户是否有管控该物料的权限", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS019", null, "0:到货时间|1:送货数量", "Y", null, "供应商到货考核方式",
				null, "2", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS020", null, "0:不启用|1:启用", "Y", null,
				"MSD限制同烘箱同时只能烘烤同一种物料", null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS021", null, "0:不启用|1:启用", "Y", null, "MSD是否启用烘箱管控",
				null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS022", "0", "0:不启用|1:启用", "Y", null,
				"特殊入库是启用许员工输入料号", null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS023", null, "格式:面别1,面别2,面别3.....面别n", "Y", null,
				"仓库货架全部亮灯面别", "只有001和002两面" + "亮灯存储过程P_W_STOCK_LIGHT_CMD使用", "1", 0, "1", "001,002");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS025", "0", "0:不启用|1：启用", "Y", null,
				"PDA单据亮灯/灭灯启用外部输入单据号", null, "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS026", null, "多色灯默认颜色代码", "Y", null, "仓库货架多色灯默认颜色代码",
				"根据T_WMS_MULTI_LIGHT表COLOR_SN字段设置(注：不能填写非该字段的值，会导致程序异常)" + "多色灯亮灯存储过程P_W_MULTI_LIGHT使用", "1", 0, "1",
				"00");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS027", "0", "0:不启用|1：启用", "Y", null, "货架捡货使用电子料车",
				null, "3", 0, "1", "0");
		list.add(parameterIni);


		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS029", "", "时序备料用户", "Y", "", "时序备料用户", "用户登录名", "1",
				0, "1", "csj");
		list.add(parameterIni);
		/*
		 * 2022.4.22 zxm 完工入库取消这两个开关 parameterIni = getSysParameterIni (dataAuth, "N",
		 * "WMS", "WMS030", "0", "0：不启用|1：启用", "Y", null, "完工入库校验产品SN是否流程结束", null, "3",
		 * 0, "1", "0"); list.add(parameterIni);
		 * 
		 * parameterIni = getSysParameterIni (dataAuth, "N", "WMS", "WMS031", "0",
		 * "0：不启用|1：启用", "Y", null, "完工入库管控FQC检验结果", null, "3", 0, "1", "0");
		 * list.add(parameterIni);
		 */
		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS032", null, "0:不启用|1:启用", "Y", null, "时序备料开关", null,
				"3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS033", null, "0:不启用|1:启用", "Y", null,
				"是否启用未入库的状态的物料关联库位", null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS034", "1", null, "Y", null, "拆分条码张数", null, "1", 0,
				"1", "3");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS035", null, "单据拣货标准时间(min)", "Y", null,
				"单据拣货标准时间(min)", null, null, 0, "1", "20");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS036", null, "单据收料标准时间(min)", "Y", null,
				"单据收料标准时间(min)", null, null, 0, "1", "50");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS037", null, "0:不启用|1:启用", "Y", null,
				"只允许按照最顶级容器进行调拨", null, "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS039", "", "库位闪灯时间（秒）", "Y", "", "库位闪灯时间（秒）", "",
				"1", 0, "1", "86400");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS040", "", "1:标签打印协同平台同步N2|2:N2同步标签打印协同平台", "Y", "",
				"标签打印协同平台采购入库单同步方式", "1:标签打印协同平台同步N2,2:N2同步标签打印协同平台", "2", 0, "1", "");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "WMS", "WMS041", "0", "0:不启用|1:启用", "Y", "", "车间上料是否管控仓库发料",
				"车间上料是否管控仓库发料", "3", 0, "1", "0");
		list.add(parameterIni);

		/* 仓库参数 end */

		/* 组装参数 begin */

		parameterIni = getSysParameterIni(dataAuth, "N", "ASSY", "ASSY001", "", "默认老化时长(H)", "Y", "", "默认老化时长(H)", "",
				"", 0, "1", "10");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "ASSY", "ASSY002", "", "0:不启用|1:启用", "Y", "", "组件组装管控顺序", "",
				"3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "ASSY", "ASSY003", "", "0:不启用|1:启用", "Y", "",
				"组件SN是否判断解析出的物料料号", "", "3", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "N", "ASSY", "ASSY004", "", "0:不启用|1:启用", "Y", "", "投料比对是否扫描制令单",
				"", "3", 0, "1", "1");
		list.add(parameterIni);

		/* 组装参数 end */

		/* 插件参数 begin */
		parameterIni = getSysParameterIni(dataAuth, "N", "DIP", "DIP001", "", "0:不启用|1:启用", "Y", "", "投料比对是否管控条码唯一性",
				"", "3", 0, "1", "1");
		list.add(parameterIni);

		/* 插件参数 end */

		/* 包装参数 begin */

		parameterIni = getSysParameterIni(dataAuth, "N", "PACK", "PACK001", "1", "0:不启用|1:启用", "Y", "",
				"完工入库前线下包装时允许不同工序混包", "完工入库前线下包装时允许不同工序混包", "2", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "Y", "PACK", "PACK002", "1", "0:不启用|1:启用", "Y", "",
				"是否显示其它制令单已关结容器", "是否显示其它制令单已关结容器", "2", 0, "1", "1");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "Y", "PACK", "PACK003", "", "0:不启用|1:启用", "Y", "", "包装容器SN是否启用条码规则",
				"", "3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "Y", "PACK", "PACK004", "", "0:不启用|1:启用", "Y", "", "容器包装是否校验重量",
				"容器包装是否校验重量--产品包装 ，容器包装逻辑", "3", 0, "1", "0");
		list.add(parameterIni);

		/* 包装参数 end */

		/* 生产参数 begin */

		parameterIni = getSysParameterIni(dataAuth, "Y", "SC", "SC001", "", "0:不启用|1:启用", "Y", "", "转产时是否确认数量的开关", "",
				"3", 0, "1", "0");
		list.add(parameterIni);

		parameterIni = getSysParameterIni(dataAuth, "Y", "SC", "O001", "", "0:不启用|1:启用", "Y", "", "上线是否校验工艺流程与线体工序", "",
				"3", 0, "1", "0");
		list.add(parameterIni);

		/* 生产参数 end */
		return list;
	}

	/**
	 * @Description:单据类型基础数据
	 * @Param:dataAuth 组织机构
	 * @Return: list：参数配置基础数据
	 * @Author: wzy
	 * @ChangeLog: 2020-10-28 wzy 创建方法
	 */
	public static List<WmsDocType> addDocType(String dataAuth) {
		WmsDocType modelDocType;
		List<WmsDocType> list = new ArrayList<WmsDocType>();

		modelDocType = getWmsDocType(dataAuth, "DJ01", "采购单", null, "1", null, "N", null, null, "Y", "2", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ02", "采购入库单", "IP", "1", "1", "Y", "1", null, "Y", "1", null, "N",
				"N", "N", "aa68f9dcbcaf4138a2fd9ce3a160cfc0", "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ03", "生产退料单", "SL", "1", null, "N", null, null, "Y", "1", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ04", "成品客退单", "CK", "1", null, "N", null, null, "Y", "1", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ05", "完工入库", "IM", "1", null, "N", null, null, "Y", "2", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ06", "其他入库", "IO", "1", null, "N", null, null, "Y", "2", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ07", "完工不良入库", "WG", "1", null, "N", null, null, "Y", "1", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ10", "返工出库", "FG", "2", null, "N", null, null, "Y", "2", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ11", "生产领料单", "OP", "2", null, "N", null, null, "Y", "1", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ12", "销售发货", "XH", "2", null, "N", null, null, "Y", "1", null, "N",
				"N", "Y", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ13", "采购退料单", "OT", "2", null, "N", null, null, "Y", "1", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ14", "其他出库", "OO", "2", null, "N", null, null, "Y", "2", null, "N",
				"N", "N", null, "N", "Y", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ15", "调拨单", "DB", "4", null, "N", null, null, "Y", "1", null, "N",
				"N", "Y", null, "N", "Y", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ17", "盘点单", "PD", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ18", "报废单", "BF", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ20", "齐套库存锁定单", "SD", "3", null, "N", null, null, "Y", null, null,
				"N", "Y", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ21", "完工制令单", "WG", "1", null, "N", null, null, "Y", "3", null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ14", "其他出库", null, "2", null, "Y", "1", null, "Y", "1", null, "Y",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ22", "IPQC单据", "IPQC", "3", null, "N", null, null, "Y", null, null,
				"N", "N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ23", "MRB单据", "MRB", "3", "2", "N", null, null, "Y", null, null, "N",
				"N", "N", "1606fadb923d436daaea6516a862e769", "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ24", "8D报告单据", "8D", "3", "2", "N", null, null, "Y", null, null, "N",
				"N", "N", "7f72d759ae464efd8b51db868f2e3346", "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ25", "复检单据", "FJ", null, null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ26", "品质检验单", null, "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ31", "设备采购", "SBCG", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ32", "设备改造", "SBGZ", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ33", "设备报修", "SBBX", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ34", "设备调拨", "SBDB", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ35", "设备报废", "SBBF", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ36", "封存启用", "FC", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ37", "委外维修", "WX", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ38", "设备整改", "SBZG", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ39", "备件采购", "BJCG", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ40", "备件报废", "BJBF", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);

		modelDocType = getWmsDocType(dataAuth, "DJ44", "设备租借", "SBZJ", "3", null, "N", null, null, "Y", null, null, "N",
				"N", "N", null, "N", "N", null, null);
		list.add(modelDocType);
		return list;
	}

	public static WmsDocType getWmsDocType(String dataAuth, String typeSn, String typeName, String docPrefix,
			String operateType, String erpDocType, String isInspection, String testStep, String sampLeType,
			String isHandover, String handoverWays, String isForbidDel, String isUpLoadErp, String isPdaDisplay,
			String isCrossAyth, String docSnRule, String isExcessReceive, String isExcessPick, String userId,
			String userName) {

		WmsDocType wmsDocType = new WmsDocType();
		wmsDocType.setDataAuth(dataAuth);
		wmsDocType.setTypeSn(typeSn);
		wmsDocType.setTypeName(typeName);
		wmsDocType.setDocPrefix(docPrefix);
		wmsDocType.setOperateType(operateType);
		wmsDocType.setErpDocType(erpDocType);
		wmsDocType.setIsInspection(isInspection);
		wmsDocType.setTestStep(testStep);
		wmsDocType.setSampleType(sampLeType);
		wmsDocType.setIsHandover(isHandover);
		wmsDocType.setHandoverWays(handoverWays);
		wmsDocType.setIsForbidDel(isForbidDel);
		wmsDocType.setIsUploadErp(isUpLoadErp);
		wmsDocType.setIsExcessPick(isExcessPick);
		wmsDocType.setIsCrossAyth(isCrossAyth);
		wmsDocType.setDocSnRule(docSnRule);
		wmsDocType.setIsExcessReceive(isExcessReceive);
		wmsDocType.setIsExcessPick(isExcessPick);
		wmsDocType.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		wmsDocType.setDeptId(dataAuth);
		wmsDocType.setCreateTime(DateKit.currentTime());
		return wmsDocType;

	}

	public static SysParameterIni getSysParameterIni(String dataAuth, String delFlag, String prgName, String vrClass,
			String vrDefValue, String vrDesc, String vrFlag, String vrFunc, String vrItem, String vrMemo, String vrName,
			Integer vrOrder, String vrType, String vrValue) {
		SysParameterIni sysParameterIni = new SysParameterIni();
		sysParameterIni.setDataAuth(dataAuth);
		sysParameterIni.setDeptId(dataAuth);
		sysParameterIni.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		sysParameterIni.setCreateTime(DateKit.currentTime());
		sysParameterIni.setDelFlag(delFlag);
		sysParameterIni.setPrgName(prgName);
		sysParameterIni.setVrClass(vrClass);
		sysParameterIni.setVrDefValue(vrDefValue);
		sysParameterIni.setVrDesc(vrDesc);
		sysParameterIni.setVrFlag(vrFlag);
		sysParameterIni.setVrFunc(vrFunc);
		sysParameterIni.setVrItem(vrItem);
		sysParameterIni.setVrMemo(vrMemo);
		sysParameterIni.setVrName(vrName);
		sysParameterIni.setVrOrder(new BigDecimal(vrOrder));
		sysParameterIni.setVrType(vrType);
		sysParameterIni.setVrValue(vrValue);
		
		return sysParameterIni;

	}

}
