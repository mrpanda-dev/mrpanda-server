package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.DictionaryMapper;
import com.zynn.mrpanda.model.entity.Dictionary;
import com.zynn.mrpanda.model.vo.DictionaryOptionVO;
import com.zynn.mrpanda.service.DictionaryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author caibq
 * @date 2025/6/12
 * @description:
 */
@Service
public class DictionaryServiceImpl extends ServiceImpl<DictionaryMapper, Dictionary> implements DictionaryService {
    @Override
    public List<DictionaryOptionVO> getOptions(String dictType) {

        LambdaQueryWrapper<Dictionary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Dictionary::getDictType, dictType)
                .eq(Dictionary::getStatus, 1)
                .orderByAsc(Dictionary::getSortOrder, Dictionary::getId);

        List<Dictionary> dictionaries = this.list(queryWrapper);

        // 转换为DTO
        return dictionaries.stream()
                .map(dict -> new DictionaryOptionVO(
                        dict.getDictKey(),
                        dict.getDictValue(),
                        dict.getSortOrder()
                ))
                .collect(Collectors.toList());
    }
}
