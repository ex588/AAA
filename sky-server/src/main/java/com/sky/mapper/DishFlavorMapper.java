package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    /**
     * 批量插入口味数据
     * @param dishFlavors
     */

    /**
     * 批量插入口味数据
     * @param dishFlavors 口味列表
     */

    void insertBatch(List<DishFlavor> dishFlavors);

    /**
     * 根据菜品ID删除口味数据
     * @param dishId 菜品ID
     */
    void deleteByDishId(Long dishId);

    /**
     * 根据菜品ID查询口味数据
     * @param dishId 菜品ID
     * @return
     */
    List<DishFlavor> getByDishId(Long dishId);
}
