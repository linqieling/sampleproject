package moredev.suhclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：汇博电测信息模型
 * @author diguang.li
 * 2025-08-28
 */
@Table("T_SC_HB_EM")
@DataVersion
public class ScHbEm implements BaseDomain {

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
	* 测试ID
	*/
	@Column(name = "TEST_ID")
	@JsonProperty("testId")
	private BigDecimal testId;
	/**
	* 测试编码
	*/
	@Column(name = "COUNTER")
	@JsonProperty("counter")
	private String counter;
	/**
	* 测试结果
	*/
	@Column(name = "TESTRESULT")
	@JsonProperty("testresult")
	private String testresult;
	/**
	* OS测试
	*/
	@Column(name = "O_STEST")
	@JsonProperty("oStest")
	private String oStest;
	/**
	* cond测试
	*/
	@Column(name = "CONDTEST")
	@JsonProperty("condtest")
	private String condtest;
	/**
	* 元件测试
	*/
	@Column(name = "YUANJIANTEST")
	@JsonProperty("yuanjiantest")
	private String yuanjiantest;
	/**
	* IR测试
	*/
	@Column(name = "IR_TEST")
	@JsonProperty("irTest")
	private String irTest;
	/**
	* ACW测试
	*/
	@Column(name = "ACWTEST")
	@JsonProperty("acwtest")
	private String acwtest;
	/**
	* ContInt测试
	*/
	@Column(name = "CONDINTTEST")
	@JsonProperty("condinttest")
	private String condinttest;
	/**
	* OSInt测试
	*/
	@Column(name = "OS_INTTEST")
	@JsonProperty("osInttest")
	private String osInttest;
	/**
	* IntOpen测试
	*/
	@Column(name = "INTOPENTEST")
	@JsonProperty("intopentest")
	private String intopentest;
	/**
	* 测试人员
	*/
	@Column(name = "TESTCONTROLER")
	@JsonProperty("testcontroler")
	private String testcontroler;
	/**
	* 测试时间
	*/
	@Column(name = "TESTDATE")
	@JsonProperty("testdate")
	private Date testdate;
	/**
	* 测试文件号码
	*/
	@Column(name = "TESTFILENUMBER")
	@JsonProperty("testfilenumber")
	private String testfilenumber;
	/**
	* 测试文件名称
	*/
	@Column(name = "TESTFILENAME")
	@JsonProperty("testfilename")
	private String testfilename;
	/**
	* 温度
	*/
	@Column(name = "TEMPERATURE")
	@JsonProperty("temperature")
	private String temperature;
	/**
	* 设备号码
	*/
	@Column(name = "EQUIPMENTNUMBER")
	@JsonProperty("equipmentnumber")
	private String equipmentnumber;
	/**
	* 是否维修
	*/
	@Column(name = "REPAIR")
	@JsonProperty("repair")
	private String repair;
	/**
	* 检测
	*/
	@Column(name = "APPEARCHECK")
	@JsonProperty("appearcheck")
	private String appearcheck;
	/**
	* 客户名称
	*/
	@Column(name = "CUSTOMNAME")
	@JsonProperty("customname")
	private String customname;
	/**
	* 工单号
	*/
	@Column(name = "ORDERNUM")
	@JsonProperty("ordernum")
	private String ordernum;
	/**
	* 物料号
	*/
	@Column(name = "MATERIALCODE")
	@JsonProperty("materialcode")
	private String materialcode;
	/**
	* 测试项目
	*/
	@Column(name = "ITEMS_VALUE")
	@JsonProperty("itemsValue")
	private String itemsValue;
	/**
	* Leak
	*/
	@Column(name = "LEAK")
	@JsonProperty("leak")
	private String leak;
	/**
	* 高频
	*/
	@Column(name = "HIGHFREQ")
	@JsonProperty("highfreq")
	private String highfreq;
	/**
	* 去空格条码
	*/
	@Column(name = "DEL_SPACE_SN")
	@JsonProperty("delSpaceSn")
	private String delSpaceSn;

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

	public BigDecimal getTestId() {
		return this.testId;
	}

	public void setTestId(BigDecimal testId) {
		this.testId = testId;
	}

	public String getCounter() {
		return this.counter;
	}

	public void setCounter(String counter) {
		this.counter = counter;
	}

	public String getTestresult() {
		return this.testresult;
	}

	public void setTestresult(String testresult) {
		this.testresult = testresult;
	}

	public String getOStest() {
		return this.oStest;
	}

	public void setOStest(String oStest) {
		this.oStest = oStest;
	}

	public String getCondtest() {
		return this.condtest;
	}

	public void setCondtest(String condtest) {
		this.condtest = condtest;
	}

	public String getYuanjiantest() {
		return this.yuanjiantest;
	}

	public void setYuanjiantest(String yuanjiantest) {
		this.yuanjiantest = yuanjiantest;
	}

	public String getIrTest() {
		return this.irTest;
	}

	public void setIrTest(String irTest) {
		this.irTest = irTest;
	}

	public String getAcwtest() {
		return this.acwtest;
	}

	public void setAcwtest(String acwtest) {
		this.acwtest = acwtest;
	}

	public String getCondinttest() {
		return this.condinttest;
	}

	public void setCondinttest(String condinttest) {
		this.condinttest = condinttest;
	}

	public String getOsInttest() {
		return this.osInttest;
	}

	public void setOsInttest(String osInttest) {
		this.osInttest = osInttest;
	}

	public String getIntopentest() {
		return this.intopentest;
	}

	public void setIntopentest(String intopentest) {
		this.intopentest = intopentest;
	}

	public String getTestcontroler() {
		return this.testcontroler;
	}

	public void setTestcontroler(String testcontroler) {
		this.testcontroler = testcontroler;
	}

	public Date getTestdate() {
		return this.testdate;
	}

	public void setTestdate(Date testdate) {
		this.testdate = testdate;
	}

	public String getTestfilenumber() {
		return this.testfilenumber;
	}

	public void setTestfilenumber(String testfilenumber) {
		this.testfilenumber = testfilenumber;
	}

	public String getTestfilename() {
		return this.testfilename;
	}

	public void setTestfilename(String testfilename) {
		this.testfilename = testfilename;
	}

	public String getTemperature() {
		return this.temperature;
	}

	public void setTemperature(String temperature) {
		this.temperature = temperature;
	}

	public String getEquipmentnumber() {
		return this.equipmentnumber;
	}

	public void setEquipmentnumber(String equipmentnumber) {
		this.equipmentnumber = equipmentnumber;
	}

	public String getRepair() {
		return this.repair;
	}

	public void setRepair(String repair) {
		this.repair = repair;
	}

	public String getAppearcheck() {
		return this.appearcheck;
	}

	public void setAppearcheck(String appearcheck) {
		this.appearcheck = appearcheck;
	}

	public String getCustomname() {
		return this.customname;
	}

	public void setCustomname(String customname) {
		this.customname = customname;
	}

	public String getOrdernum() {
		return this.ordernum;
	}

	public void setOrdernum(String ordernum) {
		this.ordernum = ordernum;
	}

	public String getMaterialcode() {
		return this.materialcode;
	}

	public void setMaterialcode(String materialcode) {
		this.materialcode = materialcode;
	}

	public String getItemsValue() {
		return this.itemsValue;
	}

	public void setItemsValue(String itemsValue) {
		this.itemsValue = itemsValue;
	}

	public String getLeak() {
		return this.leak;
	}

	public void setLeak(String leak) {
		this.leak = leak;
	}

	public String getHighfreq() {
		return this.highfreq;
	}

	public void setHighfreq(String highfreq) {
		this.highfreq = highfreq;
	}

	public String getDelSpaceSn() {
		return this.delSpaceSn;
	}

	public void setDelSpaceSn(String delSpaceSn) {
		this.delSpaceSn = delSpaceSn;
	}


}