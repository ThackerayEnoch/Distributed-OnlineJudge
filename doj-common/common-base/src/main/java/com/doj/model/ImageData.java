package com.doj.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 可序列化的图片数据类
 * @author ThackerayEnoch
 * @since 2025/3/27 19:52
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImageData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private byte[] content;
    private String contentType;
}
