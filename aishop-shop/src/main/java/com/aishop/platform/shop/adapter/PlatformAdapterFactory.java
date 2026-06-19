package com.aishop.platform.shop.adapter;

import com.aishop.platform.shop.enums.PlatformType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 平台适配器工厂
 * 管理所有平台适配器，根据平台类型获取对应的适配器
 */
@Slf4j
@Component
public class PlatformAdapterFactory {

    /** 适配器映射表 */
    private final Map<PlatformType, PlatformAdapter> adapterMap = new HashMap<>();

    /**
     * 构造注入所有适配器
     */
    public PlatformAdapterFactory(List<PlatformAdapter> adapters) {
        for (PlatformAdapter adapter : adapters) {
            adapterMap.put(adapter.getPlatformType(), adapter);
            log.info("注册平台适配器: platform={}", adapter.getPlatformType());
        }
        log.info("平台适配器初始化完成，共注册 {} 个适配器", adapterMap.size());
    }

    /**
     * 根据平台类型获取适配器
     *
     * @param platformType 平台类型
     * @return 平台适配器
     */
    public PlatformAdapter getAdapter(PlatformType platformType) {
        PlatformAdapter adapter = adapterMap.get(platformType);
        if (adapter == null) {
            throw new IllegalArgumentException("不支持的平台类型: " + platformType);
        }
        return adapter;
    }

    /**
     * 根据平台类型code获取适配器
     *
     * @param platformTypeCode 平台类型code
     * @return 平台适配器
     */
    public PlatformAdapter getAdapter(int platformTypeCode) {
        PlatformType platformType = PlatformType.getByCode(platformTypeCode);
        return getAdapter(platformType);
    }

    /**
     * 获取所有已注册的平台类型
     *
     * @return 平台类型列表
     */
    public List<PlatformType> getSupportedPlatforms() {
        return List.copyOf(adapterMap.keySet());
    }

    /**
     * 检查是否支持指定平台
     *
     * @param platformType 平台类型
     * @return 是否支持
     */
    public boolean isSupported(PlatformType platformType) {
        return adapterMap.containsKey(platformType);
    }
}
