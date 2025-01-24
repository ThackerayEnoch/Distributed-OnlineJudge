package com.doj.service.impl;

import com.doj.mapper.ContestMapper;
import com.doj.pojo.dto.HomeworkDTO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.service.HomeworkService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 作业服务实现类
 * @author ThackerayEnoch
 * @since 2025/1/24 20:03
 */
@Slf4j
@Service
@AllArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private ContestMapper contestMapper;
    /**
     * 获取所有作业
     * @param currentPage 当前页
     * @return 作业列表
     */
    @Override
    public List<HomeworksVO> getHomeworks(int currentPage) {
        List<HomeworkDTO> result = contestMapper.getHomeworks(currentPage,30);
        List<HomeworksVO> res = new ArrayList<>();
        for(HomeworkDTO homeworkDTO : result){
            HomeworksVO homeworksVO = new HomeworksVO();
            homeworksVO.setId(homeworkDTO.getId());
            homeworksVO.setUid(homeworkDTO.getUid());
            homeworksVO.setNickname(homeworkDTO.getNickname());
            homeworksVO.setDescription(homeworkDTO.getDescription());
            homeworksVO.setTitle(homeworkDTO.getTitle());
            homeworksVO.setStartTime(homeworkDTO.getStartTime());
            homeworksVO.setEndTime(homeworkDTO.getEndTime());
        }
        return res;
    }

    @Override
    @Cacheable(value = "getHomeworksCount")
    public Integer getHomeworksCount() {
        return contestMapper.getHomeworksCount();
    }

}
