package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 菜品数据访问层
 * 负责菜品表的数据库操作
 */
@Mapper
public interface DishMapper {

    /**
     * 根据分类ID统计菜品数量
     * @param categoryId 分类ID
     * @return 数量
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 新增菜品
     * @param dish 菜品实体
     */
    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO 查询条件
     * @return VO列表
     */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据ID查询菜品
     * @param id 菜品ID
     * @return 菜品实体
     */
    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 根据ID删除菜品
     * @param id 菜品ID
     */
    @Delete("delete from dish where id = #{id}")
    void delete(Long id);

    /**
     * 修改菜品信息
     * @param dish 菜品实体
     */
    @AutoFill(OperationType.UPDATE)
    void update(Dish dish);
}