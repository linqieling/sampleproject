// 展示代码修改历史
function showCodeHistoryPopup(title,basePath,codeId,codeFlag,iframeName) {
    var flag = codeFlag;
    if (codeFlag=='class') {
        var codeType = $("input[name='codeType']:checked").val();
        flag =codeFlag+';'+codeType;
    }
    if (!iframeName) {
        iframeName =  window.frameElement.name;
    }
    showPopWin(basePath+'mpage/ide/code/codeHistoryCompare.jsp?id='+codeId+'&flag='+flag+'&piframeName='+iframeName, "100%", "100%",null,title,null, {});
}