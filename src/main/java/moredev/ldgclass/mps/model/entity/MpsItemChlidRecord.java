package moredev.ldgclass.mps.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：MPS物料原材料记录表模型
 * @author diguang.li
 * 2025-12-11
 */
@Table("T_MPS_ITEM_CHLID_RECORD")
@DataVersion
public class MpsItemChlidRecord implements BaseDomain {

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
	* 总成零件
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 原材料零件
	*/
	@Column(name = "CHILD_ITEM_CODE")
	@JsonProperty("childItemCode")
	private String childItemCode;
	/**
	* MPS编码
	*/
	@Column(name = "MPS_CODE")
	@JsonProperty("mpsCode")
	private String mpsCode;
	/**
	* 1
	*/
	@Column(name = "WEEK1")
	@JsonProperty("week1")
	private BigDecimal week1;
	/**
	* 2
	*/
	@Column(name = "WEEK2")
	@JsonProperty("week2")
	private BigDecimal week2;
	/**
	* 3
	*/
	@Column(name = "WEEK3")
	@JsonProperty("week3")
	private BigDecimal week3;
	/**
	* 4
	*/
	@Column(name = "WEEK4")
	@JsonProperty("week4")
	private BigDecimal week4;
	/**
	* 5
	*/
	@Column(name = "WEEK5")
	@JsonProperty("week5")
	private BigDecimal week5;
	/**
	* 6
	*/
	@Column(name = "WEEK6")
	@JsonProperty("week6")
	private BigDecimal week6;
	/**
	* 7
	*/
	@Column(name = "WEEK7")
	@JsonProperty("week7")
	private BigDecimal week7;
	/**
	* 8
	*/
	@Column(name = "WEEK8")
	@JsonProperty("week8")
	private BigDecimal week8;
	/**
	* 9
	*/
	@Column(name = "WEEK9")
	@JsonProperty("week9")
	private BigDecimal week9;
	/**
	* 10
	*/
	@Column(name = "WEEK10")
	@JsonProperty("week10")
	private BigDecimal week10;
	/**
	* 11
	*/
	@Column(name = "WEEK11")
	@JsonProperty("week11")
	private BigDecimal week11;
	/**
	* 12
	*/
	@Column(name = "WEEK12")
	@JsonProperty("week12")
	private BigDecimal week12;
	/**
	* 13
	*/
	@Column(name = "WEEK13")
	@JsonProperty("week13")
	private BigDecimal week13;
	/**
	* 14
	*/
	@Column(name = "WEEK14")
	@JsonProperty("week14")
	private BigDecimal week14;
	/**
	* 15
	*/
	@Column(name = "WEEK15")
	@JsonProperty("week15")
	private BigDecimal week15;
	/**
	* 16
	*/
	@Column(name = "WEEK16")
	@JsonProperty("week16")
	private BigDecimal week16;
	/**
	* 17
	*/
	@Column(name = "WEEK17")
	@JsonProperty("week17")
	private BigDecimal week17;
	/**
	* 18
	*/
	@Column(name = "WEEK18")
	@JsonProperty("week18")
	private BigDecimal week18;
	/**
	* 19
	*/
	@Column(name = "WEEK19")
	@JsonProperty("week19")
	private BigDecimal week19;
	/**
	* 20
	*/
	@Column(name = "WEEK20")
	@JsonProperty("week20")
	private BigDecimal week20;
	/**
	* 21
	*/
	@Column(name = "WEEK21")
	@JsonProperty("week21")
	private BigDecimal week21;
	/**
	* 22
	*/
	@Column(name = "WEEK22")
	@JsonProperty("week22")
	private BigDecimal week22;
	/**
	* 23
	*/
	@Column(name = "WEEK23")
	@JsonProperty("week23")
	private BigDecimal week23;
	/**
	* 24
	*/
	@Column(name = "WEEK24")
	@JsonProperty("week24")
	private BigDecimal week24;
	/**
	* 25
	*/
	@Column(name = "WEEK25")
	@JsonProperty("week25")
	private BigDecimal week25;
	/**
	* 26
	*/
	@Column(name = "WEEK26")
	@JsonProperty("week26")
	private BigDecimal week26;
	/**
	* 27
	*/
	@Column(name = "WEEK27")
	@JsonProperty("week27")
	private BigDecimal week27;
	/**
	* 28
	*/
	@Column(name = "WEEK28")
	@JsonProperty("week28")
	private BigDecimal week28;
	/**
	* 29
	*/
	@Column(name = "WEEK29")
	@JsonProperty("week29")
	private BigDecimal week29;
	/**
	* 30
	*/
	@Column(name = "WEEK30")
	@JsonProperty("week30")
	private BigDecimal week30;
	/**
	* 子物料用量
	*/
	@Column(name = "CHILD_QTY")
	@JsonProperty("childQty")
	private BigDecimal childQty;
	/**
	* MES第一周数量
	*/
	@Column(name = "MES_WEEK_FRI")
	@JsonProperty("mesWeekFri")
	private BigDecimal mesWeekFri;
	/**
	* MES第二周数量
	*/
	@Column(name = "MES_WEEK_SEC")
	@JsonProperty("mesWeekSec")
	private BigDecimal mesWeekSec;
	/**
	* 未完成数量
	*/
	@Column(name = "UNDO_ALL")
	@JsonProperty("undoAll")
	private BigDecimal undoAll;
	/**
	* 未完成数量(2周)
	*/
	@Column(name = "UNDO_WEEK2")
	@JsonProperty("undoWeek2")
	private BigDecimal undoWeek2;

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

	public String getChildItemCode() {
		return this.childItemCode;
	}

	public void setChildItemCode(String childItemCode) {
		this.childItemCode = childItemCode;
	}

	public String getMpsCode() {
		return this.mpsCode;
	}

	public void setMpsCode(String mpsCode) {
		this.mpsCode = mpsCode;
	}

	public BigDecimal getWeek1() {
		return this.week1;
	}

	public void setWeek1(BigDecimal week1) {
		this.week1 = week1;
	}

	public BigDecimal getWeek2() {
		return this.week2;
	}

	public void setWeek2(BigDecimal week2) {
		this.week2 = week2;
	}

	public BigDecimal getWeek3() {
		return this.week3;
	}

	public void setWeek3(BigDecimal week3) {
		this.week3 = week3;
	}

	public BigDecimal getWeek4() {
		return this.week4;
	}

	public void setWeek4(BigDecimal week4) {
		this.week4 = week4;
	}

	public BigDecimal getWeek5() {
		return this.week5;
	}

	public void setWeek5(BigDecimal week5) {
		this.week5 = week5;
	}

	public BigDecimal getWeek6() {
		return this.week6;
	}

	public void setWeek6(BigDecimal week6) {
		this.week6 = week6;
	}

	public BigDecimal getWeek7() {
		return this.week7;
	}

	public void setWeek7(BigDecimal week7) {
		this.week7 = week7;
	}

	public BigDecimal getWeek8() {
		return this.week8;
	}

	public void setWeek8(BigDecimal week8) {
		this.week8 = week8;
	}

	public BigDecimal getWeek9() {
		return this.week9;
	}

	public void setWeek9(BigDecimal week9) {
		this.week9 = week9;
	}

	public BigDecimal getWeek10() {
		return this.week10;
	}

	public void setWeek10(BigDecimal week10) {
		this.week10 = week10;
	}

	public BigDecimal getWeek11() {
		return this.week11;
	}

	public void setWeek11(BigDecimal week11) {
		this.week11 = week11;
	}

	public BigDecimal getWeek12() {
		return this.week12;
	}

	public void setWeek12(BigDecimal week12) {
		this.week12 = week12;
	}

	public BigDecimal getWeek13() {
		return this.week13;
	}

	public void setWeek13(BigDecimal week13) {
		this.week13 = week13;
	}

	public BigDecimal getWeek14() {
		return this.week14;
	}

	public void setWeek14(BigDecimal week14) {
		this.week14 = week14;
	}

	public BigDecimal getWeek15() {
		return this.week15;
	}

	public void setWeek15(BigDecimal week15) {
		this.week15 = week15;
	}

	public BigDecimal getWeek16() {
		return this.week16;
	}

	public void setWeek16(BigDecimal week16) {
		this.week16 = week16;
	}

	public BigDecimal getWeek17() {
		return this.week17;
	}

	public void setWeek17(BigDecimal week17) {
		this.week17 = week17;
	}

	public BigDecimal getWeek18() {
		return this.week18;
	}

	public void setWeek18(BigDecimal week18) {
		this.week18 = week18;
	}

	public BigDecimal getWeek19() {
		return this.week19;
	}

	public void setWeek19(BigDecimal week19) {
		this.week19 = week19;
	}

	public BigDecimal getWeek20() {
		return this.week20;
	}

	public void setWeek20(BigDecimal week20) {
		this.week20 = week20;
	}

	public BigDecimal getWeek21() {
		return this.week21;
	}

	public void setWeek21(BigDecimal week21) {
		this.week21 = week21;
	}

	public BigDecimal getWeek22() {
		return this.week22;
	}

	public void setWeek22(BigDecimal week22) {
		this.week22 = week22;
	}

	public BigDecimal getWeek23() {
		return this.week23;
	}

	public void setWeek23(BigDecimal week23) {
		this.week23 = week23;
	}

	public BigDecimal getWeek24() {
		return this.week24;
	}

	public void setWeek24(BigDecimal week24) {
		this.week24 = week24;
	}

	public BigDecimal getWeek25() {
		return this.week25;
	}

	public void setWeek25(BigDecimal week25) {
		this.week25 = week25;
	}

	public BigDecimal getWeek26() {
		return this.week26;
	}

	public void setWeek26(BigDecimal week26) {
		this.week26 = week26;
	}

	public BigDecimal getWeek27() {
		return this.week27;
	}

	public void setWeek27(BigDecimal week27) {
		this.week27 = week27;
	}

	public BigDecimal getWeek28() {
		return this.week28;
	}

	public void setWeek28(BigDecimal week28) {
		this.week28 = week28;
	}

	public BigDecimal getWeek29() {
		return this.week29;
	}

	public void setWeek29(BigDecimal week29) {
		this.week29 = week29;
	}

	public BigDecimal getWeek30() {
		return this.week30;
	}

	public void setWeek30(BigDecimal week30) {
		this.week30 = week30;
	}

	public BigDecimal getChildQty() {
		return this.childQty;
	}

	public void setChildQty(BigDecimal childQty) {
		this.childQty = childQty;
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

	public BigDecimal getUndoAll() {
		return this.undoAll;
	}

	public void setUndoAll(BigDecimal undoAll) {
		this.undoAll = undoAll;
	}

	public BigDecimal getUndoWeek2() {
		return this.undoWeek2;
	}

	public void setUndoWeek2(BigDecimal undoWeek2) {
		this.undoWeek2 = undoWeek2;
	}


}