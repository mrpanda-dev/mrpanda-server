package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.AppVersion;
import com.zynn.mrpanda.model.vo.AppVersionVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 移动端版本更新表 Mapper 接口
 *
 * @author caibaiqiang
 * @since 2025-02-11
 */
@Mapper
public interface AppVersionMapper extends BaseMapper<AppVersion> {


    List<AppVersionVO> selectLatestVersion();
}
