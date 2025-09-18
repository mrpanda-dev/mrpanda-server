package com.zynn.mrpanda.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import javax.mail.internet.MimeMessage;
import java.util.Collection;

/**
 * @author dingpengkai
 * @date 2024-06-05
 */
@Slf4j
@Component
public class MailManager {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String from;

    public String sendHtml(Collection<String> tos, String subject, String content) {
        try {
            //创建一个MINE消息
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper minehelper = new MimeMessageHelper(message, true, "UTF-8");
            //谁发
            minehelper.setFrom(from);
            //谁要接收
            minehelper.setTo(tos.toArray(new String[tos.size()]));
            //邮件主题
            minehelper.setSubject(subject);
            //邮件内容   true 表示带有附件或html
            minehelper.setText(content, true);
            javaMailSender.send(message);
            return "发送成功";
        } catch (Exception e) {
            log.error("邮件发送失败", e);
            return "邮件发送失败";
        }
    }

}
