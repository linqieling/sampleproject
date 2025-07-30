package moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年11月7日 下午2:47:31
 */
public class QmSamplingPlanVo {

	private String code;

	/**
	 * 抽样方案
	 */
	@Column(name = "PLAN_NAME")
	@JsonProperty("planName")
	private String planName;
	/**
	 * 抽样标准(数据字典SAMPLE_SCHEME)
	 */
	@Column(name = "SAMPLE_SCHEME")
	@JsonProperty("sampleScheme")
	private String sampleScheme;
	/**
	 * 检验阶别(数据字典TEST_STEP)
	 */
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;

	/**
	 * 明细数据
	 */
	@JsonProperty("datas")
	private Map<Object, List<QmSamplingDetailVo>> details;

	public Map<Object, List<QmSamplingDetailVo>> getDetails() {
		return details;
	}

	public void setDetails(Map<Object, List<QmSamplingDetailVo>> details) {
		this.details = details;
	}

	public String getPlanName() {
		return planName;
	}

	public void setPlanName(String planName) {
		this.planName = planName;
	}

	public String getSampleScheme() {
		return sampleScheme;
	}

	public void setSampleScheme(String sampleScheme) {
		this.sampleScheme = sampleScheme;
	}

	public String getTestStep() {
		return testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

}

