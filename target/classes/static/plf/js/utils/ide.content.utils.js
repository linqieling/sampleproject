/* global define */

/* eslint-disable strict */

;(function ($) {
    'use strict'

    var defaults = {
        userId: null,
        bussUrl: null,
        bussID: null,
        bussColumn: '0',
        bussDialect: 'CODE_BASE',
        isProcessing: false,
        contChanged: false,
        timeInterval: 5000,// 5s
        contextPath: '',
        urlSave: '',
        urlGet: '',
        urlDel: '',
        comparePath: '',
        needLock: false,//是否需要所
        firstLoadDB: {
            "CODE_BASE": true,
            "CODE_ORACLE": true,
            "CODE_SQLSERVER": true,
            "CODE_MYSQL": true,
            "CODE_PG": true
        },//数据库切换的初次加载记录
        textPool: {
            confirmTip: '<dict:lang value="内容已被修改，确定要比对修改吗？" />', popTitle: '<dict:lang value="比对" />',
            cacheNotice: '<dict:lang value="缓存内容太多，请注意清理缓存！" />'
        }
    };

    var _timer = null;//定时器全局
    var _firstMemMsgTips = true;//缓存提示
    var _keyPrefix = "mcidecont_";//key前缀，前端缓存使用，区分是缓存累心

    /**
     * Constructor
     * @param {[Node]} element [Select element]
     * @param {[Object]} options [Option object]
     */
    function ideContentUtils(element, options) {

        /* Reverse lookup */
        this.ideEl = element;

        /* Element */
        this.$ideEl = $(element);

        this.settings = $.extend({}, defaults, options);
        this.settings.urlSave = this.settings.contextPath + "msContentIde/saveIdeContent";
        this.settings.urlGet = this.settings.contextPath + "msContentIde/getIdeContent";
        this.settings.urlDel = this.settings.contextPath + "msContentIde/deleteIdeContent";

        var _protocol = window.location.protocol;
        var _host = window.location.host;
        var _port = window.location.port;
        var bussUrl = window.location.href.replace(_protocol + "//" + _host, "").replace(window.location.search, "");
        this.settings.bussUrl = bussUrl;

        var _this = this;
        var _urlSave = this.settings.urlSave;
        this.ideEl.on("update", function (_editor) {
            if (!_editor.options.readOnly) {

                _this.settings.contChanged = true;
                if (!_this.settings.needLock) {//无锁功能
                    if (_this.settings.firstLoadDB[_this.settings.bussDialect]) {
                        _this.settings.firstLoadDB[_this.settings.bussDialect] = false;
                        //进行内容比对
                        _this.toContCompare(_editor, _this);

                    }
                }
            }
        });

        //ide 内容改变
        this.ideEl.on("change", function (_editor, change) {
            console.log("----change---------" + change);
            if (!_editor.options.readOnly && _this.settings.needLock) {//排除只读情况且有锁功能
                _this.settings.contChanged = true;
            }
        });

        //ide 失去焦点
        this.ideEl.on("blur", function (_editor, _event) {
            //console.log("----ide blur---------" + _event);
            if (typeof (_urlSave != 'undefined') && !_editor.options.readOnly
                && _this.settings.contChanged) {
                _this.saveIdeContent(_urlSave, _this);
            }
        });

        //ide option改变 ，用户锁的监控
        this.ideEl.on("optionChange", function (_editor, _option) {
            //console.log("----ide optionChange---------" + _option);
            if ('readOnly' === _option && !_editor.options.readOnly) {//获取锁 读取缓存内容
                //_this.toContCompare(_editor, _this);
                if (_this.settings.firstLoadDB[_this.settings.bussDialect]) {
                    _this.settings.firstLoadDB[_this.settings.bussDialect] = false;
                    _this.toContCompare(_editor, _this);
                }
            }
        });

    }

    $.extend(ideContentUtils.prototype, {

        /**
         * 定时器开关
         */
        openTimer: function (_this, _isOpend) {
            if (null == _timer && _isOpend) {
                _timer = setInterval(function () {
                    //console.log("-----------timer is running ---------");
                    _this.saveIdeContent(_this.settings.urlSave, _this);
                }, _this.settings.timeInterval);
            } else {
                clearInterval(_timer);
                _timer = null;
            }

        },

        /**
         * 内容比对调用
         */
        toContCompare: function (_editor, _this) {
            _this.getIdeContent(_this.settings.urlGet, function (_content) {
                if (null != _content && '' != _content && _content != _editor.getValue()) {//内容比较是否需要优化？ && md5(_content) != md5(_editor.getValue())
                    var index = layui.use(['layer'], function () {
                        //var layer = layui.layer;
                        top.layer.confirm(_this.settings.textPool.confirmTip, {
                            title: _GLO_CONFIRM_TITLE_CUSTOM, //'摩尔提示'
                            skin: 'layui-layer-molv',
                            resize: false,
                            btn: [_GLO_VALIDATE_OK, _GLO_VALIDATE_CANCEL] //'确定','取消'
                        }, function (index) {
                            //确定时 执行
                            top.layer.close(index);

                            var w = $(parent.window).width();
                            var h = $(parent.window).height();

                            layui.use(['layer'], function () {
                                //var layer = layui.layer;
                                top.layer.open({
                                    type: 2,
                                    skin: 'layui-layer-molv',
                                    title: _this.settings.textPool.popTitle,
                                    offset: 'auto',
                                    shade: false,
                                    maxmin: false,
                                    btnAlign: 'c',
                                    id: 'view',
                                    shadeClose: false, //点击遮罩关闭层
                                    area: [w + 'px', (h + 20) + 'px'],
                                    content: [_this.settings.contextPath + 'plf/page/sysmain/code/cacheCodeCompare.jsp?id=' + _this.settings.bussID + '&idVer=0&flag=0&iframeName=' + window.name, 'no'],
                                    resize: true,
                                    btn: [_GLO_VALIDATE_OK, _GLO_VALIDATE_CANCEL]
                                    , yes: function (index, layero) {
                                        //按钮【按钮一】的回调
                                        var _iframe = top.parent.frames['layui-layer-iframe' + index];
                                        _iframe.confirm(_this);
                                    }
                                    , btn2: function (index, layero) {
                                        //按钮【按钮二】的回调
                                        var _iframe = top.parent.frames['layui-layer-iframe' + index];
                                        _iframe.cancel(_this);
                                    },
                                    cancel: function () {
                                        console.log(" -------------- canceled -----   ");
                                        //打开定时器
                                        _this.openTimer(_this, true);
                                    },
                                    success: function (layero, index) {
                                        var _iframe = top.parent.frames['layui-layer-iframe' + index];
                                        _iframe.initFromParent(_this, _content);
                                    }
                                });

                            });
                        }, function () {
                            //取消时 执行
                            top.layer.close(top.layer.index);
                            //打开定时器
                            _this.openTimer(_this, true);
                        });
                    });
                } else {
                    // 不需比对，打开定时器
                    _this.openTimer(_this, true);
                }
            }, false, _this.settings.bussDialect);
        },

        /**
         * 存储key计算
         */
        getContentKey: function (dbKey) {
            if (typeof (dbKey) == 'undefined') {
                dbKey = this.settings.bussDialect;
            }

            if (typeof (this.settings.userId) == 'undefiend' || typeof (this.settings.bussUrl) == 'undefiend' || typeof (this.settings.bussID) == 'undefiend'
                || typeof (this.settings.bussColumn) == 'undefiend' || typeof (this.settings.bussDialect) == 'undefiend') {
                return "";
            }

            var keyString = this.settings.userId + "-" + this.settings.bussUrl + "-" + this.settings.bussID + "-" + this.settings.bussColumn + "-" + dbKey;
            return _keyPrefix + md5(keyString);
        },

        /**
         * 内容db保存代码逻辑
         */
        saveIdeContentSection: function (_url, _bussContent, _this) {
            //var _this = this;
            $.ajax({
                type: "POST",
                dataType: "json",
                async: false,
                url: _url,
                data: {
                    'bussUrl': _this.settings.bussUrl,
                    'bussID': _this.settings.bussID,
                    'bussColumn': _this.settings.bussColumn,
                    'bussDialect': _this.settings.bussDialect,
                    'bussContent': _bussContent
                },
                success: function (data) {
                    //console.log('---content save success---');
                    _this.settings.isProcessing = false;
                    _this.settings.contChanged = false;
                },
                error: function (msg) {
                    //console.log('---content save error---'+msg);
                    _this.settings.isProcessing = false;
                }

            });
        },

        /**
         * 内容db保存代码逻辑
         */
        getIdeContentSection: function (_url, _callBackFun, _needSetValue) {
            var ideEl = this.ideEl;
            var dataJson = {
                "bussUrl": this.settings.bussUrl,
                "bussID": this.settings.bussID,
                "bussColumn": this.settings.bussColumn,
                "bussDialect": this.settings.bussDialect
            };
            $.ajax({
                type: "POST",
                dataType: "text",
                async: false,
                url: _url,
                data: dataJson,
                success: function (data) {
                    console.log("getIdeContentSection:" + data);
                    var json = eval('(' + data + ')');
                    if (json.code == "200") {
                        console.log("--ide content loaded--");
                        if (_needSetValue) {
                            ideEl.setValue(json.msg);
                        }

                        if (null != _callBackFun) {
                            _callBackFun(json.msg);
                        }
                    }
//    				else {
//						console.log("--ide content loaded by _callBackFun --");
//						_callBackFun(json.msg)
//    				} 
                },
                error: function (msg) {
                    console.log("--ide content loaded by ajax error --" + msg);
                }

            });
        },

        deleteIdeContentSection: function (_url, _dbKey) {

            if (typeof (_dbKey) == 'undefined') {
                _dbKey = this.settings.bussDialect;
            }
            $.ajax({
                type: "POST",
                dataType: "json",
                async: false,
                url: this.settings.urlDel,
                data: {
                    'bussUrl': this.settings.bussUrl,
                    'bussID': this.settings.bussID,
                    'bussColumn': this.settings.bussColumn,
                    'bussDialect': _dbKey
                },
                success: function (data) {
                    console.log("--ide content deleted--");
                },
                error: function (msg) {
                    console.log("--ide content deleted when operating delete--");
                    console.log(msg);
                }
            });
        },

        /**
         * bussID:关联业务Id,bussColumn:涉及到的字段, bussDialect:数据库类型
         */
        saveIdeContent: function (_url, _thisTemp) {
            var _this = this;
            //内容危改变，直接返回
            if (typeof (_thisTemp) != 'undefined') {
                _this = _thisTemp;
            }

            var ideEl = _this.ideEl;

            if (!_this.settings.contChanged || ideEl.options.readOnly) {
                return;
            }

            if (_this.settings.isProcessing) {
                console.log('---content is processing---');
                return;
            }

            var bussContent = ideEl.getValue();
            if ('' == bussContent) {
                return;
            }

            _this.settings.isProcessing = true;
            //本地缓存
            if (window.localStorage) {
                var contentKey = _this.getContentKey(_thisTemp.settings.bussDialect);

                try {
                    localStorage.setItem(contentKey, bussContent);
                    _this.settings.isProcessing = false;
                } catch (err) {
                    console.log("-- out of local cache size --");

                    if (_firstMemMsgTips) {

                        top.layer.open({
                            type: 1,
                            skin: 'layui-layer-molv',
                            title: _GLO_ALERT_TITLE_CUSTOM,
                            offset: 'rb',
                            shade: false,
                            resize: false,
                            //id: "_popIndex",//保证唯一
                            //maxmin: true,
                            time: _this.settings.timeInterval + 1000,
                            content: '<div style="height:120px;width:100%;vertical-align:middle;display:table-cell;"><span style="margin-left:8px;margin-right:8px;">' + _this.settings.textPool.cacheNotice + '<span></div>',
                            success: function (layero, index) {
                                _firstMemMsgTips = false;
                            }
                        });
                    }

                    //删除当前key缓存，大缓存才能入库
                    localStorage.removeItem(contentKey);

                    //删除一半缓存n/2
                    var keyArr = new Array();
                    for (var item in window.localStorage) {
                        if (item.indexOf(_keyPrefix) != -1) {
                            keyArr.push(item);
                        }
                    }
                    $.each(keyArr, function (index, key) {
                        if (index <= keyArr.length / 2) {
                            console.log(index);
                            localStorage.removeItem(key);
                        }

                    });

                    //存满会报错,改用db+cache模式
                    _this.saveIdeContentSection(_url, bussContent, _this);
                }

            } else {
                console.log("--localStorage not supported by current browser --");
                _this.saveIdeContentSection(_url, bussContent, _this);
            }
        },

        /**
         * 内容读取，先从本地缓存获取，本地没有再从后台获取
         * _needSetValue: 是否需要将值回写到ide
         */
        getIdeContent: function (_url, _callBackFun, _needSetValue, _bussDialect) {
            var ideEl = this.ideEl;
            //本地缓存
            if (window.localStorage) {
                var contentKey = this.getContentKey(_bussDialect);
                //本地是否存在
                //debugger
                var bussContent = localStorage.getItem(contentKey);
                if (null == bussContent) {
                    this.getIdeContentSection(_url, _callBackFun, _needSetValue);
                } else {
                    if (_needSetValue) {
                        ideEl.setValue(bussContent);
                    }

                    if (null != _callBackFun) {
                        _callBackFun(bussContent);
                    }
                }

            } else {
                console.log("--localStorage not supported by current browser --");
                return this.getIdeContentSection(_url, _callBackFun, _needSetValue);
            }

        },

        /**
         * 内容清楚，删除本地缓存及后台数据
         */
        deleteIdeContent: function (_url) {
            var _this = this;
            $.each(this.settings.firstLoadDB, function (_dbKey, _dbValue) {
                var contentKey = _this.getContentKey(_dbKey);
                //本地缓存
                if (window.localStorage) {

                    localStorage.removeItem(contentKey);
                    _this.deleteIdeContentSection(_url, _dbKey);

                } else {
                    console.log("--localStorage not supported by current browser --");
                    _this.deleteIdeContentSection(_url, _dbKey);
                }
            });

        },
        /**
         * 参数修改
         */
        resetParams: function (_params) {

            if (null == _params.bussDialect) {
                _params.bussDialect = this.settings.bussDialect;
            }
            this.settings = $.extend(this.settings, _params);

            //db参数修改前，关闭定时器 ，第一次访问时关闭
            if (typeof (_params.bussDialect) != 'undefined' && this.settings.firstLoadDB[_params.bussDialect]) {
                this.openTimer(this, false);

                if (!this.ideEl.options.readOnly) {
                    this.settings.firstLoadDB[this.settings.bussDialect] = false;
                    this.toContCompare(this.ideEl, this);
                }

            }
        }

    });


    if (typeof define === 'function' && define.amd) {
        define(function () {
            return ideContentUtils
        })
    } else if (typeof module === 'object' && module.exports) {
        module.exports = ideContentUtils
    } else {
        $.ideContentUtils = ideContentUtils
    }
})($)
