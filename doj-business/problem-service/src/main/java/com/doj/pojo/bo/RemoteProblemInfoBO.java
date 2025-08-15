package com.doj.pojo.bo;

import com.doj.constant.Constants;
import com.doj.constant.RemoteOJConstants;
import com.doj.domain.Labels;
import com.doj.domain.Problem;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/14 22:35
 */
@Data
@Accessors(chain = true)
public class RemoteProblemInfoBO {
    private Problem problem;
    private List<String> tagList;
    private List<String> langIdList;
    private RemoteOJConstants remoteOJ;
}
