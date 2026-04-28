package com.by.ai.transfer.dao;

import com.by.ai.transfer.domain.vo.SaleRecordVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SaleRecordDao {

    @Select("""
                select p.id as productId,
                       p.product_code,
                       p.product_name,
                       YEAR(s.sale_date) as year,
                       QUARTER(s.sale_date) as quarter,
                       w.id as warehouseId,
                       w.warehouse_code,
                       w.warehouse_name
                from bb_sales_record s 
                join bb_product p on s.product_id = p.id
                join bb_warehouse w on s.warehouse_id = w.id
                where p.id = #{productId}
                group by p.id,YEAR(s.sale_date),QUARTER(s.sale_date),w.id
            """)
    List<SaleRecordVo> collectSaleRecordDataByProductId(@Param("productId") Integer productId);
}
