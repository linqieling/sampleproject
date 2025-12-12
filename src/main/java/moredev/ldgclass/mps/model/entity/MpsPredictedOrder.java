package moredev.ldgclass.mps.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：MPS预测单模型
 * @author diguang.li
 * 2025-12-09
 */
@Table("T_MPS_PREDICTED_ORDER")
@DataVersion
public class MpsPredictedOrder implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 物料编码
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 1
	*/
	@Column(name = "DAY1")
	@JsonProperty("day1")
	private BigDecimal day1;
	/**
	* 2
	*/
	@Column(name = "DAY2")
	@JsonProperty("day2")
	private BigDecimal day2;
	/**
	* 3
	*/
	@Column(name = "DAY3")
	@JsonProperty("day3")
	private BigDecimal day3;
	/**
	* 4
	*/
	@Column(name = "DAY4")
	@JsonProperty("day4")
	private BigDecimal day4;
	/**
	* 5
	*/
	@Column(name = "DAY5")
	@JsonProperty("day5")
	private BigDecimal day5;
	/**
	* 6
	*/
	@Column(name = "DAY6")
	@JsonProperty("day6")
	private BigDecimal day6;
	/**
	* 7
	*/
	@Column(name = "DAY7")
	@JsonProperty("day7")
	private BigDecimal day7;
	/**
	* 8
	*/
	@Column(name = "DAY8")
	@JsonProperty("day8")
	private BigDecimal day8;
	/**
	* 9
	*/
	@Column(name = "DAY9")
	@JsonProperty("day9")
	private BigDecimal day9;
	/**
	* 10
	*/
	@Column(name = "DAY10")
	@JsonProperty("day10")
	private BigDecimal day10;
	/**
	* 11
	*/
	@Column(name = "DAY11")
	@JsonProperty("day11")
	private BigDecimal day11;
	/**
	* 12
	*/
	@Column(name = "DAY12")
	@JsonProperty("day12")
	private BigDecimal day12;
	/**
	* 13
	*/
	@Column(name = "DAY13")
	@JsonProperty("day13")
	private BigDecimal day13;
	/**
	* 14
	*/
	@Column(name = "DAY14")
	@JsonProperty("day14")
	private BigDecimal day14;
	/**
	* 15
	*/
	@Column(name = "DAY15")
	@JsonProperty("day15")
	private BigDecimal day15;
	/**
	* 16
	*/
	@Column(name = "DAY16")
	@JsonProperty("day16")
	private BigDecimal day16;
	/**
	* 17
	*/
	@Column(name = "DAY17")
	@JsonProperty("day17")
	private BigDecimal day17;
	/**
	* 18
	*/
	@Column(name = "DAY18")
	@JsonProperty("day18")
	private BigDecimal day18;
	/**
	* 19
	*/
	@Column(name = "DAY19")
	@JsonProperty("day19")
	private BigDecimal day19;
	/**
	* 20
	*/
	@Column(name = "DAY20")
	@JsonProperty("day20")
	private BigDecimal day20;
	/**
	* 21
	*/
	@Column(name = "DAY21")
	@JsonProperty("day21")
	private BigDecimal day21;
	/**
	* 22
	*/
	@Column(name = "DAY22")
	@JsonProperty("day22")
	private BigDecimal day22;
	/**
	* 23
	*/
	@Column(name = "DAY23")
	@JsonProperty("day23")
	private BigDecimal day23;
	/**
	* 24
	*/
	@Column(name = "DAY24")
	@JsonProperty("day24")
	private BigDecimal day24;
	/**
	* 25
	*/
	@Column(name = "DAY25")
	@JsonProperty("day25")
	private BigDecimal day25;
	/**
	* 26
	*/
	@Column(name = "DAY26")
	@JsonProperty("day26")
	private BigDecimal day26;
	/**
	* 27
	*/
	@Column(name = "DAY27")
	@JsonProperty("day27")
	private BigDecimal day27;
	/**
	* 28
	*/
	@Column(name = "DAY28")
	@JsonProperty("day28")
	private BigDecimal day28;
	/**
	* 29
	*/
	@Column(name = "DAY29")
	@JsonProperty("day29")
	private BigDecimal day29;
	/**
	* 30
	*/
	@Column(name = "DAY30")
	@JsonProperty("day30")
	private BigDecimal day30;
	/**
	* 前两周未完成工单数量
	*/
	@Column(name = "UNDO_WEEK2")
	@JsonProperty("undoWeek2")
	private BigDecimal undoWeek2;
	/**
	* 未完成工单数量
	*/
	@Column(name = "UNDO_ALL")
	@JsonProperty("undoAll")
	private BigDecimal undoAll;
	/**
	* MPS编码
	*/
	@Column(name = "MPS_CODE")
	@JsonProperty("mpsCode")
	private String mpsCode;
	/**
	* mes第一周数量
	*/
	@Column(name = "MES_WEEK_FRI")
	@JsonProperty("mesWeekFri")
	private BigDecimal mesWeekFri;
	/**
	* mes第二周数量
	*/
	@Column(name = "MES_WEEK_SEC")
	@JsonProperty("mesWeekSec")
	private BigDecimal mesWeekSec;
	/**
	* 存在BOM(1:是，0否)
	*/
	@Column(name = "BOM_EXSIT", defaultValue = "1")
	@JsonProperty("bomExsit")
	private String bomExsit;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getDay1() {
		return this.day1;
	}

	public void setDay1(BigDecimal day1) {
		this.day1 = day1;
	}

	public BigDecimal getDay2() {
		return this.day2;
	}

	public void setDay2(BigDecimal day2) {
		this.day2 = day2;
	}

	public BigDecimal getDay3() {
		return this.day3;
	}

	public void setDay3(BigDecimal day3) {
		this.day3 = day3;
	}

	public BigDecimal getDay4() {
		return this.day4;
	}

	public void setDay4(BigDecimal day4) {
		this.day4 = day4;
	}

	public BigDecimal getDay5() {
		return this.day5;
	}

	public void setDay5(BigDecimal day5) {
		this.day5 = day5;
	}

	public BigDecimal getDay6() {
		return this.day6;
	}

	public void setDay6(BigDecimal day6) {
		this.day6 = day6;
	}

	public BigDecimal getDay7() {
		return this.day7;
	}

	public void setDay7(BigDecimal day7) {
		this.day7 = day7;
	}

	public BigDecimal getDay8() {
		return this.day8;
	}

	public void setDay8(BigDecimal day8) {
		this.day8 = day8;
	}

	public BigDecimal getDay9() {
		return this.day9;
	}

	public void setDay9(BigDecimal day9) {
		this.day9 = day9;
	}

	public BigDecimal getDay10() {
		return this.day10;
	}

	public void setDay10(BigDecimal day10) {
		this.day10 = day10;
	}

	public BigDecimal getDay11() {
		return this.day11;
	}

	public void setDay11(BigDecimal day11) {
		this.day11 = day11;
	}

	public BigDecimal getDay12() {
		return this.day12;
	}

	public void setDay12(BigDecimal day12) {
		this.day12 = day12;
	}

	public BigDecimal getDay13() {
		return this.day13;
	}

	public void setDay13(BigDecimal day13) {
		this.day13 = day13;
	}

	public BigDecimal getDay14() {
		return this.day14;
	}

	public void setDay14(BigDecimal day14) {
		this.day14 = day14;
	}

	public BigDecimal getDay15() {
		return this.day15;
	}

	public void setDay15(BigDecimal day15) {
		this.day15 = day15;
	}

	public BigDecimal getDay16() {
		return this.day16;
	}

	public void setDay16(BigDecimal day16) {
		this.day16 = day16;
	}

	public BigDecimal getDay17() {
		return this.day17;
	}

	public void setDay17(BigDecimal day17) {
		this.day17 = day17;
	}

	public BigDecimal getDay18() {
		return this.day18;
	}

	public void setDay18(BigDecimal day18) {
		this.day18 = day18;
	}

	public BigDecimal getDay19() {
		return this.day19;
	}

	public void setDay19(BigDecimal day19) {
		this.day19 = day19;
	}

	public BigDecimal getDay20() {
		return this.day20;
	}

	public void setDay20(BigDecimal day20) {
		this.day20 = day20;
	}

	public BigDecimal getDay21() {
		return this.day21;
	}

	public void setDay21(BigDecimal day21) {
		this.day21 = day21;
	}

	public BigDecimal getDay22() {
		return this.day22;
	}

	public void setDay22(BigDecimal day22) {
		this.day22 = day22;
	}

	public BigDecimal getDay23() {
		return this.day23;
	}

	public void setDay23(BigDecimal day23) {
		this.day23 = day23;
	}

	public BigDecimal getDay24() {
		return this.day24;
	}

	public void setDay24(BigDecimal day24) {
		this.day24 = day24;
	}

	public BigDecimal getDay25() {
		return this.day25;
	}

	public void setDay25(BigDecimal day25) {
		this.day25 = day25;
	}

	public BigDecimal getDay26() {
		return this.day26;
	}

	public void setDay26(BigDecimal day26) {
		this.day26 = day26;
	}

	public BigDecimal getDay27() {
		return this.day27;
	}

	public void setDay27(BigDecimal day27) {
		this.day27 = day27;
	}

	public BigDecimal getDay28() {
		return this.day28;
	}

	public void setDay28(BigDecimal day28) {
		this.day28 = day28;
	}

	public BigDecimal getDay29() {
		return this.day29;
	}

	public void setDay29(BigDecimal day29) {
		this.day29 = day29;
	}

	public BigDecimal getDay30() {
		return this.day30;
	}

	public void setDay30(BigDecimal day30) {
		this.day30 = day30;
	}

	public BigDecimal getUndoWeek2() {
		return this.undoWeek2;
	}

	public void setUndoWeek2(BigDecimal undoWeek2) {
		this.undoWeek2 = undoWeek2;
	}

	public BigDecimal getUndoAll() {
		return this.undoAll;
	}

	public void setUndoAll(BigDecimal undoAll) {
		this.undoAll = undoAll;
	}

	public String getMpsCode() {
		return this.mpsCode;
	}

	public void setMpsCode(String mpsCode) {
		this.mpsCode = mpsCode;
	}

	public BigDecimal getMesWeekFri() {
		return this.mesWeekFri;
	}

	public void setMesWeekFri(BigDecimal mesWeekFri) {
		this.mesWeekFri = mesWeekFri;
	}

	public BigDecimal getMesWeekSec() {
		return this.mesWeekSec;
	}

	public void setMesWeekSec(BigDecimal mesWeekSec) {
		this.mesWeekSec = mesWeekSec;
	}

	public String getBomExsit() {
		return this.bomExsit;
	}

	public void setBomExsit(String bomExsit) {
		this.bomExsit = bomExsit;
	}


}