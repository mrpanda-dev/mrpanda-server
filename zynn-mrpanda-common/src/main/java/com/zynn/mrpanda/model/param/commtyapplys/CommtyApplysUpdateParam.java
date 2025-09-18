package com.zynn.mrpanda.model.param.commtyapplys;

import cn.hutool.core.util.ObjectUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyApplysUpdateParam {

    /**
     * 目标人ID
     */
    @NotNull(message = "{param.commty.friend.id}")
    private Long targetId;


    /**
     * 申请状态：0-未通过、1-已添加、2-可查看、3-等待验证
     */
//    @NotNull(message = "申请状态不能为空")
    private Integer status;

    /**
     * 昵称
     */
    @Size(max = 12, message = "{param.commty.apply.nicName.size}")
    private String nickName;

    public String getNickName() {
        if (ObjectUtil.isNotNull(nickName)) {
            String newNickName = nickName.trim();
            if (ObjectUtil.isEmpty(newNickName)) {
                return null;
            }
        }
        return nickName;
    }
}
