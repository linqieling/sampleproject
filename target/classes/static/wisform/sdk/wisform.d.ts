declare namespace wisform {
  /**
   * @description 获取表单字段
   */
  function $(argv: string | { path: string }): sdk.FieldNode;

  /**
   * @description 新增标签页
   */
  function addNavTab(config: sdk.nav.addNavTab): void;

  /**
   * @description 关闭标签页
   */
  function closeTab(tabTagKey: string): void;

  /**
   * @description 获取当前标签页信息
   */
  function getCurActiveNavTab(): Partial<sdk.nav.NavTabItem>;

  /**
   * @description 关闭当前标签页
   */
  function closeCurActiveTab(): void;
  /**
   * @description 清除定时调度任务
   */
  function clearInterval(...argv: Parameters<WindowOrWorkerGlobalScope['clearInterval']>): void;

  /**
   * @description 清除定时调度任务
   */
  function clearTimeout(...argv: Parameters<WindowOrWorkerGlobalScope['clearTimeout']>): void;

  /**
   * @description 复制功能
   */
  function copy(data: string, callback?: () => void): Promise<void>;

  /**
   * @description 下载文件
   */
  function downloadFile(url: string, filename: string): void;

  /**
   * @description 获取应用信息
   */
  const getAppInfo: (id?: string) => Promise<sdk.AppInfo>;

  /**
   * @description 获取组织机构列表
   */
  const getAuthList: () => sdk.Auth[];

  /**
   * @description 获取图表字段
   */
  const getChart: (documentElementId: string) => echarts.ECharts;

  /**
   * @description 获取图表
   */
  const getCharts: (fullPath: string) => echarts.ECharts[];

  /**
   * @description 获取当前表单的值
   */
  const getCurrentFormWrapValues: () => Record<string, any>;

  /**
   * @description 获取自定义页面参数
   */
  const getCustomPageParams: (key?: string) => any;

  /**
   * @description 获取登录用户组织结构
   */
  const getDataAuth: () => sdk.Auth;

  /**
   * @description 获取数据字典值
   */
  const getDict: (dictCode: string) => sdk.Dict;

  /**
   * @description 获取数据字典列表
   */
  const getDictList: () => sdk.Dict[];

  /**
   * @description 获取全局变量
   */
  const getGlobalData: (key: string) => any;

  /**
   * @description 获取websocket连接实例
   */
  const getWebsocket: () => sdk.websocket.McWebsocket;

  /**
   * @description 获取 IoT websocket 连接实例
   */
  const getIoTWebsocket: () => sdk.websocket.McIoTWebsocket;

  /**
   * @description 获取语言翻译
   */
  const getLang: (key: string, option?: { scope?: string; moduleCode?: string }) => string;

  /**
   * @description 获取语种列表 推荐使用getLanguages
   */
  const getLangList: () => sdk.LanguageListItem[];

  /**
   * @description 获取多语言资源
   */
  const getLangResources: () => any;

  /**
   * @description 获取语种列表
   */
  const getLanguages: () => sdk.LanguageListItem[];

  /**
   * @description 获取登录用户信息
   */
  const getLoginInfo: () => sdk.LoginInfo;

  /**
   * @description 获取应用模块数据
   */
  const getModule: (id: string) => sdk.ModulesModel;

  /**
   * @description 获取应用模块列表
   */
  const getModules: () => sdk.ModulesModel[];

  /**
   * @description 获取应用模块列表  推荐使用getModules
   */
  const getModuleList: () => sdk.ModulesModel[];

  /**
   * @description 获取页面实例id
   */
  const getPageInstanceId: () => string;

  /**
   * @description 获取页面系统参数
   */
  const getPageParams: () => any;

  /**
   * @description 获取页面的占位参数
   */
  const getPagePlaceholderParameters: sdk.Api['getPagePlaceholderParameters'];

  /**
   * @description 获取控件的占位参数
   */
  const getPlaceholderParameters: sdk.Api['getPlaceholderParameters'];

  /**
   * @description 获取请求对象
   */
  const getRequest: () => sdk.IRequest;

  /**
   * @description 获取主题色信息
   */
  const getThemeInfo: () => {
    themeName: string;
    themeColor: string;
    themeHoverColor: string;
  };

  /**
   * @description 获取当前登录用户的角色列表
   */
  const getUserRoleList: (type?: string) => sdk.Role[];

  /**
   * @description 获取 x6 组件注册器
   */
  const getX6FlowRegister: () => Promise<any>;

  //   const globalFunctions: Record<string, (e?: unknown) => unknown>;

  /**
   * @description 导入脚本
   */
  const importScript: (src: string, onLoadCallback?: (ev?: any) => void, onErrorCallback?: (ev?: any) => void) => any;

  /**
   * @description 导入样式
   */
  const importStyle: (src: string, onLoadCallback?: (ev?: any) => void, onErrorCallback?: (ev?: any) => void) => any;

  /**
   * @description 设置加载器
   */
  const loading: {
    visible: boolean;
    open: (config: { tip: string }) => void;
    close: () => void;
  };

  /**
   * @description 消息提示框
   */
  const message: {
    destroy: sdk.AnyFunction;
    error: sdk.AnyFunction;
    info: sdk.AnyFunction;
    loading: sdk.AnyFunction;
    open: sdk.AnyFunction;
    success: sdk.AnyFunction;
    warn: sdk.AnyFunction;
    warning: sdk.AnyFunction;
  };

  /**
   * @description 弹窗提示框
   */
  const modal: {
    confirm: sdk.AnyFunction;
    destroyAll: sdk.AnyFunction;
    error: sdk.AnyFunction;
    info: sdk.AnyFunction;
    success: sdk.AnyFunction;
    warn: sdk.AnyFunction;
    warning: sdk.AnyFunction;
  };

  /**
   * @description 打开页面
   */
  const openPage: sdk.page.openPage;

  /**
   * @description 设置全局变量
   */
  function setGlobalData(key: string, data: any): void;

  /**
   * @description 设置定时调度任务
   */
  function setInterval(...argv: Parameters<WindowOrWorkerGlobalScope['setInterval']>): number;

  /**
   * @description 设置页面的占位参数
   */
  const setPagePlaceholderParameters: sdk.Api['setPagePlaceholderParameters'];

  /**
   * @description 设置控件的占位参数
   */
  const setPlaceholderParameters: sdk.Api['setPlaceholderParameters'];

  /**
   * @description 设置定时调度任务
   */
  function setTimeout(...argv: Parameters<WindowOrWorkerGlobalScope['setTimeout']>): number;

  /**
   * @description 工具
   */
  const utils: {
    common: {
      base64: {
        decode: sdk.AnyFunction;
        encode: sdk.AnyFunction;
      };
      getSourceFullUrl: (rawUrl: string) => string;
      md5: sdk.AnyFunction;
    };
    dateTime: any;
    number: any;
    currency: any;
    time: any;
  };
}
