package moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年11月7日 下午2:56:39
 */
public class QmSamplingDetailVo {
	/**
	 * AC值
	 */
	@Column(name = "AC_VALUE")
	@JsonProperty("acValue")
	private BigDecimal acValue;
	/**
	 * AQL值
	 */
	@Column(name = "AQL_VALUE")
	@JsonProperty("aqlValue")
	private String aqlValue;
	/**
	 * 列顺序
	 */
	@Column(name = "COLUMN_SEQ")
	@JsonProperty("columnSeq")
	private BigDecimal columnSeq;
	/**
	 * 结束数量
	 */
	@Column(name = "END_QTY")
	@JsonProperty("endQty")
	private BigDecimal endQty;
	/**
	 * 检验等级
	 */
	@Column(name = "INSEPCT_GRADE")
	@JsonProperty("insepctGrade")
	private String insepctGrade;
	/**
	 * 样本大小字母
	 */
	@Column(name = "LETTER")
	@JsonProperty("letter")
	private String letter;
	/**
	 * RE值
	 */
	@Column(name = "RE_VALUE")
	@JsonProperty("reValue")
	private BigDecimal reValue;
	/**
	 * 行顺序
	 */
	@Column(name = "ROW_SEQ")
	@JsonProperty("rowSeq")
	private BigDecimal rowSeq;
	/**
	 * 样本大小
	 */
	@Column(name = "SAMPLE_QTY")
	@JsonProperty("sampleQty")
	private BigDecimal sampleQty;
	/**
	 * 开始数量
	 */
	@Column(name = "START_QTY")
	@JsonProperty("startQty")
	private BigDecimal startQty;
	/**
	 * 水平等级
	 */
	@Column(name = "TEST_GRADE")
	@JsonProperty("testGrade")
	private String testGrade;

	public BigDecimal getAcValue() {
		return acValue;
	}

	public void setAcValue(BigDecimal acValue) {
		this.acValue = acValue;
	}

	public String getAqlValue() {
		return aqlValue;
	}

	public void setAqlValue(String aqlValue) {
		this.aqlValue = aqlValue;
	}

	public BigDecimal getColumnSeq() {
		return columnSeq;
	}

	public void setColumnSeq(BigDecimal columnSeq) {
		this.columnSeq = columnSeq;
	}

	public BigDecimal getEndQty() {
		return endQty;
	}

	public void setEndQty(BigDecimal endQty) {
		this.endQty = endQty;
	}

	public String getInsepctGrade() {
		return insepctGrade;
	}

	public void setInsepctGrade(String insepctGrade) {
		this.insepctGrade = insepctGrade;
	}

	public String getLetter() {
		return letter;
	}

	public void setLetter(String letter) {
		this.letter = letter;
	}

	public BigDecimal getReValue() {
		return reValue;
	}

	public void setReValue(BigDecimal reValue) {
		this.reValue = reValue;
	}

	public BigDecimal getRowSeq() {
		return rowSeq;
	}

	public void setRowSeq(BigDecimal rowSeq) {
		this.rowSeq = rowSeq;
	}

	public BigDecimal getSampleQty() {
		return sampleQty;
	}

	public void setSampleQty(BigDecimal sampleQty) {
		this.sampleQty = sampleQty;
	}

	public BigDecimal getStartQty() {
		return startQty;
	}

	public void setStartQty(BigDecimal startQty) {
		this.startQty = startQty;
	}

	public String getTestGrade() {
		return testGrade;
	}

	public void setTestGrade(String testGrade) {
		this.testGrade = testGrade;
	}

}

