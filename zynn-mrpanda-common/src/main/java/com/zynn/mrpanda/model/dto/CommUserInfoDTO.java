package com.zynn.mrpanda.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @Description:
 * @Author: XingWeiLei
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommUserInfoDTO {

    private Long userId;
    private Long accountId;
    private String phone;
    private String email;
    private String nickName;
    private String fileUrl;
    private Long targetId;
}
