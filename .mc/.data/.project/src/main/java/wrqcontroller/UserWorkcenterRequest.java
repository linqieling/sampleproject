package wrqcontroller;
 
import java.util.List;

public class UserWorkcenterRequest {
    private String userName; // 用户名字
    private List<String> groupCodes;
 
    // Getter 和 Setter 方法
    public List<String> getGroupCodes() {
        return groupCodes;
    }

    public void setGroupCodes(List<String> groupCodes) {
        this.groupCodes = groupCodes;
    }

    // Getter 和 Setter 方法
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }


}