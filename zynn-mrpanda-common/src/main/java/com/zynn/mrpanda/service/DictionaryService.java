package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.Dictionary;
import com.zynn.mrpanda.model.vo.DictionaryOptionVO;

import java.util.List;


/**
 * @author caibq
 * @date 2025/6/12
 * @description:
 */
public interface DictionaryService extends IService<Dictionary> {

    List<DictionaryOptionVO> getOptions(String dictType);
}
