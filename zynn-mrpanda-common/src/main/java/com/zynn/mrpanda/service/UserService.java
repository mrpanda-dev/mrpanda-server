package com.zynn.mrpanda.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.model.dto.CheckAccountResult;
import com.zynn.mrpanda.model.dto.LoginDTO;
import com.zynn.mrpanda.model.dto.UserCommonDTO;
import com.zynn.mrpanda.model.dto.UserDTO;
import com.zynn.mrpanda.model.entity.User;
import com.zynn.mrpanda.model.param.user.*;

import java.util.Collection;
import java.util.List;

/**
 * 人员表 服务类
 *
 * @author dingpengkai
 * @since 2024-05-31
 */
public interface UserService extends IService<User> {

    User register(RegisterParam param);

    LoginDTO login(LoginParam param);

    String emailConfirm(String dateStr, String code);

    default String encryptPassword(String password) {
        return DigestUtil.md5Hex(IConsts.PASS_SALT + password + IConsts.PASS_SALT);
    }

    LoginDTO phoneLogin(PhoneLoginParam param);

    List<User> retrievePass(RetrievePassParam param);

    String fetchCaptcha(String phone, String email, int type);

    String resetPass(ResetPassParam param);

    /**
     * 获取用户信息
     *
     * @param userId
     * @return
     */
    UserDTO getUser(Long userId);

    /**
     * 获取当前登录用户信息
     * @return
     */
    UserDTO currentUser();

    /**
     * 获取当前登录用户id
     * @return
     */
    Long currentUserId();

    Boolean addUser(UserAddParam param);

    Boolean updateUser(UserUpdateParam param);

    /**
     * 获取用户常用信息
     *
     * @param id
     * @return
     */
    UserCommonDTO getCommonUser(Long id);

    /**
     * 批量获取用户常用信息
     * @param ids
     * @return
     */
    List<UserCommonDTO> getCommonUserList(Collection<Long> ids);

    Boolean modifyPass(ModifyPassParam param);

    LoginDTO packLoginDTO(User user);


    User phoneRegister(PhoneRegisterParam param);

    LoginDTO phoneLoginByPwd(PhoneLoginByPwdParam param);

    CheckAccountResult checkAccount(CheckAccountParam param);
}
