package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper; // 菜品口味Mapper
    @Autowired
    private SetmealDishMapper setmealDishMapper; // 套餐菜品关联Mapper

    @Override
    /**
     * 新增菜品和对应的口味
     * @param dishDTO 菜品及口味入参DTO
     */
    @Transactional
    public void saveWithFlavor(DishDTO dishDTO) {
        // 1. 新增菜品主表数据
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.insert(dish);

        // 2. 获取新增菜品的ID，用于关联口味
        Long dishId = dish.getId();
        // 3. 获取菜品口味列表
        List<DishFlavor> flavors = dishDTO.getFlavors();
        // 新增菜品口味部分，替换原来的循环插入
        if (flavors != null && flavors.size() > 0){
            flavors.forEach(flavor -> flavor.setDishId(dishId));
            dishFlavorMapper.insertBatch(flavors); // 直接调用批量插入
        }
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO 分页查询条件DTO
     * @return 分页结果对象
     */
    @Override
    @Transactional
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        // 1. 开启分页插件
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        // 2. 执行分页查询
        Page<DishVO> dishVOS = dishMapper.pageQuery(dishPageQueryDTO);
        // 3. 封装并返回分页结果
        return new PageResult(dishVOS.getTotal(),dishVOS.getResult());
    }

    /**
     * 批量删除菜品
     * @param ids 待删除菜品ID列表
     */
    @Override

    public void deleteBatch(List<Long> ids) {
        // 1. 判断要删除的菜品id集合是否为空
        if (ids != null && ids.size() > 0){
            // 2. 遍历每一个要删除的菜品id
            for (Long id : ids) {
                // 3. 根据id查询当前菜品信息
                Dish dish = dishMapper.getById(id);

                // 4. 判断：如果菜品是起售中，不能删除
                if (dish.getStatus() == StatusConstant.ENABLE){
                    throw new RuntimeException("当前菜品正在起售中，不能删除");
                }

                // 5. 判断：菜品是否关联了套餐（关联则不能删除）
                List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
                if (setmealIds != null && setmealIds.size() > 0){
                    throw new RuntimeException("当前菜品关联了套餐，不能删除");
                }

                // 6. 执行删除：先删除菜品本身
                dishMapper.delete(id);

                // 7. 执行删除：再删除菜品对应的口味数据
                dishFlavorMapper.deleteByDishId(id);
            }
        }
    }

}