package com.zynn.mrpanda.common.result;


import com.zynn.mrpanda.common.enums.ResponseEnum;
import org.springframework.http.HttpStatus;

import javax.annotation.Nullable;

/**
 * @description: 统一响应类
 * @author:  dingpengkai
 * @date:  2024/5/29 10:59
 */
public class R<T> {

	/**
	 * 状态码
	 */
	private int code;
	/**
	 * 描述信息
	 */
	private String msg;
	/**
	 * 数据
	 */
	private T data;

	public R() {
	}

	public R(int code,String msg) {
		this.code = code;
		this.msg = msg;
	}

	public R(int code, String msg, T data) {
		this.code = code;
		this.msg = msg;
		this.data = data;
	}

	public static <T> R<T> ok(@Nullable T data) {
		R<T> r = new R<>();
		r.setMsg("成功");
		r.setCode(HttpStatus.OK.value());
		r.setData(data);
		return r;
	}


	public static <T> R<T> error(@Nullable T data) {
		R<T> r = new R<>();
		r.setCode(ResponseEnum.BUSINESS_FAIL.getCode());
		r.setMsg("失败");
		r.setData(null);
		return r;
	}


	public static R<Void> badRequestError(final String message) {
		R<Void> r = new R<>();
		r.setCode(ResponseEnum.ARGUMENT_NOT_VALID.getCode());
		r.setMsg(message);
		return r;
	}

	public static R<Void> internalError(final String message) {
		R<Void> r = new R<>();
		r.setCode(ResponseEnum.SYSTEM_INNER_ERR.getCode());
		r.setMsg(message);
		return r;
	}

	public static R<Void> fail(final int code, final String message) {
		R<Void> r = new R<>();
		r.setCode(code);
		r.setMsg(message);
		return r;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
