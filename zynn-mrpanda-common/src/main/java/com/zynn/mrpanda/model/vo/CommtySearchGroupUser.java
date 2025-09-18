package com.zynn.mrpanda.model.vo;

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
public class CommtySearchGroupUser {

    private Long groupId;
    private String groupName;
    private Integer groupType;
    private String fileUrl;
    private String containUser;

}