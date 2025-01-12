package com.doj.model;

import com.doj.enums.BaseStatusEnum;
import com.doj.enums.impl.CommonStatusEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回格式
 *
 * @author ThackerayEnoch
 */
@Data
public class ResultData<T> implements Serializable {
    /**
     * 结果状态, 具体状态码参见ResultData.java
     */
    private int status;
    private String message;
    private T data;
    private long timestamp;

    public ResultData() {
        this.timestamp = System.currentTimeMillis();
    }

    public ResultData(BaseStatusEnum status, T data) {
        this.status = status.getCode();
        this.message = status.getName();
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public ResultData(BaseStatusEnum status, String message) {
        this.status = status.getCode();
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public ResultData(BaseStatusEnum status, String message, T data) {
        this.status = status.getCode();
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> ResultData<T> fail(int code, String message) {
        return fail(code, message, null);
    }

    // 请求失败 HTTP状态码使用400 需要指定业务状态码(数字)和消息
    public static <T> ResultData<T> fail(int code, String message, T data) {
        ResultData<T> resultData = new ResultData<>();
        resultData.setStatus(code);
        resultData.setMessage(message);
        resultData.setData(data);
        return resultData;
    }

    // 200 OK - [GET]：服务器成功返回用户请求的数据。
    public static <T> ResultData<T> ok(T data) {
        return new ResultData<>(CommonStatusEnum.SUCCESS, data);
    }

    // 201 CREATED - [POST/PUT/PATCH]：用户新建或修改数据成功。
    public static <T> ResultData<T> created(T data) {
        return new ResultData<>(CommonStatusEnum.SUCCESS, data);
    }

    // 202 Accepted - [*]：表示一个请求已经进入后台排队（异步任务）
    public static <T> ResultData<T> accepted(T data) {
        return new ResultData<>(CommonStatusEnum.SUCCESS, data);
    }

    // 204 NO CONTENT - [DELETE]：用户删除数据成功。
    public static <T> ResultData<T> noContent(T data) {
        return new ResultData<>(CommonStatusEnum.SUCCESS, data);
    }

    // 400 INVALID REQUEST - [POST/PUT/PATCH]：用户发出的请求有错误，服务器没有进行新建或修改数据的操作。
    public static <T> ResultData<T> badRequest(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 401 Unauthorized - [*]：表示用户没有权限（令牌、用户名、密码错误）。
    public static <T> ResultData<T> unauthorized(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 403 Forbidden - [*] 表示用户得到授权（与401错误相对），但是访问是被禁止的。
    public static <T> ResultData<T> forbidden(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 404 NOT FOUND - [*]：用户发出的请求针对的是不存在的记录，服务器没有进行操作，该操作是幂等的。
    public static <T> ResultData<T> notFound(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 406 Not Acceptable - [GET]：用户请求的格式不可得（比如用户请求JSON格式，但是只有XML格式）。
    public static <T> ResultData<T> notAcceptable(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 410 Gone -[GET]：用户请求的资源被永久删除，且不会再得到的。
    public static <T> ResultData<T> gone(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 422 Unprocessable entity - [POST/PUT/PATCH] 当创建一个对象时，发生一个验证错误。
    public static <T> ResultData<T> unprocesableEntity(BaseStatusEnum status, T data) {
        return new ResultData<>(status, data);
    }

    // 500 INTERNAL SERVER ERROR - [*]：服务器发生错误，用户将无法判断发出的请求是否成功。
    public static <T> ResultData<T> internalServerError(T data) {
        return new ResultData<>(CommonStatusEnum.INTERNAL_SERVER_ERROR, data);
    }
}
