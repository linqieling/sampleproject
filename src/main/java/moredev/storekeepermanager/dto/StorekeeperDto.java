package moredev.storekeepermanager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class StorekeeperDto {
	
	@Column(name = "ID")
	@JsonProperty("id")
    private String id;
    
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
    private String dataAuth;
    
	@Column(name = "STORE_USER")
	@JsonProperty("storeUser")
    private String storeUser;
    
	@Column(name = "IS_SUPER")
	@JsonProperty("isSuper")
    private String isSuper;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDataAuth() {
        return dataAuth;
    }

    public void setDataAuth(String dataAuth) {
        this.dataAuth = dataAuth;
    }

    public String getStoreUser() {
        return storeUser;
    }

    public void setStoreUser(String storeUser) {
        this.storeUser = storeUser;
    }

    public String getIsSuper() {
        return isSuper;
    }

    public void setIsSuper(String isSuper) {
        this.isSuper = isSuper;
    }
}
