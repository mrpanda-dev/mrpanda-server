package com.zynn.mrpanda.model.dto;

import com.zynn.mrpanda.model.dto.activity.ActivitySessionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SessionsByDateDTO {

    /**
     * 日期标识，如：2月10日
     */
    private String time;

    /**
     * 该日期下的场次详情列表
     */
    private List<ActivitySessionDTO> detail;

}
