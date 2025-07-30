declare namespace sdk {
  interface IRequestOption {
    /**
     * 可选属性，请求的query参数,参数会被附加到URL上
     */
    params?: any;
    /**
     * 可选属性，请求的payload对象
     */
    data?: any;
    /**
     * 可选属性，请求头扩展
     */
    headers?: any;
  }

  interface IRequestDataOption {
    areaCode: string;
    pageCode: string;
    funcPermissionCode?: string;
  }
  interface IRequest {
    get(path: string, options?: IRequestOption);

    post(path: string, options?: IRequestOption);

    put(path: string, options?: IRequestOption);

    patch(path: string, options?: IRequestOption);

    delete(path: string, options?: IRequestOption);

    getListData(data: any, options: IRequestDataOption): Promise<unknown>;

    getData(data: any, options: IRequestDataOption);

    postData(data: any, options: IRequestDataOption);

    putData(data: any, options: IRequestDataOption);

    patchData(data: any, options: IRequestDataOption);

    deleteData(data: any, options: IRequestDataOption);
  }
}
