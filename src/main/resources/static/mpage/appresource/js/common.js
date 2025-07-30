// 预览文件
function onPreview(previewPath, name){
    const win = window.open(
        '/preview/onlinePreview?url=' + encodeURIComponent(Base64.encode(location.origin + previewPath)),
        '_blank',
        'noopener,noreferrer',
    );
    setTimeout(() => {
        win.document.title = name;
    }, 1000);
}

// 下载文件
function onDownload(filePath, fileName){
    const link = document.createElement('a');
    link.style.display = 'none';
    link.href = filePath;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

// 是否图片
function isImg(fileName) {
    const imgReg = /[\s\S]+\.(jpe?g|png|bmp|gif|tif)$/i;
    return imgReg.test(fileName);
}

// 是否pdf文件
function isPdf(fileName) {
    const pdfReg = /[\s\S]+\.(pdf)$/i;
    return pdfReg.test(fileName);
}

var langTypeArr = [];
// 国际化按钮点击
function langBtnClick(e){
    const input = $(e.target).parent().find('.lang-input');
    let key = $(input).val()
    util.showLoading();
    $.ajax({
        type: "GET",
        dataType: "json",
        url: util.getContextPath() + "/api/v1/language/getInfoByKey?key=" + key + "&moduleCode=mc_plf",
        success: function (data) {
            util.closeLoading();
            if (data.code == "200") {
                keyId = data.data.id;
                //获取到的多语言信息放进langTypeArr 给保存使用
                langTypeArr = [];
                data.data.listLanguage.forEach(item => {
                    langTypeArr.push(item);
                    $('#'+item.languageKey).val(item.value)
                })

                //获取本地语种
                $.ajax({
                    type: "GET",
                    dataType: "json",
                    url: util.getContextPath() + "/language/getUserToken",
                    success: function (data) {
                        if (data.code == "200") {
                            let locale = data.msg;
                            if ('zh_CN' === locale) {
                                if ($('#CHINESE').val() === '') {
                                    $('#CHINESE').val(key)
                                }
                            } else if ('en_US' === locale) {
                                if ($('#ENGLISH').val() === '') {
                                    $('#ENGLISH').val(key)
                                }

                            } else {
                                if ($('#TRADITIONAL').val() === '') {
                                    $('#TRADITIONAL').val(key)
                                }
                            }
                            let isFreeMode = $("#isFreeMode").val();
                            let icon = "";
                            if (isFreeMode == "true") {
                                icon = "<span onclick='showFreeModal()' class='free-msg-icon-container small' style='height: 16px;margin-left: 4px;'><i" +
                                    "                            class='layui-icon free-msg-icon' ></i></span>";
                            }
                            util.initLangMap('["新增国际化方案", "确定", "取消"]');
                            const title = util.getLangShow("新增国际化方案");
                            const confirmText = util.getLangShow("确定");
                            const cancelText = util.getLangShow("取消");
                            layer.open({
                                //调整弹框的大小
                                move: false,
                                area: ['420px', '470px'],
                                type: 1,
                                skin: 'layui-layer-molv',
                                title: [title + icon],
                                //弹窗页面
                                content: $('#popLang'),
                                btn: [confirmText, cancelText],
                                yes: function (index) {
                                    saveLang(keyId, input)
                                    layer.close(index)
                                },
                                error: function () {
                                    layer.msg('请求失败，请稍后再试~');
                                }
                            });
                        }
                    },
                    error: function (msg) {
                        util.closeLoading();
                        util.alert("error:" + msg);
                    }
                });

            } else {
                util.alert(data.msg);
            }
        },
        error: function (msg) {
            util.closeLoading();
            util.alert("error:" + msg);
        }
    });
}
// 保存国际化信息
function saveLang(keyId, input) {
    let key = $(input).val()
    let moduleCode = 'mc_plf'
    let scope = "0"
    let id = keyId;
    let listLanguage = [];
    listLanguage.push({languageKey: 'CHINESE', value: $('#CHINESE').val()})
    listLanguage.push({languageKey: 'ENGLISH', value: $('#ENGLISH').val()})
    listLanguage.push({languageKey: 'TRADITIONAL', value: $('#TRADITIONAL').val()})
    for (let i = 0; i < langTypeArr.length; i++) {
        var item = langTypeArr[i];
        if (item.languageKey == 'CHINESE' || item.languageKey == 'ENGLISH' || item.languageKey == 'TRADITIONAL') {
            continue;
        }
        listLanguage.push({languageKey: item.languageKey, value: $('#'+item.languageKey).val()})
    }

    let data = {id: id, key: key, moduleCode: moduleCode, scope: scope, listLanguage: listLanguage}
    $.ajax({
        type: "POST",
        dataType: "json",
        contentType: "application/json;charset=UTF-8",
        url: util.getContextPath() + "/api/v1/language/modify",
        data: JSON.stringify(data),
        success: function (data) {
            util.alert(data?.msg);
        },
        error: function (msg) {
            util.closeLoading();
            util.alert("error:" + msg);
        }
    });
}
