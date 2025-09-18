package com.zynn.mrpanda.common.consts;


import cn.hutool.core.util.ObjectUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 展览多语言常量类
 * 存储展览的名称和地址的多语言信息
 */
public class ExhibitionMultilingualConsts {

    /**
     * 多语言展览数据
     * 结构：语言代码 -> 展览ID -> 字段名 -> 内容
     */
    private static final Map<String, Map<String, Map<String, String>>> EXHIBITION_MAP = new HashMap<>();

    static {
        initializeExhibitionData();
    }

    /**
     * 初始化展览数据
     */
    private static void initializeExhibitionData() {
        // 中文简体
        Map<String, Map<String, String>> zhCN = new HashMap<>();

        // 展览1 - 《敦煌有礼》沉浸式互动展览
        Map<String, String> exhibition1_zhCN = new HashMap<>();
        exhibition1_zhCN.put("name", "《敦煌有礼》沉浸式互动展览");
        exhibition1_zhCN.put("address", "数码港商场3楼311号");
        zhCN.put("1", exhibition1_zhCN);

        // 展览2 - EvaSpeak AI
        Map<String, String> exhibition2_zhCN = new HashMap<>();
        exhibition2_zhCN.put("name", "EvaSpeak AI");
        exhibition2_zhCN.put("address", "数码港3座3楼数码科技体验馆");
        zhCN.put("2", exhibition2_zhCN);

        // 展览3 - Apeiron
        Map<String, String> exhibition3_zhCN = new HashMap<>();
        exhibition3_zhCN.put("name", "Apeiron");
        exhibition3_zhCN.put("address", "数码港3座3楼C区");
        zhCN.put("3", exhibition3_zhCN);

        // 展览4 - HKGAI-港乐通
        Map<String, String> exhibition4_zhCN = new HashMap<>();
        exhibition4_zhCN.put("name", "HKGAI-港乐通");
        exhibition4_zhCN.put("address", "数码港3座3楼E区");
        zhCN.put("4", exhibition4_zhCN);

        // 展览5 - 《永恒圣母院》VR之旅
        Map<String, String> exhibition5_zhCN = new HashMap<>();
        exhibition5_zhCN.put("name", "《永恒圣母院》VR之旅");
        exhibition5_zhCN.put("address", "数码港3座3楼园景廊");
        zhCN.put("5", exhibition5_zhCN);

        EXHIBITION_MAP.put("zh_CN", zhCN);

        // 繁体中文
        Map<String, Map<String, String>> zhTW = new HashMap<>();

        // 展览1
        Map<String, String> exhibition1_zhTW = new HashMap<>();
        exhibition1_zhTW.put("name", "《敦煌有禮》沉浸式互動展覽");
        exhibition1_zhTW.put("address", "數碼港商場 3 樓 311 號");
        zhTW.put("1", exhibition1_zhTW);

        // 展览2
        Map<String, String> exhibition2_zhTW = new HashMap<>();
        exhibition2_zhTW.put("name", "EvaSpeak AI");
        exhibition2_zhTW.put("address", "數碼港3座3樓數碼科技體驗館");
        zhTW.put("2", exhibition2_zhTW);

        // 展览3
        Map<String, String> exhibition3_zhTW = new HashMap<>();
        exhibition3_zhTW.put("name", "Apeiron");
        exhibition3_zhTW.put("address", "數碼港3座3樓C區");
        zhTW.put("3", exhibition3_zhTW);

        // 展览4
        Map<String, String> exhibition4_zhTW = new HashMap<>();
        exhibition4_zhTW.put("name", "HKGAI-港樂通");
        exhibition4_zhTW.put("address", "數碼港3座3樓E區");
        zhTW.put("4", exhibition4_zhTW);

        // 展览5
        Map<String, String> exhibition5_zhTW = new HashMap<>();
        exhibition5_zhTW.put("name", "《永恆聖母院》VR之旅");
        exhibition5_zhTW.put("address", "數碼港3座3樓園景廊");
        zhTW.put("5", exhibition5_zhTW);

        EXHIBITION_MAP.put("zh_TW", zhTW);

        // 英文
        Map<String, Map<String, String>> enUS = new HashMap<>();

        // 展览1
        Map<String, String> exhibition1_enUS = new HashMap<>();
        exhibition1_enUS.put("name", "AI Gifts from Dunhuang");
        exhibition1_enUS.put("address", "Shop 311, 3/F, Arcade, Cyberport");
        enUS.put("1", exhibition1_enUS);

        // 展览2
        Map<String, String> exhibition2_enUS = new HashMap<>();
        exhibition2_enUS.put("name", "EvaSpeak AI");
        exhibition2_enUS.put("address", "Digital Tech Centre, L3, Cyberport 3");
        enUS.put("2", exhibition2_enUS);

        // 展览3
        Map<String, String> exhibition3_enUS = new HashMap<>();
        exhibition3_enUS.put("name", "Apeiron");
        exhibition3_enUS.put("address", "Core C, L3, Cyberport 3");
        enUS.put("3", exhibition3_enUS);

        // 展览4
        Map<String, String> exhibition4_enUS = new HashMap<>();
        exhibition4_enUS.put("name", "HKGAI: Hum2Song");
        exhibition4_enUS.put("address", "Core E, L3, Cyberport 3");
        enUS.put("4", exhibition4_enUS);

        // 展览5
        Map<String, String> exhibition5_enUS = new HashMap<>();
        exhibition5_enUS.put("name", "Eternal Notre-Dame VR Experience");
        exhibition5_enUS.put("address", "Green Concourse, L3, Cyberport 3");
        enUS.put("5", exhibition5_enUS);

        EXHIBITION_MAP.put("en_US", enUS);
    }

    /**
     * 获取指定语言和展览ID的名称
     *
     * @param languageCode 语言代码（zh_CN、zh_TW、en_US）
     * @param exhibitionId 展览ID（1-5）
     * @return 展览名称
     */
    public static String getExhibitionName(String languageCode, String exhibitionId) {
        try {
            return EXHIBITION_MAP.get(languageCode)
                    .get(exhibitionId)
                    .get("name");
        } catch (Exception e) {
            // 如果获取失败，返回默认值或null
            return null;
        }
    }

    /**
     * 获取指定语言和展览ID的地址
     *
     * @param languageCode 语言代码（zh_CN、zh_TW、en_US）
     * @param exhibitionId 展览ID（1-5）
     * @return 展览地址
     */
    public static String getExhibitionAddress(String languageCode, String exhibitionId) {
        try {
            return EXHIBITION_MAP.get(languageCode)
                    .get(exhibitionId)
                    .get("address");
        } catch (Exception e) {
            // 如果获取失败，返回默认值或null
            return null;
        }
    }

    public static void main(String[] args) {
        System.out.println(ExhibitionMultilingualConsts.getExhibitionName("zh_TW", String.valueOf(1)));
        System.out.println(ExhibitionMultilingualConsts.getExhibitionAddress("zh_TW", String.valueOf(1)));
        System.out.println(ExhibitionMultilingualConsts.getExhibitionName("en_US", String.valueOf(1)));
        System.out.println(ExhibitionMultilingualConsts.getExhibitionAddress("en_US", String.valueOf(1)));
    }





}