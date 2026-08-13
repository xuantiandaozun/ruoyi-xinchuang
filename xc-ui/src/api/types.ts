/** 与后端 AjaxResult 对齐：code / msg / data */
export interface AjaxResult<T = unknown> {
  code: number;
  msg: string;
  data: T;
}

export interface PageQuery {
  pageNum: number;
  pageSize: number;
}

export interface LoginBody {
  username: string;
  password: string;
}
