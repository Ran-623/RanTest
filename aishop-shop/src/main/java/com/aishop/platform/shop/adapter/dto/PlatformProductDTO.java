package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

import java.util.List;

/**
 * 平台商品DTO
 */
@Data
public class PlatformProductDTO implements PlatformAdapter.PlatformProduct {

    /** 商品名称 */
    private String name;

    /** 平台类目ID */
    private String categoryId;

    /** 主图URL */
    private String mainImage;

    /** 图片列表 */
    private List<String> images;

    /** 商品描述 */
    private String description;

    /** SKU列表 */
    private List<PlatformSkuDTO> skus;

    public PlatformProductDTO() {}

    @Override
    @SuppressWarnings("unchecked")
    public List<PlatformAdapter.PlatformSku> getSkus() {
        return (List<PlatformAdapter.PlatformSku>) (List<?>) skus;
    }
}
