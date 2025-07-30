package com.more.mes.common.utils.tools.enums;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

/**
 * @Title 生产业务统一枚举容器
 * @Description 生产业务统一枚举容器
 * @ClassName WipBussEnumsContains
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-9-5 yuqian 创建类
 */
public class WipBussEnumsContains {

	/**
	 * 关联作业，关联类型 1：指令关联 2：接口关联
	 *
	 * @author yuqian
	 */
	public enum ProcessWorkTypeEnum {
		/**
		 * 生产作业
		 */
		PRODUCTION("1", "生产作业"),
		/**
		 * 关联作业
		 */
		RELATION("2", "装配作业"),
		/**
		 * 装配作业
		 */
		ASSEMBLING("3", "关联作业");

		private String code;

		private String value;

		ProcessWorkTypeEnum(String code, String value) {
			this.code = code;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setValue(String value) {
			this.value = value;
		}

		/**
		 * 根据作业类型获取相应的指令集合
		 * 
		 * @param workType   当前工序的工作类型
		 * @param groupInput 当前工序是否允许批量
		 * @return 与当前工序匹配的指令集合
		 */
		public static List<Map<String, Object>> getOrderListByWorkTypeCode(String workType, String groupInput) {
			if (StringUtils.isBlank(workType)) {
				return Collections.emptyList();
			}
			List<Map<String, Object>> orderList = new ArrayList<Map<String, Object>>();
			switch (workType) {
			case "1":
				if (Objects.deepEquals("Y", groupInput)) {
					Map<String, Object> inputMap = new HashMap<String, Object>();
					inputMap.put("value", ProductWorkTypeEnum.IN.getCode());
					inputMap.put("label", "投入");
					inputMap.put("seq", 1);
					orderList.add(inputMap);
				}
				Map<String, Object> outMap = new HashMap<String, Object>();
				outMap.put("value", ProductWorkTypeEnum.OUT.getCode());
				outMap.put("label", "产出");
				outMap.put("seq", 2);
				orderList.add(outMap);

				Map<String, Object> outCheckMap = new HashMap<String, Object>();
				outCheckMap.put("value", ProductWorkTypeEnum.OUT_CHECK.getCode());
				outCheckMap.put("label", "检验");
				outCheckMap.put("seq", 3);
				orderList.add(outCheckMap);
				break;
			case "2":
				Map<String, Object> outMap1 = new HashMap<String, Object>();
				outMap1.put("value", ProductWorkTypeEnum.ASSEMBLE.getCode());
				outMap1.put("label", "装配");
				outMap1.put("seq", 1);
				orderList.add(outMap1);

//				Map<String, Object> outCheckMap1 = new HashMap<String, Object>();
//				outCheckMap1.put("value", ProductWorkTypeEnum.OUT_CHECK.getCode());
//				outCheckMap1.put("label", "检验");
//				outCheckMap1.put("seq", 2);
//				orderList.add(outCheckMap1);
				break;
			case "3":
				Map<String, Object> outMap2 = new HashMap<String, Object>();
				outMap2.put("value", ProductWorkTypeEnum.RELATION.getCode());
				outMap2.put("label", "关联");
				outMap2.put("seq", 1);
				orderList.add(outMap2);

//				Map<String, Object> outCheckMap2 = new HashMap<String, Object>();
//				outCheckMap2.put("value", ProductWorkTypeEnum.OUT_CHECK.getCode());
//				outCheckMap2.put("label", "检验");
//				outCheckMap2.put("seq", 2);
//				orderList.add(outCheckMap2);
				break;
			default:
				return Collections.emptyList();
			}

			return orderList;

		}

	}

	/**
	 * 工装备件更换类型
	 *
	 * @author yuqian
	 */
	public enum DevicePartsChangeTypeEnum {
		/**
		 * 装配
		 */
		ASSEMBLING("1", "装配"),
		/**
		 * 更换
		 */
		CHANGE("2", "更换"),
		/**
		 * 装配
		 */
		REMOVE("3", "卸下"),
		/**
		 * 转产更换
		 */
		CHANGE_PRODUCE("4", "转产更换"),;

		private String code;

		private String value;

		DevicePartsChangeTypeEnum(String code, String value) {
			this.code = code;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setValue(String value) {
			this.value = value;
		}

	}

	/**
	 * 工装备件更换操作形式
	 *
	 * @author yuqian
	 */
	public enum DevicePartsChangeActionTypeEnum {
		/**
		 * 一键批量操作
		 */
		ONEKEYACTION("1", "一键批量操作"),
		/**
		 * 单个操作
		 */
		SINGLEACTION("2", "选择单个操作");

		private String code;

		private String value;

		DevicePartsChangeActionTypeEnum(String code, String value) {
			this.code = code;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setValue(String value) {
			this.value = value;
		}

	}

	/**
	 * 工作中心工作台工作类型（扫条码指令类型）
	 *
	 * @author yuqian
	 */
	public enum ProductWorkTypeEnum {
		/**
		 * 投入
		 */
		IN("IN", "投入"),
		/**
		 * 产出
		 */
		OUT("OUT", "产出"),
		/**
		 * 组装
		 */
		ASSEMBLE("ASSEMBLE", "组装"),
		/**
		 * 关联
		 */
		RELATION("RELATION", "关联"),
		/**
		 * 可疑品生成
		 */
		WIP_ERROR("WIP_ERROR", "生成可疑品"),
		/**
		 * 可疑品让步接收
		 */
		COMPROMISE_RECEIVE("COMPROMISE_RECEIVE", "可疑品让步接收"),
		/**
		 * 检验（以检验的方式产出）
		 */
		OUT_CHECK("OUT_CHECK", "检验"),
		/**
		 * 条码校
		 */
		SN_CHECK("SN_CHECK", "条码校验"),
		/**
		 * 包装
		 */
		CHECK_PACKAGE("CHECK_PACKAGE", "包装"),
		/**
		 * 自动过站
		 */
		AUTO_OUT("AUTO_OUT", "自动过站");

		private String code;

		private String value;

		ProductWorkTypeEnum(String code, String value) {
			this.code = code;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setValue(String value) {
			this.value = value;
		}

		/**
		 * 获取所有指令类型枚举CODE
		 *
		 * @return
		 */
		public static List<String> getProductWorkTypeCodes() {
			ProductWorkTypeEnum[] values = ProductWorkTypeEnum.values();
			List<String> codes = new ArrayList<String>();
			for (ProductWorkTypeEnum item : values) {
				codes.add(item.getCode());
			}
			return codes;
		}

		/**
		 * 通过指令编码获取指令枚举
		 *
		 * @return
		 */
		public static ProductWorkTypeEnum getProductWorkEnumByCode(String code) {
			ProductWorkTypeEnum[] values = ProductWorkTypeEnum.values();
			for (ProductWorkTypeEnum item : values) {
				if (Objects.deepEquals(item.getCode(), code)) {
					return item;
				}
			}
			return null;
		}
	}

	/**
	 * 指令结果（OK/NG）
	 *
	 * @author yuqian
	 */
	public enum OrderResultEnum {
		/**
		 * 成功
		 */
		OK("OK", "1", "成功"),
		/**
		 * 失败
		 */
		NG("NG", "1", "失败");

		private String code;

		private String key;

		private String value;

		private OrderResultEnum(String code, String key, String value) {
			this.code = code;
			this.key = key;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getKey() {
			return key;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setKey(String key) {
			this.key = key;
		}

		public void setValue(String value) {
			this.value = value;
		}

		/**
		 * 获取所有指令结果枚举CODE
		 *
		 * @return
		 */
		public static List<String> getOrderResultCodes() {
			OrderResultEnum[] values = OrderResultEnum.values();
			List<String> codes = new ArrayList<String>();
			for (OrderResultEnum item : values) {
				codes.add(item.getCode());
			}
			return codes;
		}

	}

	/**
	 * 工序生产方式 1:批次 2:个体
	 *
	 * @author yuqian
	 */
	public enum GroupProductionModelEnum {
		/**
		 * 按批次生产
		 */
		BATCH("1", "批次"),
		/**
		 * 按个体生产
		 */
		SINGLE("2", "个体");

		private String code;

		private String value;

		GroupProductionModelEnum(String code, String value) {
			this.code = code;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setValue(String value) {
			this.value = value;
		}

	}

	/**
	 * 关联作业，关联类型 1：指令关联 2：接口关联
	 *
	 * @author yuqian
	 */
	public enum ProductionRelationTypeEnum {
		/**
		 * 指令关联
		 */
		ORDER("1", "指令关联"),
		/**
		 * 接口关联
		 */
		INTERFACE("2", "接口关联");

		private String code;

		private String value;

		ProductionRelationTypeEnum(String code, String value) {
			this.code = code;
			this.value = value;
		}

		public String getCode() {
			return code;
		}

		public String getValue() {
			return value;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public void setValue(String value) {
			this.value = value;
		}

	}

}