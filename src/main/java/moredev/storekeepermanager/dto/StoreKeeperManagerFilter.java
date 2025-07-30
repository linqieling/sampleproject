package moredev.storekeepermanager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 查询封装对象
 * @author ztf
 *
 */
public class StoreKeeperManagerFilter {
	
	@JsonProperty("storeEmp")
	private Filter storeEmp;

	@JsonProperty("wmsItemControlDetail#controlValue")
	private Filter itemCodeId;
	
	@JsonProperty("__data_auth")
	private String dataAuth;
	
	
	
	public Filter getStoreEmp() {
		return storeEmp;
	}



	public void setStoreEmp(Filter storeEmp) {
		this.storeEmp = storeEmp;
	}



	public Filter getItemCodeId() {
		return itemCodeId;
	}



	public void setItemCodeId(Filter itemCodeId) {
		this.itemCodeId = itemCodeId;
	}



	public String getDataAuth() {
		return dataAuth;
	}



	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}



	/**
     * 查询条件封装对象
     * @author ztf
     *
     */
    public static class Filter {
    	private String op;
        private Object value;

        public String getOp() {
            return op;
        }

        public void setOp(String op) {
            this.op = op;
        }

        public Object getValue() {
            return value;
        }

        public void setValue(Object value) {
            this.value = value;
        }
    }
}
