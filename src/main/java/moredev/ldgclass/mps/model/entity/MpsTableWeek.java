package moredev.ldgclass.mps.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：MPS表格周数模型
 * @author diguang.li
 * 2025-12-04
 */
@Table("T_MPS_TABLE_WEEK")
@DataVersion
public class MpsTableWeek implements BaseDomain {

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
	* MPS编码
	*/
	@Column(name = "MPS_CODE")
	@JsonProperty("mpsCode")
	private String mpsCode;
	/**
	* 1
	*/
	@Column(name = "DAY1")
	@JsonProperty("day1")
	private String day1;
	/**
	* 2
	*/
	@Column(name = "DAY2")
	@JsonProperty("day2")
	private String day2;
	/**
	* 3
	*/
	@Column(name = "DAY3")
	@JsonProperty("day3")
	private String day3;
	/**
	* 4
	*/
	@Column(name = "DAY4")
	@JsonProperty("day4")
	private String day4;
	/**
	* 5
	*/
	@Column(name = "DAY5")
	@JsonProperty("day5")
	private String day5;
	/**
	* 6
	*/
	@Column(name = "DAY6")
	@JsonProperty("day6")
	private String day6;
	/**
	* 7
	*/
	@Column(name = "DAY7")
	@JsonProperty("day7")
	private String day7;
	/**
	* 8
	*/
	@Column(name = "DAY8")
	@JsonProperty("day8")
	private String day8;
	/**
	* 9
	*/
	@Column(name = "DAY9")
	@JsonProperty("day9")
	private String day9;
	/**
	* 10
	*/
	@Column(name = "DAY10")
	@JsonProperty("day10")
	private String day10;
	/**
	* 11
	*/
	@Column(name = "DAY11")
	@JsonProperty("day11")
	private String day11;
	/**
	* 12
	*/
	@Column(name = "DAY12")
	@JsonProperty("day12")
	private String day12;
	/**
	* 13
	*/
	@Column(name = "DAY13")
	@JsonProperty("day13")
	private String day13;
	/**
	* 14
	*/
	@Column(name = "DAY14")
	@JsonProperty("day14")
	private String day14;
	/**
	* 15
	*/
	@Column(name = "DAY15")
	@JsonProperty("day15")
	private String day15;
	/**
	* 16
	*/
	@Column(name = "DAY16")
	@JsonProperty("day16")
	private String day16;
	/**
	* 17
	*/
	@Column(name = "DAY17")
	@JsonProperty("day17")
	private String day17;
	/**
	* 18
	*/
	@Column(name = "DAY18")
	@JsonProperty("day18")
	private String day18;
	/**
	* 19
	*/
	@Column(name = "DAY19")
	@JsonProperty("day19")
	private String day19;
	/**
	* 20
	*/
	@Column(name = "DAY20")
	@JsonProperty("day20")
	private String day20;
	/**
	* 21
	*/
	@Column(name = "DAY21")
	@JsonProperty("day21")
	private String day21;
	/**
	* 22
	*/
	@Column(name = "DAY22")
	@JsonProperty("day22")
	private String day22;
	/**
	* 23
	*/
	@Column(name = "DAY23")
	@JsonProperty("day23")
	private String day23;
	/**
	* 24
	*/
	@Column(name = "DAY24")
	@JsonProperty("day24")
	private String day24;
	/**
	* 25
	*/
	@Column(name = "DAY25")
	@JsonProperty("day25")
	private String day25;
	/**
	* 26
	*/
	@Column(name = "DAY26")
	@JsonProperty("day26")
	private String day26;
	/**
	* 27
	*/
	@Column(name = "DAY27")
	@JsonProperty("day27")
	private String day27;
	/**
	* 28
	*/
	@Column(name = "DAY28")
	@JsonProperty("day28")
	private String day28;
	/**
	* 29
	*/
	@Column(name = "DAY29")
	@JsonProperty("day29")
	private String day29;
	/**
	* 30
	*/
	@Column(name = "DAY30")
	@JsonProperty("day30")
	private String day30;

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

	public String getMpsCode() {
		return this.mpsCode;
	}

	public void setMpsCode(String mpsCode) {
		this.mpsCode = mpsCode;
	}

	public String getDay1() {
		return this.day1;
	}

	public void setDay1(String day1) {
		this.day1 = day1;
	}

	public String getDay2() {
		return this.day2;
	}

	public void setDay2(String day2) {
		this.day2 = day2;
	}

	public String getDay3() {
		return this.day3;
	}

	public void setDay3(String day3) {
		this.day3 = day3;
	}

	public String getDay4() {
		return this.day4;
	}

	public void setDay4(String day4) {
		this.day4 = day4;
	}

	public String getDay5() {
		return this.day5;
	}

	public void setDay5(String day5) {
		this.day5 = day5;
	}

	public String getDay6() {
		return this.day6;
	}

	public void setDay6(String day6) {
		this.day6 = day6;
	}

	public String getDay7() {
		return this.day7;
	}

	public void setDay7(String day7) {
		this.day7 = day7;
	}

	public String getDay8() {
		return this.day8;
	}

	public void setDay8(String day8) {
		this.day8 = day8;
	}

	public String getDay9() {
		return this.day9;
	}

	public void setDay9(String day9) {
		this.day9 = day9;
	}

	public String getDay10() {
		return this.day10;
	}

	public void setDay10(String day10) {
		this.day10 = day10;
	}

	public String getDay11() {
		return this.day11;
	}

	public void setDay11(String day11) {
		this.day11 = day11;
	}

	public String getDay12() {
		return this.day12;
	}

	public void setDay12(String day12) {
		this.day12 = day12;
	}

	public String getDay13() {
		return this.day13;
	}

	public void setDay13(String day13) {
		this.day13 = day13;
	}

	public String getDay14() {
		return this.day14;
	}

	public void setDay14(String day14) {
		this.day14 = day14;
	}

	public String getDay15() {
		return this.day15;
	}

	public void setDay15(String day15) {
		this.day15 = day15;
	}

	public String getDay16() {
		return this.day16;
	}

	public void setDay16(String day16) {
		this.day16 = day16;
	}

	public String getDay17() {
		return this.day17;
	}

	public void setDay17(String day17) {
		this.day17 = day17;
	}

	public String getDay18() {
		return this.day18;
	}

	public void setDay18(String day18) {
		this.day18 = day18;
	}

	public String getDay19() {
		return this.day19;
	}

	public void setDay19(String day19) {
		this.day19 = day19;
	}

	public String getDay20() {
		return this.day20;
	}

	public void setDay20(String day20) {
		this.day20 = day20;
	}

	public String getDay21() {
		return this.day21;
	}

	public void setDay21(String day21) {
		this.day21 = day21;
	}

	public String getDay22() {
		return this.day22;
	}

	public void setDay22(String day22) {
		this.day22 = day22;
	}

	public String getDay23() {
		return this.day23;
	}

	public void setDay23(String day23) {
		this.day23 = day23;
	}

	public String getDay24() {
		return this.day24;
	}

	public void setDay24(String day24) {
		this.day24 = day24;
	}

	public String getDay25() {
		return this.day25;
	}

	public void setDay25(String day25) {
		this.day25 = day25;
	}

	public String getDay26() {
		return this.day26;
	}

	public void setDay26(String day26) {
		this.day26 = day26;
	}

	public String getDay27() {
		return this.day27;
	}

	public void setDay27(String day27) {
		this.day27 = day27;
	}

	public String getDay28() {
		return this.day28;
	}

	public void setDay28(String day28) {
		this.day28 = day28;
	}

	public String getDay29() {
		return this.day29;
	}

	public void setDay29(String day29) {
		this.day29 = day29;
	}

	public String getDay30() {
		return this.day30;
	}

	public void setDay30(String day30) {
		this.day30 = day30;
	}


}