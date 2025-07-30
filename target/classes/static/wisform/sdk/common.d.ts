declare namespace sdk {
  interface AnyFunction {
    (...argv: any[]): void;
  }

  interface FunctionParams {
    value: any;
    event: any;
    rowIndex: number;
    record: any;
    [key: string]: any;
  }

  /**ws模块 */
  namespace websocket {
    /** websocket 通信数据格式，详见 http://190.160.10.50:20001/web/8/810 */
    interface UserWSRequestData {
      type: string;
      data: Record<string, any>;
    }

    interface WisWebsocketCallback {
      (data: UserWSRequestData): void;
    }

    /** 业务 websocket */
    interface McWebsocket {
      send: (params: UserWSRequestData) => any;
      addMessageListener: (
        callback?: WisWebsocketCallback,
        config?: {
          targetScope: 'plf' | 'ext';
          targetType?: string;
        },
      ) => any;
      getSocketState: () => any;
    }

    /** IoT websocket */
    type McIoTWebsocket = Omit<McWebsocket, 'send'>;
  }

  /**应用信息 */
  interface AppInfo {
    adminCode: string;
    adminServerUrl: string;
    appBrowserUrl: string;
    appCode: string;
    appId: string;
    appMainBrowserUrl: string;
    appServerUrl: string;
    appStoragePrefix: string;
    gatewayUrl: string;
  }

  /**应用模块 */
  interface ModulesModel {
    code: string; // 模块编码
    description: string; // 模块描述
    id: string; // 模块ID
    name: string; // 模块名称
    moduleCode: string; // 模块Code
    [key: string]: any;
  }

  /**主题 */
  type ThemeProps = {
    id: string;
    themeName: string;
    themeColor: string;
    isSystem?: string;
    isDefault?: string;
    isEnable?: string;
    [key: string]: any;
  };

  /**登录信息 */
  interface LoginInfo {
    dataAuthId: string; //组织机构id
    dataAuthName: string; //组织名称
    deptId: string; //部门id
    deptName: string; //部门名称
    locale: string; //语法
    /** 登录类型，0表示操作员，1表示开发者 */
    loginType: '0' | '1';
    userId: string; //用户id
    userLoginName: string; //用户名称
    userName: string; //用户昵称

    //原来useAuthInfo中的currentUser合并过来的字段
    email: string; //邮箱
    token: string;
    createTime: string;
    headPortrait: string;
    themeInfo: ThemeProps;
    mainDataAuthId: string;
    mainDataAuthName: string;
    mainDeptId: string;
    mainDeptName: string;
    envInfo?: {
      limitProdTest: string;
      envType: 'prod' | 'test' | 'dev' | '' | undefined;
    };

    //以下是为兼容二开代码中使用到原来useAuthInfo中的currentUser
    /**
     * @deprecated 等同于userId, 推荐使用userId
     */
    id: string;
    /**
     * @deprecated 等同于userName，推荐使用userName
     */
    nickname: string;
    /**
     * @deprecated 等同于userLoginName，推荐使用userLoginName
     */
    loginName: string;
    [key: string]: any;
  }

  type LanguageType = 'zh_CN' | 'en_US' | 'zh_TW';

  /**数据字典 */
  interface Dict {
    classCodeId: string;
    className: string;
    code: string;
    createTime: string;
    createUser: string;
    dataAuth: string;
    deptId: string;
    dictId: string;
    dictVals: Array<{
      code: string;
      createTime: string;
      createUser: string;
      dataAuth: string;
      deptId: string;
      dictCode: string;
      dictId: string;
      dictValId: string;
      dispIndx: number;
      editTime: string;
      editUser: string;
      isDel: string;
      isDisp: string;
      isEdit: string;
      isSelc: string;
      value: string;
      [key: string]: any;
    }>;
    editTime: string;
    editUser: string;
    moduleCode: string;
    moduleId: string;
    noTranslation: string;
    remark: string;
    scope: string;
    value: string;
    [key: string]: any;
  }

  /**组织机构 */
  interface Auth {
    autoUpdateOrder: string;
    createTime: string;
    createUser: string;
    dataAuth: string;
    dataAuthName: string;
    depSn: string;
    deptId: string;
    editTime: string;
    editUser: string;
    id: string;
    isAuth: string;
    name: string;
    numericalOrder: string;
    regionFormatId: string;
    roleId: string;
    timezoneId: string;
    upId: string;
    [key: string]: any;
  }

  /**语种列表 */
  interface LanguageListItem {
    languageKey: string;
    languageName: string;
    local: LanguageType;
    [key: string]: any;
  }

  /**角色信息 */
  interface Role {
    createTime: string;
    createUser: string;
    dataAuth: string;
    dataAuthIds: any;
    dataAuthName: string;
    dataRange: string;
    depSn: string;
    deptId: string;
    editTime: string;
    editUser: string;
    funcCanGrant: string;
    hasDataAuth: string;
    hasPermission: any;
    id: string;
    isMainRole: any;
    isSystem: string;
    manageUser: string;
    name: string;
    onlyAdminApp: string;
    remark: string;
    roleType: string;
    threeMemberRole: string;
    useCase: any;
    [key: string]: any;
  }

  namespace page {
    type OpenPagePayload = {
      record: any; // 记录数据
      reloadRecord: boolean; // 重新加载记录
      objectName: string;
    };

    type OpenPageSettings = {
      width?: string | number;
      height?: string | number;
    };

    type OpenPageParams = {
      pageId?: string;
      pageCode?: string;
      pageTitle?: string;
      upFuncPermissionCode?: string;
      openMode?: 'drawer' | 'modal';
      operationType?: 'create' | 'update' | 'view' | 'copy';
      payload?: OpenPagePayload;
      settings?: OpenPageSettings;
      customPageParams?: any;
      showWorkflow?: boolean;
      workflowBusinessId?: string; // 流程业务id，如果传入，会带到后端接口，去掉数据行权限
      [key: string]: any;
    };

    /**打开页面 */
    type openPage = (argv: OpenPageParams) => {
      close: () => void;
      [key: string]: any;
    };
  }

  namespace nav {
    interface addNavTab {
      targetMenuKey: string;
      tabTitle?: string;
      tabTagkey?: string;
      pageParams?: Record<string, any>;
      customPageParams?: Record<string, any>;
    }
    interface NavTabItem {
      funcCode: string;
      openType: string;
      pageType: string;
      path: string;
      schemaPath: string;
      tabTagkey: string;
      tabTitle: string;
      selectKeys: string[];
      schema: any;
      originData: Partial<NavTabItem>;
      meta: {
        appId: string;
        origin: string;
      };
    }
  }
}
