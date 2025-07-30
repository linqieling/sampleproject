package moredev.systemmodel.datacollection.model.vo;

/**
 * 描述：数据采集单据Vo
 * 
 * @author wzy 2023-1-28
 */
public class DocInfoVo {
	// 单据号
	private String docNo;
	// 单据类型
	private String docType;

	public DocInfoVo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getDocNo() {
		return docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocType() {
		return docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

}
