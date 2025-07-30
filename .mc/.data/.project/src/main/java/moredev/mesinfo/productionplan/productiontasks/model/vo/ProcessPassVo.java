package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

/**
 * @Description:TODO
 * @version 1.0
 * @author lql
 * @date 2025年6月13日 下午9:10:10
 */
public class ProcessPassVo extends WipTracking {
    @Column(name = "UNAME")
    @JsonProperty("uname")
    private String uname;

    public String getUname() {
        return uname;
    }

    public void setUname(String uname) {
        this.uname = uname;
    }

}

