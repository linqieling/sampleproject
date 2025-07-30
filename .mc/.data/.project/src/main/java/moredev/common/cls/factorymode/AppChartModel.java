package moredev.common.cls.factorymode;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author 李长斌
 * 2023-05-30
 */
public class  AppChartModel{
	// 标题
		private String title;
		// 图表类型
		private String type;
		// 南丁格尔图类型 area为南丁格尔图
		private String roseType;
		// 横轴标题，需要与数据数组一一对应
		private List<String> echartsXaxis;
		// 数据数组
		private List<AppChartDataModel> seriesData;

		// Y轴单位
		private String unitName;

		// pie图序列名字
		private String seriesName;

		public String getTitle() {
			return title;
		}

		public void setTitle(String title) {
			this.title = title;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public String getRoseType() {
			return roseType;
		}

		public void setRoseType(String roseType) {
			this.roseType = roseType;
		}

		public List<String> getEchartsXaxis() {
			if (echartsXaxis == null) {
				echartsXaxis = new ArrayList<String>();
			}
			return echartsXaxis;
		}

		public void setEchartsXaxis(List<String> echartsXaxis) {
			this.echartsXaxis = echartsXaxis;
		}

		public List<AppChartDataModel> getSeriesData() {
			if (seriesData == null) {
				seriesData = new ArrayList<AppChartDataModel>();
			}
			return seriesData;
		}

		public void setSeriesData(List<AppChartDataModel> seriesData) {
			this.seriesData = seriesData;
		}

		public String getSeriesName() {
			return seriesName;
		}

		public void setSeriesName(String seriesName) {
			this.seriesName = seriesName;
		}

		public String getUnitName() {
			return unitName;
		}

		public void setUnitName(String unitName) {
			this.unitName = unitName;
		}
}
