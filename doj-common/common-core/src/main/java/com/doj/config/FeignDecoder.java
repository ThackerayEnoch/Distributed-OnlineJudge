package com.doj.config;

import com.doj.enums.BaseEnum;
import com.doj.enums.BaseStatusEnum;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.model.ResultData;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.Decoder;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * FeignDecoder 去除ResultData封装，并复原APIException自动处理错误
 * @author ThackerayEnoch
 */
public class FeignDecoder implements Decoder {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Object decode(Response response, Type type) throws IOException {
        // 读取响应体
        ResultData<?> result = objectMapper.readValue(response.body().asInputStream(), ResultData.class);

        // 检查成功标志
        if (result.getStatus() != CommonStatusEnum.SUCCESS.getCode()) {
            // 非SUCCESS 表示原服务遇到错误以throw APIException方式结束的 这里继续抛出 保持业务写法统一
            // 根据业务状态码值获取枚举实例
            BaseStatusEnum status = BaseEnum.getInstance(BaseStatusEnum.class,String.valueOf(response.status()));
            throw new APIException(status, result.getMessage());
        }

        // 远程服务正常处理 检查无误返回数据
        return result.getData();
    }
}
