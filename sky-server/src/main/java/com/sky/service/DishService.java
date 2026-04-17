package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import java.util.List;

/**
 * 菜品业务层接口
 * 定义菜品相关的所有业务方法
 */
public interface DishService {

    /**
     * 新增菜品（包含口味信息）
     * @param dishDTO 菜品和口味数据
     */
    void saveWithFlavor(DishDTO dishDTO);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO 查询条件
     * @return 分页结果
     */
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 批量删除菜品
     * @param ids 菜品id集合
     */
    void deleteBatch(List<Long> ids);

    /**
     * 修改菜品（包含口味）
     * @param dishDTO 菜品和口味数据
     */
    void updateWithFlavor(DishDTO dishDTO);

    /**
     * 根据ID查询菜品详情（包含口味信息）
     * @param id 菜品id
     * @return 菜品VO对象（含口味）
     */

    DishVO getByIdWithFlavor(Long id);
}