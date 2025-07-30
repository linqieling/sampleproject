package moredev.productionctrl.feederinfo.model.entity.form;

/**
 * @author lcz
 *
 */
public class FeederStockInfoForm {
	
	
	private String dataAuth;
	
	private String feederSN;
	//维修原因
	private String reasonForRepair;

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getReasonForRepair() {
		return reasonForRepair;
	}

	public void setReasonForRepair(String reasonForRepair) {
		this.reasonForRepair = reasonForRepair;
	}

	public String getfeederSN() {
		return feederSN;
	}

	public void setfeederSN(String feederSN) {
		this.feederSN = feederSN;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((dataAuth == null) ? 0 : dataAuth.hashCode());
		result = prime * result + ((feederSN == null) ? 0 : feederSN.hashCode());
		result = prime * result + ((reasonForRepair == null) ? 0 : reasonForRepair.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		FeederStockInfoForm other = (FeederStockInfoForm) obj;
		if (dataAuth == null) {
			if (other.dataAuth != null)
				return false;
		} else if (!dataAuth.equals(other.dataAuth))
			return false;
		if (feederSN == null) {
			if (other.feederSN != null)
				return false;
		} else if (!feederSN.equals(other.feederSN))
			return false;
		if (reasonForRepair == null) {
			if (other.reasonForRepair != null)
				return false;
		} else if (!reasonForRepair.equals(other.reasonForRepair))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "FeederStockInfoForm [dataAuth=" + dataAuth + ", feederSN=" + feederSN + ", reasonForRepair="
				+ reasonForRepair + "]";
	}
	
	


	
	
}
