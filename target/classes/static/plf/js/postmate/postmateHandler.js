/**
 * 使用本工具前需引入 plf/js/postmate/postmate.min.js
 */

var postmateHandler = new Postmate.Model({
	receiveData:receiveData,
});
function receiveData(data){
	console.log('jsp-receiveData',data)
    if(data && Array.isArray(data)){
        for(var i=0;i<data.length;i+=1){
            var type = data[i]?.type;
            switch (type) {
                case 'theme':{
                    window.location.reload();
                    break;
                }
                default:{
                    break;
                }
            }
        }
    }
}
/**
 * 发送信息
 * @param type 信息类型
 * @param data 信息内容
 */
function postMateFunc(type,data){
    postmateHandler.then(parent => {
        parent.emit(type, data);
    });
}

/**
 * 发送信息
 * @param data:{type:信息类型，payload:信息内容{tabTagkey:唯一标识，funcCode：菜单唯一标识，path：页面路径，tabTitle：标题，pageType：标签页类型--1: 单页 2:多页}}
 */
function postMateEmit(data){
    if(data.type){
        if(!data.payload){
            data['payload'] = {}
        }
        postMateFunc('emitMsg', data);
    }
}

/**
 * 发送新增标签页信息
 * @param data 信息内容 {tabTagkey:唯一标识，funcCode：菜单唯一标识，path：页面路径，tabTitle：标题，pageType：标签页类型--1: 单页 2:多页}
 */
function postMatePushTag(data){
    postMateFunc('emitMsg', {
        type:'pushTag',
        payload:data
    });
}

/**
 * 发送替换标签页信息
 * @param data 信息内容 {tabTagkey:唯一标识，funcCode：菜单唯一标识，path：页面路径，tabTitle：标题，pageType：标签页类型--1: 单页 2:多页}
 */
function postMateReplaceTag(data){
    postMateFunc('emitMsg', {
        type:'replaceTag',
        payload:data
    });
}

/**
 * 发送删除标签页信息
 * @param data 信息内容 {tabTagkey:唯一标识，funcCode：菜单唯一标识，path：页面路径，tabTitle：标题，pageType：标签页类型--1: 单页 2:多页}
 */
function postMateRemoveTag(data){
    postMateFunc('emitMsg', {
        type:'removeTag',
        payload:data
    });
}