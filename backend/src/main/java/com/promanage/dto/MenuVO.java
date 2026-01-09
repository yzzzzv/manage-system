package com.promanage.dto;

import lombok.Data;

import java.util.List;

/**
 * 菜单VO
 */
@Data
public class MenuVO {

    /**
     * 菜单ID
     */
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 权限编码
     */
    private String permissionCode;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 子菜单
     */
    private List<MenuVO> children;
}
