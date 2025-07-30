package moredev.common.cls.model.vo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class TempBasisVo {
	// div id索引
	int pageIndex = 1;

	int rowQty;

	int colQty;

	int batch;

	BigDecimal rowSpace;

	BigDecimal colSpace;

	int printSheet;

	int printNum;

	int maxCout;

	int end;

	int start;

	int masterDataIndex = 0;
	// 获取标签集合数据
	int labCount = 0;

	boolean hasRepeatedTable;

	boolean continueCurrent;

	// 页脚标志
	boolean footerFlag;
	// 页脚Id
	String footerId;


	List<Map<String, Object>> resultList;

	List<Map<String, Object>> subList;

	public int getPageIndex() {
		return pageIndex;
	}

	public void setPageIndex(int pageIndex) {
		this.pageIndex = pageIndex;
	}

	public int getRowQty() {
		return rowQty;
	}

	public void setRowQty(int rowQty) {
		this.rowQty = rowQty;
	}

	public int getColQty() {
		return colQty;
	}

	public void setColQty(int colQty) {
		this.colQty = colQty;
	}

	public int getBatch() {
		return batch;
	}

	public void setBatch(int batch) {
		this.batch = batch;
	}

	public List<Map<String, Object>> getResultList() {
		return resultList;
	}

	public void setResultList(List<Map<String, Object>> resultList) {
		this.resultList = resultList;
	}

	public BigDecimal getRowSpace() {
		return rowSpace;
	}

	public void setRowSpace(BigDecimal rowSpace) {
		this.rowSpace = rowSpace;
	}

	public BigDecimal getColSpace() {
		return colSpace;
	}

	public void setColSpace(BigDecimal colSpace) {
		this.colSpace = colSpace;
	}


	public int getPrintNum() {
		return printNum;
	}

	public void setPrintNum(int printNum) {
		this.printNum = printNum;
	}

	public int getPrintSheet() {
		return printSheet;
	}

	public void setPrintSheet(int printSheet) {
		this.printSheet = printSheet;
	}

	public int getMaxCout() {
		return maxCout;
	}

	public void setMaxCout(int maxCout) {
		this.maxCout = maxCout;
	}

	public int getEnd() {
		return end;
	}

	public void setEnd(int end) {
		this.end = end;
	}

	public int getStart() {
		return start;
	}

	public void setStart(int start) {
		this.start = start;
	}

	public List<Map<String, Object>> getSubList() {
		return subList;
	}

	public void setSubList(List<Map<String, Object>> subList) {
		this.subList = subList;
	}

	public int getMasterDataIndex() {
		return masterDataIndex;
	}

	public void setMasterDataIndex(int masterDataIndex) {
		this.masterDataIndex = masterDataIndex;
	}

	public int getLabCount() {
		return labCount;
	}

	public void setLabCount(int labCount) {
		this.labCount = labCount;
	}

	public boolean isHasRepeatedTable() {
		return hasRepeatedTable;
	}

	public void setHasRepeatedTable(boolean hasRepeatedTable) {
		this.hasRepeatedTable = hasRepeatedTable;
	}

	public boolean isContinueCurrent() {
		return continueCurrent;
	}

	public void setContinueCurrent(boolean continueCurrent) {
		this.continueCurrent = continueCurrent;
	}

	public boolean isFooterFlag() {
		return footerFlag;
	}

	public void setFooterFlag(boolean footerFlag) {
		this.footerFlag = footerFlag;
	}

	public String getFooterId() {
		return footerId;
	}

	public void setFooterId(String footerId) {
		this.footerId = footerId;
	}

}
