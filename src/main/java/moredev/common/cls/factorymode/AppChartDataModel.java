package moredev.common.cls.factorymode;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author 李长斌
 * 2023-05-30
 */
public class AppChartDataModel {
	private String name;
	// 图表类型 bar|line
	private String type;
	// 图表数据 pie图为控
	private List<Double> data;
	// pie图数值
	private double value;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public double getValue() {
		return value;
	}

	public void setValue(double value) {
		this.value = value;
	}

	public List<Double> getData() {
		if (data == null) {
			data = new ArrayList<Double>();
		}
		return data;
	}

	public void setData(List<Double> data) {
		this.data = data;
	}
}
