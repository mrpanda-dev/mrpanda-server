package com.zynn.mrpanda.common.enums;

import com.zynn.mrpanda.common.util.MessageUtil;

/**
 *  自定义响应
 */
public enum ResponseEnum {
	SUCCESS(200, "success","请求成功"),

	NO_LOGIN(40000, "no.login","未获取到token或token无效"),
	ARGUMENT_NOT_VALID(40001, "argument.not.valid","参数不合法"),
	NO_PERMISSION(40002, "no.permission","无操作权限"),
	TOKEN_KICKED_OUT(40003, "token.kicked.out", "您的账号在其他设备登录上线了"),

	//请输入正确的手机号或邮箱
	INVALID_PHONE_EMAIL(40004, "user.auth.invalid.phone.email", "请输入正确的手机号或邮箱"),
	//该手机号或邮箱已被注册，请使用其他账号
	ACCOUNT_ALREADY_EXISTS(4005, "user.auth.account.already.exists","该手机号或邮箱已被注册，请使用其他账号"),
	VERIFICATION_CODE_EXPIRED(4006,"user.auth.verification.code.expired","验证码超时，请重新获取验证码"),
	VERIFICATION_CODE_INCORRECT(4007, "user.auth.verification.code.incorrect", "验证码输入错误"),
	PASSWORD_INCORRECT(4008, "user.auth.password.incorrect", "密码输入错误"),
	PASSWORD_MISMATCH(4009, "user.auth.password.mismatch", "两次密码输入不一致"),
	VERIFICATION_CODE_REQUIRED(40011, "user.auth.verification.code.required", "请输入验证码"),
	//发送手机验证码失败，请检查手机号码是否正确
	PHONE_CAPTCHA_FAIL(40012, "user.auth.phone.captcha.fail", "发送失败，请检查手机号码是否正确"),
	//每个月只能修改一次用户名
	USERNAME_CHANGE_LIMIT(40013, "user.auth.username.change.limit", "每个月只能修改一次用户名"),


	BIZ_ERR(422, "biz.err","系统繁忙，请稍后重试"),
	SYSTEM_INNER_ERR(50000, "system.inner.err","系统开小差了"),
	VERIFY_CODE_FAIL(50002, "verify.code.fail","验证码错误或已失效"),
	NO_ROLE_PERMISSION(50004, "no.role.permission","无角色权限"),
	SIGN_ERROR(207, "sign.error","签名错误"),
	SIGN_OVERDUE(210, "sign.overdue","签名已过期"),
	LOCK_LIMIT(50005, "lock.limit","请求太频繁了，请稍后再试哦~~"),

	//图片审核失败
	IMAGE_AUDIT_FAIL(50006, "image.audit.fail","图片审核失败"),
	//业务失败
	BUSINESS_FAIL(50007, "business.fail","业务失败"),

	//积分不足
	INSUFFICIENT_POINTS(50008, "insufficient.points","积分不足"),
	//积分锁定失败
	LOCK_POINTS_FAIL(50009, "lock.points.fail","积分锁定失败"),
	//积分释放失败
	RELEASE_POINTS_FAIL(50010, "release.points.fail","积分释放失败"),

	//账户信息不存在
	ACCOUNT_NOT_EXIST(50011, "account.not.exist","账户信息不存在"),


	/**
	 * 游戏相关
	 */
	GAME_NOT_EXIST(50012, "game.not.exist","游戏不存在"),

	GAME_NOT_START(50013, "game.not.start","本场活动尚未开始"),

	GAME_END(50014, "game.end","本场活动已结束"),

	GAME_LOCKED_POSITION(50015, "game.locked.position","已锁定位置,不用重新锁定"),

	//游戏场次不存在
	GAME_SESSION_NOT_EXIST(50016, "game.session.not.exist","游戏场次不存在"),

	//用户未参与游戏
	USER_NOT_PARTICIPATE_GAME(50017, "user.not.participate.game","用户未参与游戏"),

	//您已被淘汰
	USER_ELIMINATED(50018, "user.eliminated","您已被淘汰"),

	//锁定区域不正确
	LOCK_AREA_NOT_CORRECT(50019, "lock.area.not.correct","锁定区域不正确"),

	//游戏已开始超过规定时间不可进入
	GAME_START_TIME_OVER(50020, "game.start.time.over","游戏已开始超过规定时间不可进入"),


	//参与任务失败
	PARTICIPATE_TASK_FAIL(50021, "participate.task.fail","参与任务失败"),

	//积分处理失败
	POINTS_PROCESS_FAIL(50022, "points.process.fail","积分处理失败"),

	//活动已结束
	ACTIVITY_END(50023, "activity.end","活动已结束"),

	/**
	 * 订单
	 */
	//订单已提交
	ORDER_ALREADY_SUBMIT(50100, "order.already.submit","订单已提交"),

	//订单提交失败
	ORDER_SUBMIT_FAIL(50101, "order.submit.fail","订单提交失败"),

	//商品已下架
	ORDER_PRODUCT_NOT_ON_SALE(50102, "order.product.not.on.sale","商品已下架，请重新选择"),

	/**
	 * 任务相关
	 */
	//您已经参与任务
	PARTICIPATE_TASK_ALREADY(50024, "participate.task.already","您已经参与过此任务"),
	//任务不存在
	TASK_NOT_EXIST(50025, "task.not.exist","任务不存在"),
	//任务已结束
	TASK_END(50026, "task.end","任务已结束"),
	//任务已开始
	TASK_START(50027, "task.start","任务已开始"),
	//任务已删除
	TASK_DELETED(50028, "task.deleted","任务已删除"),
	//参与人数已满
	TASK_PARTICIPANTS_FULL(50029, "task.participants.full","任务已满"),

	/**
	 * 商家相关
	 */
	//请填写商家信息
	MERCHANT_NOT_FILL_INFO(50030, "merchant.not.fill.info","请填写商家信息"),

	//维修完成
	REPAIR_COMPLETE(50031, "repair.complete","已全部维修完成"),




	//社区聊天—获取用户信息异常
	COMMTY_USER_INFO_ERROR(60001, "commty.user.info.error","社区聊天—获取用户信息异常"),
	// 用户不存在
	COMMTY_USER_NOT_EXIST(60002, "commty.user.not.exist","用户不存在"),
	//添加好友申请异常
	COMMTY_FRIEND_APPLY_ERROR(60003, "commty.friend.apply.error","发送失败"),
	//不能添加自己为好友
	COMMTY_NOT_SELF_ERROR(60004, "commty.not.self.error","不能添加自己为好友"),
	//已发送过好友申请等待验证
	COMMTY_NOT_REPEAT_SEND_ERROR(60005, "commty.not.repeat.send.error","不能重复申请"),
	//已发送过好友申请等待验证
	COMMTY_HAS_SEND_ERROR(60006, "commty.has.send.error","已發送過好友申請 等待驗證"),
	//已发送过好友申请等待验证
	COMMTY_HAS_FRIEND_APPLY_ERROR(60007, "commty.has.friend.apply.error","對方已發送好友申請 前往驗證"),
	//好友申请不存在
	COMMTY_NOT_EXSIST_FRIEND_APPLY_ERROR(60008,"commty.not.exsist.friend.apply.error", "好友申请不存在"),
	//不是好友关系
	COMMTY_NOT_FRIEND_ERROR(60009, "commty.not.friend.error","对方不是您的好友"),
	//建群失败
	COMMTY_CREATE_GROUP_ERROR(60010, "commty.create.group.error","建群失敗"),
	//建群失败
	COMMTY_CREATE_GROUP_LIMIT_ERROR(60011, "commty.create.group.limit.error","創建群數量已達上限"),
	//进群失败
	COMMTY_GROUP_LIMIT_ERROR(60012, "commty.group.limit.error","此群已達人數上限，去其他群組看看吧～"),
	//踢出後主動進入
	COMMTY_KICK_OUT_JOIN_GROUP_ERROR(60013, "commty.kick.out.join.group.error","您已被踢出該群，請讓群主邀請"),
	//踢出後主動進入
	COMMTY_OWNER_KICK_OUT_GROUP_ERROR(60014, "commty.owner.kick.out.group.error","您是群主不可退群"),
	//非群成员
	COMMTY_NOT_GROUP_MEMBER_ERROR(60015, "commty.not.group.member.error","您不是该群成员"),
	//群不存在
	COMMTY_GROUP_NOT_EXIST_ERROR(60016, "commty.group.not.exist.error","群不存在"),
	//您不是群主
	COMMTY_NOT_GROUP_OWNER_EDIT_NOTICE_ERROR(60017, "commty.not.group.owner.edit.notice.error","仅當前群聊僅群主可修改群公告"),
	//无群主权限
	COMMTY_NOT_GROUP_OWNER_POWER_ERROR(60018, "commty.not.group.owner.power.error","您不是群主，无权限解散群"),
	//无群主权限
	COMMTY_KICK_OUT_GROUP_MEMBERS_ERROR(60019, "commty.kick.out.group.members.error","您不是群主，无权限踢出群成员"),
	//此官方群不能退出
	COMMTY_NOT_QUIT_GROUP_ERROR(60020, "commty.not.quit.group.error","此官方群不能退出"),
	//删除好友失败
	COMMTY_DEL_FRIEND_ERROR(60021, "commty.del.friend.error","刪除好友失敗"),
	//您不是群主
	COMMTY_NOT_GROUP_OWNER_EDIT_NAME_ERROR(60022, "commty.not.group.owner.edit.name.error","當前群聊僅群主可修改群聊名稱"),
	// 用户已注销
	COMMTY_USER_LOGOFF(60023, "commty.user.logoff","该用户已注销"),


	;
	private int code;
	private String msgKey;
	private String message;

	ResponseEnum(int code, String msgKey, String message) {
		this.code = code;
		this.msgKey = msgKey;
		this.message = message;
	}

	public int getCode() {
		return code;
	}

	public String getMsgKey() {
		return msgKey;
	}

	public String getMessage() {
		return MessageUtil.getMessage(msgKey);
	}

	public String getMessage(Object... args) {
		return MessageUtil.getMessage(msgKey,args);
	}
}
