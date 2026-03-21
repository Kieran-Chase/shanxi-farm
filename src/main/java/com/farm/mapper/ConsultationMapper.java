package com.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Consultation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ConsultationMapper extends BaseMapper<Consultation> {

    /**
     * 查询指定农户名下所有产品的待回复咨询（status=0），关联产品名称和提问用户名
     */
    @Select("SELECT c.*, p.name as product_name, u.real_name as user_name " +
            "FROM consultation c " +
            "JOIN product p ON c.product_id = p.id " +
            "JOIN sys_user u ON c.user_id = u.id " +
            "WHERE p.farmer_id = #{farmerId} AND c.status = 0 " +
            "ORDER BY c.create_time DESC")
    IPage<Consultation> selectFarmerPending(Page<Consultation> page, @Param("farmerId") Long farmerId);
}
